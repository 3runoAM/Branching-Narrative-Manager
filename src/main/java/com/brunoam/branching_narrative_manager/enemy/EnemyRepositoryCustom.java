package com.brunoam.branching_narrative_manager.enemy;

import com.brunoam.branching_narrative_manager.enemy.dto.MinimalEnemyDTO;
import com.brunoam.branching_narrative_manager.paragraph.dto.MinimalParagraphDTO;
import com.brunoam.branching_narrative_manager.shared.dto.PageableResultDTO;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface EnemyRepositoryCustom {
    PageableResultDTO<List<MinimalEnemyDTO>> findEnemiesByStoryIdAndUserId(UUID storyId, String searchTerm, Integer pageNumber, Integer limit, UUID userId);

    PageableResultDTO<List<MinimalParagraphDTO>> findParagraphsByEnemyIdAndUserId(UUID enemyId, String searchTerm, Integer pageNumber, Integer limit, UUID userId);

}
