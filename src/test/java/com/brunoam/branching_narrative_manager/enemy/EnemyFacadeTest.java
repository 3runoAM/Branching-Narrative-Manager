package com.brunoam.branching_narrative_manager.enemy;

import com.brunoam.branching_narrative_manager.enemy.dto.CreateEnemyDTO;
import com.brunoam.branching_narrative_manager.enemy.dto.EnemyByStoryIdSearchDTO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class EnemyFacadeTest {

    @Mock
    private EnemyService enemyService;

    @InjectMocks
    private EnemyFacade enemyFacade;

    private final UUID storyId =
            UUID.fromString("0ed0367f-8fd2-4163-a9aa-d8597f47f113");

    private final UUID enemyId =
            UUID.fromString("52bfe6cf-5fe9-44d9-b048-ae76f9ec4ade");

    private CreateEnemyDTO getValidCreateEnemyDTO() {
        return CreateEnemyDTO.builder()
                .name("Goblin")
                .description("A dangerous goblin")
                .tagGroup("goblin")
                .storyId(storyId)
                .attributes(List.of(UUID.randomUUID()))
                .build();
    }

    @Test
    @DisplayName("Should call EnemyService when creating an enemy")
    void createEnemyShouldCallServiceMethod() {
        CreateEnemyDTO enemyDTO = getValidCreateEnemyDTO();

        enemyFacade.createEnemy(enemyDTO);

        verify(enemyService, times(1)).createEnemy(enemyDTO);
    }

    @Test
    @DisplayName("Should call EnemyService when searching enemies by story")
    void searchEnemiesShouldCallServiceMethod() {
        EnemyByStoryIdSearchDTO searchDTO = EnemyByStoryIdSearchDTO.builder()
                .storyId(storyId)
                .searchTerm("Goblin")
                .pageNumber(1)
                .limit(10)
                .build();

        enemyFacade.searchEnemies(searchDTO);

        verify(enemyService, times(1)).searchByStoryId(searchDTO);
    }

    @Test
    @DisplayName("Should call EnemyService when getting an enemy by ID")
    void getEnemyByIdShouldCallServiceMethod() {
        enemyFacade.getEnemyById(enemyId);

        verify(enemyService, times(1)).getById(enemyId);
    }

    @Test
    @DisplayName("Should call EnemyService when getting minimal enemies by story ID")
    void getAllMinimalEnemyByStoryIdShouldCallServiceMethod() {
        enemyFacade.getAllMinimalEnemyByStoryId(storyId);

        verify(enemyService, times(1))
                .getAllMinimalEnemyByStoryId(storyId);
    }

    @Test
    @DisplayName("Should call EnemyService when updating an enemy")
    void updateEnemyShouldCallServiceMethod() {
        CreateEnemyDTO enemyDTO = getValidCreateEnemyDTO();

        enemyFacade.updateEnemy(enemyId, enemyDTO);

        verify(enemyService, times(1))
                .update(enemyId, enemyDTO);
    }

    @Test
    @DisplayName("Should call EnemyService when deleting an enemy")
    void deleteEnemyShouldCallServiceMethod() {
        enemyFacade.deleteEnemy(enemyId);

        verify(enemyService, times(1)).delete(enemyId);
    }
}