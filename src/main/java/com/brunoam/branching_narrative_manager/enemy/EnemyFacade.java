package com.brunoam.branching_narrative_manager.enemy;

import com.brunoam.branching_narrative_manager.enemy.dto.*;
import com.brunoam.branching_narrative_manager.paragraph.dto.MinimalParagraphDTO;
import com.brunoam.branching_narrative_manager.shared.dto.PageableResultDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class EnemyFacade {
    private final EnemyService enemyService;

    public void createEnemy(@Valid CreateEnemyDTO enemyDTO) {
        enemyService.createEnemy(enemyDTO);
    }

    public PageableResultDTO<List<MinimalEnemyDTO>> searchEnemies(EnemyByStoryIdSearchDTO searchDTO) {
        return enemyService.searchByStoryId(searchDTO);
    }

    public EnemyDTO getEnemyById(UUID enemyId) {
        return enemyService.getById(enemyId);
    }


    public List<MinimalEnemySelectDTO> getAllMinimalEnemyByStoryId(UUID storyId) {
        return enemyService.getAllMinimalEnemyByStoryId(storyId);
    }

    public void updateEnemy(UUID enemyId, @Valid CreateEnemyDTO enemyDTO) {
        enemyService.update(enemyId, enemyDTO);
    }

    public void deleteEnemy(UUID enemyId) {
        enemyService.delete(enemyId);
    }

    public PageableResultDTO<List<MinimalParagraphDTO>> findParagraphsByEnemyId(ParagraphsByEnemyIdSearchDTO searchDTO) {
        return enemyService.findParagraphsByEnemyId(searchDTO);
    }
}
