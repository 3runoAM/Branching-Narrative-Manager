package com.brunoam.branching_narrative_manager.item;

import com.brunoam.branching_narrative_manager.item.dto.MinimalItemDTO;
import com.brunoam.branching_narrative_manager.shared.dto.PageableResultDTO;
import com.brunoam.branching_narrative_manager.shared.util.RepositoryUtils;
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
