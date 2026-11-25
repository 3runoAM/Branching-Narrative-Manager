package com.brunoam.branching_narrative_manager.enemy;

import com.brunoam.branching_narrative_manager.enemy.dto.EnemyDTO;
import com.brunoam.branching_narrative_manager.enemy.dto.MinimalEnemyDTO;
import com.brunoam.branching_narrative_manager.item.ItemRepositoryCustom;
import com.brunoam.branching_narrative_manager.paragraph.Paragraph;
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
public class EnemyRepositoryCustomImpl implements EnemyRepositoryCustom {
    private final EntityManager entityManager;

    private final RepositoryUtils repositoryUtils;

    @Override
    public PageableResultDTO<List<MinimalEnemyDTO>> findEnemiesByStoryIdAndUserId(UUID storyId, String searchTerm, Integer pageNumber, Integer limit, UUID userId) {
        CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
        CriteriaQuery<MinimalEnemyDTO> criteriaQuery = criteriaBuilder.createQuery(MinimalEnemyDTO.class);
        Root<Enemy> enemyEntity = criteriaQuery.from(Enemy.class);

        List<Predicate> predicates = getSearchPredicates(storyId, searchTerm, criteriaBuilder, enemyEntity, userId);

        criteriaQuery.select(criteriaBuilder.construct(MinimalEnemyDTO.class,
                enemyEntity.get("id"),
                enemyEntity.get("name"),
                enemyEntity.get("description"),
                enemyEntity.get("tagGroup")
        )).where(predicates.toArray(new Predicate[]{}));


        List<MinimalEnemyDTO> results = Optional.ofNullable(limit)
                .map(l -> entityManager.createQuery(criteriaQuery)
                        .setFirstResult(repositoryUtils.getOffset(pageNumber, l))
                        .setMaxResults(l)
                        .getResultList())
                .orElseGet(() -> entityManager.createQuery(criteriaQuery).getResultList());

        Long totalCount = countSearch(storyId, searchTerm, userId);

        return new PageableResultDTO<>(results, totalCount, pageNumber, limit);
    }

    @Override
    public PageableResultDTO<List<MinimalParagraphDTO>> findParagraphsByEnemyIdAndUserId(
            UUID enemyId, String searchTerm, Integer pageNumber, Integer limit, UUID userId) {

        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<MinimalParagraphDTO> cq = cb.createQuery(MinimalParagraphDTO.class);
        Root<Paragraph> paragraph = cq.from(Paragraph.class);
        Join<Paragraph, Enemy> enemy = paragraph.join("enemies");

        List<Predicate> predicates = new ArrayList<>();
        predicates.add(cb.equal(enemy.get("id"), enemyId));
        predicates.add(cb.equal(paragraph.get("users").get("id"), userId));

        if (searchTerm != null && !searchTerm.isBlank()) {
            predicates.add(cb.like(
                    cb.lower(paragraph.get("description")),
                    "%" + searchTerm.toLowerCase() + "%"));
        }

        cq.select(cb.construct(
                        MinimalParagraphDTO.class,
                        paragraph.get("id"),
                        paragraph.get("paragraphNumber"),
                        paragraph.get("type")))
                .where(cb.and(predicates.toArray(new Predicate[0])))
                .orderBy(cb.asc(paragraph.get("paragraphNumber")));

        TypedQuery<MinimalParagraphDTO> query = entityManager.createQuery(cq);

        List<MinimalParagraphDTO> results = Optional.ofNullable(limit)
                .map(l -> query
                        .setFirstResult(repositoryUtils.getOffset(pageNumber, l))
                        .setMaxResults(l)
                        .getResultList())
                .orElseGet(query::getResultList);

        Long totalCount = countEnemyParagraphs(enemyId, searchTerm, userId);

        return new PageableResultDTO<>(results, totalCount, pageNumber, limit);
    }

    private Long countEnemyParagraphs(UUID enemyId, String searchTerm, UUID userId) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Long> cq = cb.createQuery(Long.class);
        Root<Paragraph> paragraph = cq.from(Paragraph.class);
        Join<Paragraph, Enemy> enemy = paragraph.join("enemies");

        List<Predicate> predicates = new ArrayList<>();
        predicates.add(cb.equal(enemy.get("id"), enemyId));
        predicates.add(cb.equal(paragraph.get("users").get("id"), userId));

        if (searchTerm != null && !searchTerm.isBlank()) {
            predicates.add(cb.like(
                    cb.lower(paragraph.get("description")),
                    "%" + searchTerm.toLowerCase() + "%"));
        }

        cq.select(cb.count(paragraph))
                .where(cb.and(predicates.toArray(new Predicate[0])));

        return entityManager.createQuery(cq).getSingleResult();
    }


    private Long countSearch(UUID storyId, String searchTerm, UUID userId) {
        CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
        CriteriaQuery<Long> countQuery = criteriaBuilder.createQuery(Long.class);
        Root<Enemy> enemyEntity = countQuery.from(Enemy.class);

        List<Predicate> predicates = getSearchPredicates(storyId, searchTerm, criteriaBuilder, enemyEntity, userId);

        countQuery.select(criteriaBuilder.count(enemyEntity)).where(predicates.toArray(new Predicate[]{}));

        return entityManager.createQuery(countQuery).getSingleResult();
    }

    private List<Predicate> getSearchPredicates(UUID storyId, String searchTerm, CriteriaBuilder criteriaBuilder, Root<Enemy> enemyEntity, UUID userId) {
        List<Predicate> predicates = new ArrayList<>();

        predicates.add(criteriaBuilder.equal(enemyEntity.get("users").get("id"), userId));

        if (storyId != null) {
            predicates.add(criteriaBuilder.equal(enemyEntity.get("story").get("id"), storyId));
        }
        if (StringUtils.isNotBlank(searchTerm)) {
            predicates.add(criteriaBuilder.like(criteriaBuilder.lower(enemyEntity.get("name")), "%" + searchTerm.toLowerCase() + "%"));
        }
        return predicates;
    }
}
