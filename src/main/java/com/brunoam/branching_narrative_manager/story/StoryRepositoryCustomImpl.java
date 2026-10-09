package com.brunoam.branching_narrative_manager.story;

import com.brunoam.branching_narrative_manager.shared.dto.PageableResultDTO;
import com.brunoam.branching_narrative_manager.shared.util.RepositoryUtils;
import com.brunoam.branching_narrative_manager.story.dto.MinimalStoryDTO;
import io.micrometer.common.util.StringUtils;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class StoryRepositoryCustomImpl implements StoryRepositoryCustom {

    private final EntityManager entityManager;

    private final RepositoryUtils repositoryUtils;

    @Override
    public PageableResultDTO<List<MinimalStoryDTO>> searchStories(String searchTerm, Integer pageNumber, Integer limit, UUID userId) {
        CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
        CriteriaQuery<MinimalStoryDTO> criteriaQuery = criteriaBuilder.createQuery(MinimalStoryDTO.class);
        Root<Story> storyEntity = criteriaQuery.from(Story.class);
        List<Predicate> predicates = getSearchPredicates(searchTerm, criteriaBuilder, storyEntity, userId);

        criteriaQuery.select(criteriaBuilder.construct(
                MinimalStoryDTO.class,
                storyEntity.get("id"),
                storyEntity.get("title")
        )).orderBy(criteriaBuilder.asc(storyEntity.get("title"))).where(predicates.toArray(new Predicate[]{}));

        List<MinimalStoryDTO> result = Optional.ofNullable(limit)
                .map(l -> entityManager.createQuery(criteriaQuery)
                        .setFirstResult(repositoryUtils.getOffset(pageNumber, l))
                        .setMaxResults(l).getResultList())
                .orElseGet(() -> entityManager.createQuery(criteriaQuery).getResultList());

        Long elementCount = countSearch(searchTerm, userId);

        return new PageableResultDTO<>(result, elementCount, pageNumber, limit);
    }

    private List<Predicate> getSearchPredicates(String searchTerm, CriteriaBuilder criteriaBuilder, Root<Story> storyEntity, UUID userId) {
        List<Predicate> predicates = new ArrayList<>();
        predicates.add(criteriaBuilder.equal(storyEntity.get("users").get("id"), userId));
        if (StringUtils.isNotBlank(searchTerm)) {
            predicates.add(criteriaBuilder.like(criteriaBuilder.lower(storyEntity.get("title")),  repositoryUtils.formarLike(searchTerm.toLowerCase())));
        }
        return predicates;
    }

    private Long countSearch(String searchTerm, UUID userId) {
        CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
        CriteriaQuery<Long> countQuery = criteriaBuilder.createQuery(Long.class);
        Root<Story> storyEntity = countQuery.from(Story.class);

        countQuery.select(criteriaBuilder.count(storyEntity)).where(getSearchPredicates(searchTerm, criteriaBuilder, storyEntity, userId).toArray(new Predicate[]{}));

        return entityManager.createQuery(countQuery).getSingleResult();
    }
}
