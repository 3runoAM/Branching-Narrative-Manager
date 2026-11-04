package com.brunoam.branching_narrative_manager.enemy;

import com.brunoam.branching_narrative_manager.enemy.dto.MinimalEnemySelectDTO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
interface EnemyRepository extends JpaRepository<Enemy, UUID>, EnemyRepositoryCustom {
    @Query("SELECT COUNT(e) > 0 FROM Enemy e WHERE e.story.id = :storyId AND e.users.id = :userId")
    boolean existsByStoryIdAndUserId(UUID storyId, UUID userId);

    Optional<Enemy> findByIdAndUsersId(UUID enemyId, UUID userId);

    Optional<Enemy> findByIdAndUsersIdAndStoryId(UUID enemyId, UUID currentUser, UUID uuid);

    @Query("SELECT new com.brunoam.branching_narrative_manager.enemy.dto.MinimalEnemySelectDTO(e.id, e.name) FROM Enemy e WHERE e.story.id = :storyId AND e.users.id = :userId")
    List<MinimalEnemySelectDTO> findAllMinimalEnemiesByStoryIdAndUsersId(UUID storyId, UUID userId);
}
