package com.brunoam.branching_narrative_manager.paragraph;

import com.brunoam.branching_narrative_manager.paragraph.dto.MinimalParagraphDTO;
import com.brunoam.branching_narrative_manager.shared.dto.PageableResultDTO;
import com.brunoam.branching_narrative_manager.shared.util.RepositoryUtils;
import io.micrometer.common.util.StringUtils;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class ParagraphRepositoryCustomImpl implements ParagraphRepositoryCustom {

    private final EntityManager entityManager;

    private final RepositoryUtils repositoryUtils;

    @Override
    public PageableResultDTO<List<MinimalParagraphDTO>> searchParagraphsByStory(UUID storyId, String searchTerm, Integer pageNumber, Integer limit, UUID userId) {
        CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
        CriteriaQuery<MinimalParagraphDTO> criteriaQuery = criteriaBuilder.createQuery(MinimalParagraphDTO.class);
        Root<Paragraph> paragraphEntity = criteriaQuery.from(Paragraph.class);
        List<Predicate> predicates = getSearchPredicates(storyId, searchTerm, criteriaBuilder, paragraphEntity, userId);

        criteriaQuery.select(criteriaBuilder.construct(
                MinimalParagraphDTO.class,
                paragraphEntity.get("id"),
                paragraphEntity.get("paragraphNumber"),
                paragraphEntity.get("type")
        )).orderBy(criteriaBuilder.asc(paragraphEntity.get("paragraphNumber"))).where(predicates.toArray(new Predicate[0]));

        List<MinimalParagraphDTO> results = Optional.ofNullable(limit)
                .map(l -> entityManager.createQuery(criteriaQuery)
                        .setFirstResult(repositoryUtils.getOffset(pageNumber, l))
                        .setMaxResults(l)
                        .getResultList())
                .orElseGet(() -> entityManager.createQuery(criteriaQuery).getResultList());

        Long elementCount = countSearch(storyId, searchTerm, userId);

        return new PageableResultDTO<>(results, elementCount, pageNumber, limit);
    }

    @Override
    public PageableResultDTO<List<Integer>> searchOrphanChoicesByStory(UUID storyId, Integer searchNumber, Integer pageNumber, Integer limit, UUID userId) {
        CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
        CriteriaQuery<Integer> criteriaQuery = criteriaBuilder.createQuery(Integer.class);
        Root<Choice> choiceEntity = criteriaQuery.from(Choice.class);

        Subquery<UUID> subqueryParagraphId = criteriaQuery.subquery(UUID.class);
        Root<Paragraph> paragraphRoot = subqueryParagraphId.from(Paragraph.class);

        subqueryParagraphId.select(paragraphRoot.get("id"))
                .where(criteriaBuilder.equal(paragraphRoot.get("story").get("id"), storyId));

        Subquery<Integer> subqueryChoiceNumber = criteriaQuery.subquery(Integer.class);
        paragraphRoot = subqueryChoiceNumber.from(Paragraph.class);

        subqueryChoiceNumber.select(paragraphRoot.get("paragraphNumber"))
                .where(criteriaBuilder.equal(paragraphRoot.get("story").get("id"), storyId));

        List<Predicate> predicates = getSearchPredicatesForOrphanChoices(criteriaBuilder, choiceEntity, subqueryParagraphId, subqueryChoiceNumber, searchNumber, userId);

        criteriaQuery.select(choiceEntity.get("destinationNumber"))
                .distinct(true)
                .where(predicates.toArray(new Predicate[0]));

        List<Integer> results = entityManager.createQuery(criteriaQuery)
                .setFirstResult(repositoryUtils.getOffset(pageNumber, limit))
                .setMaxResults(limit)
                .getResultList();

        Long elementCount = countOrphanChoices(storyId, searchNumber, userId);

        return new PageableResultDTO<>(results, elementCount, pageNumber, limit);
    }

    private List<Predicate> getSearchPredicatesForOrphanChoices(CriteriaBuilder criteriaBuilder, Root<Choice> choiceEntity,  Subquery<UUID> subqueryParagraphId, Subquery<Integer> subqueryChoiceNumber, Integer searchNumber, UUID userId) {
        List<Predicate> predicates = new ArrayList<>();
        predicates.add(criteriaBuilder.equal(choiceEntity.get("paragraph").get("users").get("id"), userId));
        predicates.add(choiceEntity.get("paragraph").get("id").in(subqueryParagraphId));
        predicates.add(criteriaBuilder.not(choiceEntity.get("destinationNumber").in(subqueryChoiceNumber)));

        if (searchNumber != null && searchNumber > 0) {
            predicates.add(criteriaBuilder.equal(choiceEntity.get("destinationNumber"), searchNumber));
        }

        return predicates;
    }

    private List<Predicate> getSearchPredicates(UUID storyId, String searchTerm, CriteriaBuilder criteriaBuilder, Root<Paragraph> paragraphEntity, UUID userId) {
        List<Predicate> predicates = new ArrayList<>();
        predicates.add(criteriaBuilder.equal(paragraphEntity.get("users").get("id"), userId));
        if (storyId != null) {
            predicates.add(criteriaBuilder.equal(paragraphEntity.get("story").get("id"), storyId));
        }
        if (StringUtils.isNotBlank(searchTerm)) {
            predicates.add(criteriaBuilder.like(criteriaBuilder.lower(paragraphEntity.get("description")), repositoryUtils.formarLike(searchTerm.toLowerCase())));
        }

        return predicates;
    }

    private Long countSearch(UUID storyId, String searchTerm, UUID userId) {
        CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
        CriteriaQuery<Long> countQuery = criteriaBuilder.createQuery(Long.class);
        Root<Paragraph> paragraphEntity = countQuery.from(Paragraph.class);

        countQuery.select(criteriaBuilder.count(paragraphEntity)).where(getSearchPredicates(storyId, searchTerm, criteriaBuilder, paragraphEntity, userId).toArray(new Predicate[]{}));

        return entityManager.createQuery(countQuery).getSingleResult();
    }

    private Long countOrphanChoices(UUID storyId, Integer searchNumber, UUID userId) {
        CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
        CriteriaQuery<Long> countQuery = criteriaBuilder.createQuery(Long.class);
        Root<Choice> choiceEntity = countQuery.from(Choice.class);

        Subquery<UUID> subqueryParagraphId = countQuery.subquery(UUID.class);
        Root<Paragraph> paragraphRoot = subqueryParagraphId.from(Paragraph.class);
        subqueryParagraphId.select(paragraphRoot.get("id"))
                .where(criteriaBuilder.equal(paragraphRoot.get("story").get("id"), storyId));

        Subquery<Integer> subqueryChoiceNumber = countQuery.subquery(Integer.class);
        paragraphRoot = subqueryChoiceNumber.from(Paragraph.class);
        subqueryChoiceNumber.select(paragraphRoot.get("paragraphNumber"))
                .where(criteriaBuilder.equal(paragraphRoot.get("story").get("id"), storyId));

        List<Predicate> predicates = getSearchPredicatesForOrphanChoices(
                criteriaBuilder, choiceEntity, subqueryParagraphId, subqueryChoiceNumber, searchNumber, userId);

        countQuery.select(criteriaBuilder.countDistinct(choiceEntity.get("destinationNumber")))
                .where(predicates.toArray(new Predicate[0]));

        return entityManager.createQuery(countQuery).getSingleResult();
    }
}
