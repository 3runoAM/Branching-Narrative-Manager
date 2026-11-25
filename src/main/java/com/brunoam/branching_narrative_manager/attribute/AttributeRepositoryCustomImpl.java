package com.brunoam.branching_narrative_manager.attribute;

import com.brunoam.branching_narrative_manager.attribute.dto.AttributeDTO;
import com.brunoam.branching_narrative_manager.enemy.Enemy;
import com.brunoam.branching_narrative_manager.paragraph.Choice;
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
public class AttributeRepositoryCustomImpl implements AttributeRepositoryCustom {
    private final EntityManager entityManager;

    private final RepositoryUtils repositoryUtils;

    @Override
    public PageableResultDTO<List<AttributeDTO>> findAttributesByStoryIdAndUserId(UUID storyId, String searchTerm, Integer pageNumber, Integer limit, UUID userId) {
        CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
        CriteriaQuery<AttributeDTO> criteriaQuery = criteriaBuilder.createQuery(AttributeDTO.class);
        Root<Attribute> attributeEntity = criteriaQuery.from(Attribute.class);
        List<Predicate> predicates = getSearchPredicates(storyId, searchTerm, criteriaBuilder, attributeEntity, userId);

        criteriaQuery.select(criteriaBuilder.construct(AttributeDTO.class,
                attributeEntity.get("id"),
                attributeEntity.get("name"),
                attributeEntity.get("maxValue"),
                attributeEntity.get("description"),
                attributeEntity.get("prefix"),
                attributeEntity.get("story").get("id")
        )).where(predicates.toArray(new Predicate[]{}));

        List<AttributeDTO> results = Optional.ofNullable(limit)
                .map(l -> entityManager.createQuery(criteriaQuery)
                        .setFirstResult(repositoryUtils.getOffset(pageNumber, l))
                        .setMaxResults(l)
                        .getResultList())
                .orElseGet(() -> entityManager.createQuery(criteriaQuery).getResultList());

        Long totalCount = countSearch(storyId, searchTerm, userId);
        return new PageableResultDTO<>(results, totalCount, pageNumber, limit);
    }

    @Override
    public PageableResultDTO<List<MinimalParagraphDTO>> findParagraphsByAttributeIdAndUserId(UUID attributeId, String searchTerm, Integer pageNumber, Integer limit, UUID userId) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<MinimalParagraphDTO> cq = cb.createQuery(MinimalParagraphDTO.class);
        Root<Paragraph> paragraph = cq.from(Paragraph.class);

        List<Predicate> predicates = commonPredicates(cb, paragraph, searchTerm, userId);
        predicates.add(attributeRelationPredicate(cb, paragraph, attributeId));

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

        Long totalCount = countByAttribute(attributeId, searchTerm, userId);

        return new PageableResultDTO<>(results, totalCount, pageNumber, limit);
    }

    private List<Predicate> getSearchPredicates(UUID storyId, String searchTerm, CriteriaBuilder criteriaBuilder, Root<Attribute> attributeEntity, UUID userId) {
        List<Predicate> predicates = new ArrayList<>();
        predicates.add(criteriaBuilder.equal(attributeEntity.get("user").get("id"), userId));
        if (storyId != null) {
            predicates.add(criteriaBuilder.equal(attributeEntity.get("story").get("id"), storyId));
        }
        if (StringUtils.isNotBlank(searchTerm)) {
            Predicate predicate = criteriaBuilder.or(
                    criteriaBuilder.like(criteriaBuilder.lower(attributeEntity.get("name")), repositoryUtils.formarLike(searchTerm.toLowerCase())),
                    criteriaBuilder.like(criteriaBuilder.lower(attributeEntity.get("prefix")), repositoryUtils.formarLike(searchTerm.toLowerCase()))
            );
            predicates.add(predicate);
        }
        return predicates;
    }

    private Long countSearch(UUID storyId, String searchTerm, UUID userId) {
        CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
        CriteriaQuery<Long> countQuery = criteriaBuilder.createQuery(Long.class);
        Root<Attribute> attributeEntity = countQuery.from(Attribute.class);

        countQuery.select(criteriaBuilder.count(attributeEntity)).where(getSearchPredicates(storyId, searchTerm, criteriaBuilder, attributeEntity, userId).toArray(new Predicate[]{}));

        return entityManager.createQuery(countQuery).getSingleResult();
    }

    private Predicate attributeRelationPredicate(CriteriaBuilder cb, Root<Paragraph> paragraph, UUID attributeId) {
        Join<Paragraph, Choice> choice = paragraph.join("choices", JoinType.LEFT);
        Join<Choice, Requirement> requirement = choice.join("requirements", JoinType.LEFT);
        Join<Paragraph, Enemy> enemy = paragraph.join("enemies", JoinType.LEFT);
        Join<Enemy, Attribute> enemyAttribute = enemy.join("attributes", JoinType.LEFT);

        return cb.or(
                cb.equal(requirement.get("attribute").get("id"), attributeId),
                cb.equal(enemyAttribute.get("id"), attributeId));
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

    private Long countByAttribute(UUID attributeId, String searchTerm, UUID userId) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Long> cq = cb.createQuery(Long.class);
        Root<Paragraph> paragraph = cq.from(Paragraph.class);

        List<Predicate> predicates = commonPredicates(cb, paragraph, searchTerm, userId);
        predicates.add(attributeRelationPredicate(cb, paragraph, attributeId));

        cq.select(cb.countDistinct(paragraph))
                .where(cb.and(predicates.toArray(new Predicate[0])));

        return entityManager.createQuery(cq).getSingleResult();
    }
}
