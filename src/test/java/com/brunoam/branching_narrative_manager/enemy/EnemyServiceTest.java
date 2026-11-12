package com.brunoam.branching_narrative_manager.enemy;

import com.brunoam.branching_narrative_manager.enemy.dto.*;
import com.brunoam.branching_narrative_manager.security.SecurityUtils;
import com.brunoam.branching_narrative_manager.shared.dto.PageableResultDTO;
import com.brunoam.branching_narrative_manager.user.UserRepository;
import com.brunoam.branching_narrative_manager.user.Users;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EnemyServiceTest {

    @Mock
    private EnemyRepository enemyRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private EnemyMapper enemyMapper;

    @InjectMocks
    private EnemyService enemyService;

    private static final UUID USER_ID =
            UUID.fromString("6120665c-9aee-431a-9818-d9c361633747");

    private static final UUID STORY_ID =
            UUID.fromString("0ed0367f-8fd2-4163-a9aa-d8597f47f113");

    private static final UUID ENEMY_ID =
            UUID.fromString("52bfe6cf-5fe9-44d9-b048-ae76f9ec4ade");

    private CreateEnemyDTO getValidCreateEnemyDTO() {
        return CreateEnemyDTO.builder()
                .id(ENEMY_ID)
                .name("Goblin")
                .description("A dangerous goblin")
                .tagGroup("goblin")
                .storyId(STORY_ID)
                .attributes(List.of())
                .build();
    }

    private EnemyDTO getValidEnemyDTO() {
        return EnemyDTO.builder()
                .id(ENEMY_ID)
                .name("Goblin")
                .description("A dangerous goblin")
                .tagGroup("goblin")
                .storyId(STORY_ID)
                .attributes(List.of())
                .build();
    }

    private Enemy getValidEnemy() {
        Users user = new Users();
        user.setId(USER_ID);
        user.setEmail("user@email.com");
        user.setPassword("password123456");

        Enemy enemy = new Enemy();
        enemy.setId(ENEMY_ID);
        enemy.setName("Goblin");
        enemy.setDescription("A dangerous goblin");
        enemy.setTagGroup("goblin");
        enemy.setUsers(user);

        return enemy;
    }

    @Nested
    class CreateEnemy {

        @Test
        @DisplayName("Should create an enemy when valid data is provided")
        void shouldCreateEnemyWhenValidDataIsProvided() {
            CreateEnemyDTO enemyDTO = getValidCreateEnemyDTO();
            Enemy enemy = getValidEnemy();

            try (MockedStatic<SecurityUtils> securityUtils =
                         mockStatic(SecurityUtils.class)) {

                securityUtils.when(SecurityUtils::getCurrentUserId)
                        .thenReturn(USER_ID);

                when(enemyMapper.toEntity(any(CreateEnemyDTO.class)))
                        .thenReturn(enemy);
                when(userRepository.getReferenceById(USER_ID))
                        .thenReturn(enemy.getUsers());
                when(enemyRepository.save(enemy))
                        .thenReturn(enemy);

                enemyService.createEnemy(enemyDTO);

                verify(enemyMapper).toEntity(any(CreateEnemyDTO.class));
                verify(userRepository).getReferenceById(USER_ID);
                verify(enemyRepository).save(enemy);

                assertEquals(USER_ID, enemy.getUsers().getId());
            }
        }

        @Test
        @DisplayName("Should sanitize the enemy description")
        void shouldSanitizeEnemyDescription() {
            CreateEnemyDTO enemyDTO = getValidCreateEnemyDTO()
                    .toBuilder()
                    .description("<p>Valid description</p><script>alert('xss')</script>")
                    .build();

            Enemy enemy = getValidEnemy();

            try (MockedStatic<SecurityUtils> securityUtils =
                         mockStatic(SecurityUtils.class)) {

                securityUtils.when(SecurityUtils::getCurrentUserId)
                        .thenReturn(USER_ID);

                when(enemyMapper.toEntity(any(CreateEnemyDTO.class)))
                        .thenReturn(enemy);
                when(userRepository.getReferenceById(USER_ID))
                        .thenReturn(enemy.getUsers());
                when(enemyRepository.save(enemy))
                        .thenReturn(enemy);

                enemyService.createEnemy(enemyDTO);

                ArgumentCaptor<CreateEnemyDTO> captor =
                        ArgumentCaptor.forClass(CreateEnemyDTO.class);

                verify(enemyMapper).toEntity(captor.capture());

                assertEquals(
                        "<p>Valid description</p>",
                        captor.getValue().description()
                );
            }
        }

        @Test
        @DisplayName("Should throw an exception when the DTO is null")
        void shouldThrowExceptionWhenDTOIsNull() {
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> enemyService.createEnemy(null)
            );

            assertEquals("EnemyDTO cannot be null", exception.getMessage());
            verify(enemyRepository, never()).save(any(Enemy.class));
        }
    }

    @Nested
    class GetById {

        @Test
        @DisplayName("Should return an enemy when it exists for the current user")
        void shouldReturnEnemyWhenItExists() {
            Enemy enemy = getValidEnemy();
            EnemyDTO expectedDTO = getValidEnemyDTO();

            try (MockedStatic<SecurityUtils> securityUtils =
                         mockStatic(SecurityUtils.class)) {

                securityUtils.when(SecurityUtils::getCurrentUserId)
                        .thenReturn(USER_ID);

                when(enemyRepository.findByIdAndUsersId(ENEMY_ID, USER_ID))
                        .thenReturn(Optional.of(enemy));
                when(enemyMapper.toDTO(enemy))
                        .thenReturn(expectedDTO);

                EnemyDTO result = enemyService.getById(ENEMY_ID);

                assertEquals(expectedDTO, result);
                verify(enemyRepository)
                        .findByIdAndUsersId(ENEMY_ID, USER_ID);
                verify(enemyMapper).toDTO(enemy);
            }
        }

        @Test
        @DisplayName("Should throw an exception when the ID is null")
        void shouldThrowExceptionWhenIdIsNull() {
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> enemyService.getById(null)
            );

            assertEquals("EnemyId cannot be null", exception.getMessage());
            verify(enemyRepository, never())
                    .findByIdAndUsersId(any(UUID.class), any(UUID.class));
        }

        @Test
        @DisplayName("Should throw an exception when the enemy does not exist")
        void shouldThrowExceptionWhenEnemyDoesNotExist() {
            try (MockedStatic<SecurityUtils> securityUtils =
                         mockStatic(SecurityUtils.class)) {

                securityUtils.when(SecurityUtils::getCurrentUserId)
                        .thenReturn(USER_ID);

                when(enemyRepository.findByIdAndUsersId(ENEMY_ID, USER_ID))
                        .thenReturn(Optional.empty());

                IllegalArgumentException exception = assertThrows(
                        IllegalArgumentException.class,
                        () -> enemyService.getById(ENEMY_ID)
                );

                assertEquals(
                        "Enemy with ID " + ENEMY_ID
                                + " does not exist for the current user",
                        exception.getMessage()
                );

                verify(enemyMapper, never()).toDTO(any(Enemy.class));
            }
        }
    }

    @Nested
    class GetAllMinimalEnemyByStoryId {

        @Test
        @DisplayName("Should return all minimal enemies from a story")
        void shouldReturnMinimalEnemiesFromStory() {
            List<MinimalEnemySelectDTO> expectedEnemies = List.of(
                    new MinimalEnemySelectDTO(ENEMY_ID, "Goblin")
            );

            try (MockedStatic<SecurityUtils> securityUtils =
                         mockStatic(SecurityUtils.class)) {

                securityUtils.when(SecurityUtils::getCurrentUserId)
                        .thenReturn(USER_ID);

                when(enemyRepository.findAllMinimalEnemiesByStoryIdAndUsersId(
                        STORY_ID,
                        USER_ID
                )).thenReturn(expectedEnemies);

                List<MinimalEnemySelectDTO> result =
                        enemyService.getAllMinimalEnemyByStoryId(STORY_ID);

                assertEquals(expectedEnemies, result);
                verify(enemyRepository)
                        .findAllMinimalEnemiesByStoryIdAndUsersId(
                                STORY_ID,
                                USER_ID
                        );
            }
        }
    }

    @Nested
    class SearchByStoryId {

        @Test
        @DisplayName("Should search enemies using the correct parameters")
        void shouldSearchEnemiesByStoryId() {
            EnemyByStoryIdSearchDTO searchDTO =
                    EnemyByStoryIdSearchDTO.builder()
                            .storyId(STORY_ID)
                            .searchTerm("Goblin")
                            .pageNumber(1)
                            .limit(10)
                            .build();

            PageableResultDTO<List<MinimalEnemyDTO>> expectedResult =
                    new PageableResultDTO<>(
                            List.of(new MinimalEnemyDTO(
                                    ENEMY_ID,
                                    "Goblin",
                                    "A dangerous goblin",
                                    "goblin"
                            )),
                            1L,
                            1,
                            10
                    );

            try (MockedStatic<SecurityUtils> securityUtils =
                         mockStatic(SecurityUtils.class)) {

                securityUtils.when(SecurityUtils::getCurrentUserId)
                        .thenReturn(USER_ID);

                when(enemyRepository.findEnemiesByStoryIdAndUserId(
                        STORY_ID,
                        "Goblin",
                        1,
                        10,
                        USER_ID
                )).thenReturn(expectedResult);

                PageableResultDTO<List<MinimalEnemyDTO>> result =
                        enemyService.searchByStoryId(searchDTO);

                assertEquals(expectedResult, result);
                verify(enemyRepository).findEnemiesByStoryIdAndUserId(
                        STORY_ID,
                        "Goblin",
                        1,
                        10,
                        USER_ID
                );
            }
        }
    }

    @Nested
    class Update {

        @Test
        @DisplayName("Should update an existing enemy")
        void shouldUpdateExistingEnemy() {
            CreateEnemyDTO enemyDTO = getValidCreateEnemyDTO();
            Enemy existingEnemy = getValidEnemy();
            Enemy updatedEnemy = getValidEnemy();

            try (MockedStatic<SecurityUtils> securityUtils =
                         mockStatic(SecurityUtils.class)) {

                securityUtils.when(SecurityUtils::getCurrentUserId)
                        .thenReturn(USER_ID);

                when(enemyRepository.findByIdAndUsersIdAndStoryId(
                        ENEMY_ID,
                        USER_ID,
                        STORY_ID
                )).thenReturn(Optional.of(existingEnemy));

                when(enemyMapper.toEntity(any(CreateEnemyDTO.class)))
                        .thenReturn(updatedEnemy);
                when(enemyRepository.save(updatedEnemy))
                        .thenReturn(updatedEnemy);

                enemyService.update(ENEMY_ID, enemyDTO);

                verify(enemyRepository)
                        .findByIdAndUsersIdAndStoryId(
                                ENEMY_ID,
                                USER_ID,
                                STORY_ID
                        );
                verify(enemyMapper).toEntity(any(CreateEnemyDTO.class));
                verify(enemyRepository).save(updatedEnemy);

                assertEquals(existingEnemy.getUsers(), updatedEnemy.getUsers());
            }
        }

        @Test
        @DisplayName("Should throw an exception when updating with a null DTO")
        void shouldThrowExceptionWhenUpdatingWithNullDTO() {
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> enemyService.update(ENEMY_ID, null)
            );

            assertEquals("EnemyDTO cannot be null", exception.getMessage());
            verify(enemyRepository, never()).save(any(Enemy.class));
        }

        @Test
        @DisplayName("Should throw an exception when the enemy does not exist")
        void shouldThrowExceptionWhenUpdatingNonexistentEnemy() {
            try (MockedStatic<SecurityUtils> securityUtils =
                         mockStatic(SecurityUtils.class)) {

                securityUtils.when(SecurityUtils::getCurrentUserId)
                        .thenReturn(USER_ID);

                when(enemyRepository.findByIdAndUsersIdAndStoryId(
                        ENEMY_ID,
                        USER_ID,
                        STORY_ID
                )).thenReturn(Optional.empty());

                IllegalArgumentException exception = assertThrows(
                        IllegalArgumentException.class,
                        () -> enemyService.update(
                                ENEMY_ID,
                                getValidCreateEnemyDTO()
                        )
                );

                assertEquals(
                        "Enemy with ID " + ENEMY_ID
                                + " does not exist for the current user",
                        exception.getMessage()
                );

                verify(enemyRepository, never()).save(any(Enemy.class));
            }
        }
    }

    @Nested
    class Delete {

        @Test
        @DisplayName("Should delete an existing enemy")
        void shouldDeleteExistingEnemy() {
            Enemy enemy = getValidEnemy();

            try (MockedStatic<SecurityUtils> securityUtils =
                         mockStatic(SecurityUtils.class)) {

                securityUtils.when(SecurityUtils::getCurrentUserId)
                        .thenReturn(USER_ID);

                when(enemyRepository.findByIdAndUsersId(ENEMY_ID, USER_ID))
                        .thenReturn(Optional.of(enemy));

                enemyService.delete(ENEMY_ID);

                verify(enemyRepository)
                        .findByIdAndUsersId(ENEMY_ID, USER_ID);
                verify(enemyRepository).deleteById(ENEMY_ID);
            }
        }

        @Test
        @DisplayName("Should throw an exception when deleting a nonexistent enemy")
        void shouldThrowExceptionWhenDeletingNonexistentEnemy() {
            try (MockedStatic<SecurityUtils> securityUtils =
                         mockStatic(SecurityUtils.class)) {

                securityUtils.when(SecurityUtils::getCurrentUserId)
                        .thenReturn(USER_ID);

                when(enemyRepository.findByIdAndUsersId(ENEMY_ID, USER_ID))
                        .thenReturn(Optional.empty());

                IllegalArgumentException exception = assertThrows(
                        IllegalArgumentException.class,
                        () -> enemyService.delete(ENEMY_ID)
                );

                assertEquals(
                        "Enemy with ID " + ENEMY_ID
                                + " does not exist for the current user",
                        exception.getMessage()
                );

                verify(enemyRepository, never())
                        .deleteById(any(UUID.class));
            }
        }

        @Test
        @DisplayName("Should throw an exception when deleting with a null ID")
        void shouldThrowExceptionWhenDeletingWithNullId() {
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> enemyService.delete(null)
            );

            assertEquals("EnemyId cannot be null", exception.getMessage());
            verify(enemyRepository, never())
                    .deleteById(any(UUID.class));
        }
    }
}