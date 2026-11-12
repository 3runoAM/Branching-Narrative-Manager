package com.brunoam.branching_narrative_manager.enemy;

import com.brunoam.branching_narrative_manager.enemy.dto.CreateEnemyDTO;
import com.brunoam.branching_narrative_manager.enemy.dto.EnemyDTO;
import com.brunoam.branching_narrative_manager.story.Story;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class EnemyMapperTest {

    private final EnemyMapper enemyMapper =
            Mappers.getMapper(EnemyMapper.class);

    private static final UUID ENEMY_ID =
            UUID.fromString("52bfe6cf-5fe9-44d9-b048-ae76f9ec4ade");

    private static final UUID STORY_ID =
            UUID.fromString("0ed0367f-8fd2-4163-a9aa-d8597f47f113");

    private static final UUID ATTRIBUTE_ID =
            UUID.fromString("7f2e6cf1-4e31-4c8f-b7c1-3a4b9d1f6c22");

    private CreateEnemyDTO getValidCreateEnemyDTO() {
        return CreateEnemyDTO.builder()
                .id(ENEMY_ID)
                .name("Goblin")
                .description("A dangerous goblin")
                .tagGroup("goblin")
                .storyId(STORY_ID)
                .attributes(List.of(ATTRIBUTE_ID))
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
        Story story = new Story();
        story.setId(STORY_ID);
        story.setTitle("Test Story");
        story.setPlot("Test story plot");

        Enemy enemy = new Enemy();
        enemy.setId(ENEMY_ID);
        enemy.setName("Goblin");
        enemy.setDescription("A dangerous goblin");
        enemy.setTagGroup("goblin");
        enemy.setStory(story);
        enemy.setAttributes(List.of());

        return enemy;
    }

    @Nested
    class ToEntity {

        @Test
        @DisplayName("Should map EnemyDTO to Enemy maintaining all fields")
        void shouldMapEnemyDTOToEnemy() {
            EnemyDTO enemyDTO = getValidEnemyDTO();

            Enemy enemy = enemyMapper.toEntity(enemyDTO);

            assertEquals(enemyDTO.id(), enemy.getId());
            assertEquals(enemyDTO.name(), enemy.getName());
            assertEquals(enemyDTO.description(), enemy.getDescription());
            assertEquals(enemyDTO.tagGroup(), enemy.getTagGroup());
            assertEquals(enemyDTO.storyId(), enemy.getStory().getId());
        }

        @Test
        @DisplayName("Should map CreateEnemyDTO to Enemy including attributes")
        void shouldMapCreateEnemyDTOToEnemy() {
            CreateEnemyDTO enemyDTO = getValidCreateEnemyDTO();

            Enemy enemy = enemyMapper.toEntity(enemyDTO);

            assertEquals(enemyDTO.id(), enemy.getId());
            assertEquals(enemyDTO.name(), enemy.getName());
            assertEquals(enemyDTO.description(), enemy.getDescription());
            assertEquals(enemyDTO.tagGroup(), enemy.getTagGroup());
            assertEquals(enemyDTO.storyId(), enemy.getStory().getId());
            assertEquals(1, enemy.getAttributes().size());
            assertEquals(
                    enemyDTO.attributes().get(0),
                    enemy.getAttributes().get(0).getId()
            );
        }

        @Test
        @DisplayName("Should return null when mapping a null EnemyDTO")
        void shouldReturnNullWhenEnemyDTOIsNull() {
            Enemy enemy = enemyMapper.toEntity((EnemyDTO) null);

            assertNull(enemy);
        }

        @Test
        @DisplayName("Should return null when mapping a null CreateEnemyDTO")
        void shouldReturnNullWhenCreateEnemyDTOIsNull() {
            Enemy enemy = enemyMapper.toEntity((CreateEnemyDTO) null);

            assertNull(enemy);
        }
    }

    @Nested
    class ToDTO {

        @Test
        @DisplayName("Should map Enemy to EnemyDTO maintaining all fields")
        void shouldMapEnemyToEnemyDTO() {
            Enemy enemy = getValidEnemy();

            EnemyDTO enemyDTO = enemyMapper.toDTO(enemy);

            assertEquals(enemy.getId(), enemyDTO.id());
            assertEquals(enemy.getName(), enemyDTO.name());
            assertEquals(enemy.getDescription(), enemyDTO.description());
            assertEquals(enemy.getTagGroup(), enemyDTO.tagGroup());
            assertEquals(enemy.getStory().getId(), enemyDTO.storyId());
        }

        @Test
        @DisplayName("Should return null when mapping a null Enemy")
        void shouldReturnNullWhenEnemyIsNull() {
            EnemyDTO enemyDTO = enemyMapper.toDTO(null);

            assertNull(enemyDTO);
        }

        @Test
        @DisplayName("Should return null story ID when Enemy has no Story")
        void shouldReturnNullStoryIdWhenEnemyHasNoStory() {
            Enemy enemy = getValidEnemy();
            enemy.setStory(null);

            EnemyDTO enemyDTO = enemyMapper.toDTO(enemy);

            assertNull(enemyDTO.storyId());
        }

        @Test
        @DisplayName("Should return null story ID when Story has no ID")
        void shouldReturnNullStoryIdWhenStoryHasNoId() {
            Enemy enemy = getValidEnemy();
            enemy.getStory().setId(null);

            EnemyDTO enemyDTO = enemyMapper.toDTO(enemy);

            assertNull(enemyDTO.storyId());
        }
    }

    @Nested
    class AttributeIdsToAttributes {

        @Test
        @DisplayName("Should map attribute IDs to Attribute entities")
        void shouldMapAttributeIdsToAttributes() {
            List<com.brunoam.branching_narrative_manager.attribute.Attribute> attributes =
                    enemyMapper.attributeIdsToAttributes(List.of(ATTRIBUTE_ID));

            assertEquals(1, attributes.size());
            assertEquals(ATTRIBUTE_ID, attributes.get(0).getId());
        }

        @Test
        @DisplayName("Should return an empty list when attribute IDs are null")
        void shouldReturnEmptyListWhenAttributeIdsAreNull() {
            List<com.brunoam.branching_narrative_manager.attribute.Attribute> attributes =
                    enemyMapper.attributeIdsToAttributes(null);

            assertNotNull(attributes);
            assertTrue(attributes.isEmpty());
        }
    }

    @Nested
    class StoryIdToStory {

        @Test
        @DisplayName("Should create a Story with the provided ID")
        void shouldCreateStoryWithProvidedId() {
            Story story = enemyMapper.storyIdToStory(STORY_ID);

            assertEquals(STORY_ID, story.getId());
        }

        @Test
        @DisplayName("Should create a Story with a null ID when the provided ID is null")
        void shouldCreateStoryWithNullId() {
            Story story = enemyMapper.storyIdToStory(null);

            assertNull(story.getId());
        }
    }
}