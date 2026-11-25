package com.brunoam.branching_narrative_manager.item;

import com.brunoam.branching_narrative_manager.item.dto.MinimalItemDTO;
import com.brunoam.branching_narrative_manager.paragraph.Choice;
import com.brunoam.branching_narrative_manager.paragraph.ItemChoice;
import com.brunoam.branching_narrative_manager.paragraph.Paragraph;
import com.brunoam.branching_narrative_manager.paragraph.Requirement;
import com.brunoam.branching_narrative_manager.paragraph.dto.MinimalParagraphDTO;
import com.brunoam.branching_narrative_manager.shared.dto.PageableResultDTO;
import com.brunoam.branching_narrative_manager.shared.util.RepositoryUtils;
import io.micrometer.common.util.StringUtils;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class ItemRepositoryCustomImpl implements ItemRepositoryCustom {

    private final EntityManager entityManager;

    private final RepositoryUtils repositoryUtils;

    @Override
    public PageableResultDTO<List<MinimalItemDTO>> searchItemsByStoryId(UUID storyId, String searchTerm, Integer pageNumber, Integer limit, UUID userId) {
        CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
        CriteriaQuery<MinimalItemDTO> criteriaQuery = criteriaBuilder.createQuery(MinimalItemDTO.class);
        Root<Item> itemEntity = criteriaQuery.from(Item.class);
        List<Predicate> predicates = getSearchPredicates(storyId, searchTerm, criteriaBuilder, itemEntity, userId);

        criteriaQuery.select(criteriaBuilder.construct(
                MinimalItemDTO.class,
                itemEntity.get("id"),
                itemEntity.get("name"),
                itemEntity.get("prefix"),
                itemEntity.get("tagGroup")
        )).orderBy(criteriaBuilder.asc(itemEntity.get("name"))).where(predicates.toArray(new Predicate[0]));

        List<MinimalItemDTO> results = Optional.ofNullable(limit)
            .map(l -> entityManager.createQuery(criteriaQuery)
                .setFirstResult(repositoryUtils.getOffset(pageNumber, l))
                .setMaxResults(l)
                .getResultList())
            .orElseGet(() -> entityManager.createQuery(criteriaQuery).getResultList());

        Long totalCount = countSearch(storyId, searchTerm, userId);
        return new PageableResultDTO<>(results, totalCount, pageNumber, limit);
    }

    @Override
    public PageableResultDTO<List<MinimalParagraphDTO>> findParagraphsByItemIdAndUserId(UUID itemId, String searchTerm, Integer pageNumber, Integer limit, UUID userId) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<MinimalParagraphDTO> cq = cb.createQuery(MinimalParagraphDTO.class);
        Root<Paragraph> paragraph = cq.from(Paragraph.class);

        List<Predicate> predicates = commonPredicates(cb, paragraph, searchTerm, userId);
        predicates.add(itemRelationPredicate(cb, paragraph, itemId));

        cq.select(cb.construct(
                        MinimalParagraphDTO.class,
                        paragraph.get("id"),
                        paragraph.get("paragraphNumber"),
                        paragraph.get("type")))
                .distinct(true)
                .where(cb.and(predicates.toArray(new Predicate[0])))
                .orderBy(cb.asc(paragraph.get("paragraphNumber")));

        TypedQuery<MinimalParagraphDTO> query = entityManager.createQuery(cq);

        List<MinimalParagraphDTO> results = Optional.ofNullable(limit)
                .map(l -> query
                        .setFirstResult(repositoryUtils.getOffset(pageNumber, l))
                        .setMaxResults(l)
                        .getResultList())
                .orElseGet(query::getResultList);

        Long totalCount = countByItem(itemId, searchTerm, userId);

        return new PageableResultDTO<>(results, totalCount, pageNumber, limit);
    }

    private Long countByItem(UUID itemId, String searchTerm, UUID userId) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Long> cq = cb.createQuery(Long.class);
        Root<Paragraph> paragraph = cq.from(Paragraph.class);

        List<Predicate> predicates = commonPredicates(cb, paragraph, searchTerm, userId);
        predicates.add(itemRelationPredicate(cb, paragraph, itemId));

        cq.select(cb.countDistinct(paragraph))
                .where(cb.and(predicates.toArray(new Predicate[0])));

        return entityManager.createQuery(cq).getSingleResult();
    }

    private Predicate itemRelationPredicate(CriteriaBuilder cb, Root<Paragraph> paragraph, UUID itemId) {
        Join<Paragraph, Choice> choice = paragraph.join("choices");
        Join<Choice, Requirement> requirement = choice.join("requirements", JoinType.LEFT);
        Join<Choice, ItemChoice> itemChoice = choice.join("itemChoices", JoinType.LEFT);

        return cb.or(
                cb.equal(requirement.get("item").get("id"), itemId),
                cb.equal(itemChoice.get("item").get("id"), itemId));
    }

    private List<Predicate> commonPredicates(CriteriaBuilder cb, Root<Paragraph> paragraph, String searchTerm, UUID userId) {
        List<Predicate> predicates = new ArrayList<>();
        predicates.add(cb.equal(paragraph.get("users").get("id"), userId));

        if (searchTerm != null && !searchTerm.isBlank()) {
            predicates.add(cb.like(
                    cb.lower(paragraph.get("description")),
                    "%" + searchTerm.toLowerCase() + "%"));
        }
        return predicates;
    }

    private Long countSearch(UUID storyId, String searchTerm, UUID userId) {
        CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
        CriteriaQuery<Long> countQuery = criteriaBuilder.createQuery(Long.class);
        Root<Item> itemEntity = countQuery.from(Item.class);

        countQuery.select(criteriaBuilder.count(itemEntity)).where(getSearchPredicates(storyId, searchTerm, criteriaBuilder, itemEntity, userId).toArray(new Predicate[]{}));

        return entityManager.createQuery(countQuery).getSingleResult();
    }

    private List<Predicate> getSearchPredicates(UUID storyId, String searchTerm, CriteriaBuilder criteriaBuilder, Root<Item> itemEntity, UUID userId) {
        List<Predicate> predicates = new ArrayList<>();
        predicates.add(criteriaBuilder.equal(itemEntity.get("users").get("id"), userId));
        if (storyId != null) {
            predicates.add(criteriaBuilder.equal(itemEntity.get("story").get("id"), storyId));
        }
        if (StringUtils.isNotBlank(searchTerm)) {
            Predicate predicate = criteriaBuilder.or(
                criteriaBuilder.like(criteriaBuilder.lower(itemEntity.get("name")), repositoryUtils.formarLike(searchTerm.toLowerCase())),
                criteriaBuilder.like(criteriaBuilder.lower(itemEntity.get("description")), repositoryUtils.formarLike(searchTerm.toLowerCase())),
                criteriaBuilder.like(criteriaBuilder.lower(itemEntity.get("prefix")), repositoryUtils.formarLike(searchTerm.toLowerCase())),
                criteriaBuilder.like(criteriaBuilder.lower(itemEntity.get("tagGroup")), repositoryUtils.formarLike(searchTerm.toLowerCase()))
            );
            predicates.add(predicate);
        }
        return predicates;
    }
}
