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
    public PageableResultDTO<List<MinimalParagraphDTO>> searchParagraphsByStory(UUID storyId, String searchTerm, Integer pageNumber, Integer limit) {
        CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
        CriteriaQuery<MinimalParagraphDTO> criteriaQuery = criteriaBuilder.createQuery(MinimalParagraphDTO.class);
        Root<Paragraph> paragraphEntity = criteriaQuery.from(Paragraph.class);
        List<Predicate> predicates = getSearchPredicates(storyId, searchTerm, criteriaBuilder, paragraphEntity);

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
                .orElseGet(() -> entityManager.createQuery(criteriaQuery)
                        .getResultList());

        Long elementCount = countSearch(storyId, searchTerm);

        return new PageableResultDTO<>(results, elementCount, pageNumber, limit);
    }

    @Override
    public PageableResultDTO<List<Integer>> toWriteParagraphsByStory(UUID storyId, Integer pageNumber, Integer limit) {
        CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
        CriteriaQuery<Integer> criteriaQuery = criteriaBuilder.createQuery(Integer.class);
        Root<Paragraph> paragraphEntity = criteriaQuery.from(Paragraph.class);
        Subquery<Integer> subquery = criteriaQuery.subquery(Integer.class);
        Join<Object, Object> choicesJoin = paragraphEntity.join("choices");

        subquery.select(paragraphEntity.get("paragraphNumber"))
                .where(criteriaBuilder.equal(paragraphEntity.get("story").get("id"), storyId));

        criteriaQuery.select(choicesJoin.get("destinationNumber"))
                .distinct(true)
                .where(criteriaBuilder.and(
                    criteriaBuilder.equal(paragraphEntity.get("story").get("id"), storyId),
                    criteriaBuilder.not(choicesJoin.get("destinationNumber").in(subquery))
                ));

        List<Integer> results = entityManager.createQuery(criteriaQuery)
                .setFirstResult(repositoryUtils.getOffset(pageNumber, limit))
                .setMaxResults(limit)
                .getResultList();

        Long elementCount = countSearch(storyId, null);

        return new PageableResultDTO<>(results, elementCount, pageNumber, limit);
    }

    private List<Predicate> getSearchPredicates(UUID storyId, String searchTerm, CriteriaBuilder criteriaBuilder, Root<Paragraph> paragraphEntity) {
        List<Predicate> predicates = new ArrayList<>();
        if (storyId != null) {
            predicates.add(criteriaBuilder.equal(paragraphEntity.get("story").get("id"), storyId));
        }
        if (StringUtils.isNotBlank(searchTerm)) {
            predicates.add(criteriaBuilder.like(criteriaBuilder.lower(paragraphEntity.get("paragraphNumber").as(String.class)), repositoryUtils.formarLike(searchTerm.toLowerCase())));
        }

        return predicates;
    }

    private Long countSearch(UUID storyId, String searchTerm) {
        CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
        CriteriaQuery<Long> countQuery = criteriaBuilder.createQuery(Long.class);
        Root<Paragraph> paragraphEntity = countQuery.from(Paragraph.class);

        countQuery.select(criteriaBuilder.count(paragraphEntity)).where(getSearchPredicates(storyId, searchTerm, criteriaBuilder, paragraphEntity).toArray(new Predicate[]{}));

        return entityManager.createQuery(countQuery).getSingleResult();
    }

}
