package com.brunoam.branching_narrative_manager.story;

import com.brunoam.branching_narrative_manager.shared.dto.PageableResultDTO;
import com.brunoam.branching_narrative_manager.story.dto.CreateStoryDTO;
import com.brunoam.branching_narrative_manager.story.dto.MinimalStoryDTO;
import com.brunoam.branching_narrative_manager.story.dto.StoryDashboardDTO;
import com.brunoam.branching_narrative_manager.story.dto.UpdateStoryDTO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public class StoryMapperTest {

    private final StoryMapper storyMapper = Mappers.getMapper(StoryMapper.class);

    private CreateStoryDTO getCreateStoryDTO() {
        return new CreateStoryDTO("Test Story", "This is a test plot for the story");
    }

    private UpdateStoryDTO getUpdateStoryDTO() {
        return new UpdateStoryDTO(java.util.UUID.randomUUID(), "Updated Test Story", "This is an updated test plot for the story");
    }

    private final String STORY_ID = "2c689f48-711f-49f8-bc24-f6a5490c3879";

    private Story getStory() {
        Story story = new Story();
        story.setId(UUID.fromString(STORY_ID));
        story.setTitle("Test Story");
        story.setPlot("This is a test plot for the story");
        return story;
    }

    @Nested
    class createStoryDTOToStoryEntity {
        @Test
        @DisplayName("Should map CreateStoryDTO to Story entity maintaining the same title and plot and ignoring the id and paragraphs")
        void shouldMapCreateStoryDTOToStoryEntityMaintainingTitleAndPlot() {
            CreateStoryDTO dto = getCreateStoryDTO();

            Story story = storyMapper.toEntity(dto);

            assertEquals(dto.title(), story.getTitle());
            assertEquals(dto.plot(), story.getPlot());
            assertNull(story.getId());
            assertNull(story.getParagraphs());
        }

        @Test
        @DisplayName("Should return null when mapping a null CreateStoryDTO to Story entity")
        void shouldReturnNullWhenMappingNullCreateStoryDTOToStoryEntity() {
            Story story = storyMapper.toEntity((CreateStoryDTO) null);

            assertNull(story);
        }
    }

    @Nested
    class updateStoryDTOToStoryEntity {
        @Test
        @DisplayName("Should map UpdateStoryDTO to Story entity maintaining the same id, title and plot and ignoring the paragraphs")
        void shouldMapUpdateStoryDTOToStoryEntityMaintainingIdTitleAndPlot() {
            UpdateStoryDTO dto = getUpdateStoryDTO();

            Story story = storyMapper.toEntity(dto);

            assertEquals(dto.id(), story.getId());
            assertEquals(dto.title(), story.getTitle());
            assertEquals(dto.plot(), story.getPlot());
            assertNull(story.getParagraphs());
        }

        @Test
        @DisplayName("Should return null when mapping a null UpdateStoryDTO to Story entity")
        void shouldReturnNullWhenMappingNullUpdateStoryDTOToStoryEntity() {
            Story story = storyMapper.toEntity((UpdateStoryDTO) null);

            assertNull(story);
        }
    }

    @Nested
    class entityStoryToMinimalStoryDTO {
        @Test
        @DisplayName("Should map Story entity to MinimalStoryDTO maintaining the same id and title")
        void shouldMapStoryEntityToMinimalStoryDTOMaintainingIdAndTitle() {
            Story story = getStory();

            MinimalStoryDTO minimalStoryDTO = storyMapper.toMinimalStoryDTO(story);

            assertEquals(story.getId(), minimalStoryDTO.id());
            assertEquals(story.getTitle(), minimalStoryDTO.title());
        }

        @Test
        @DisplayName("Should return null when mapping a null Story entity to MinimalStoryDTO")
        void shouldReturnNullWhenMappingNullStoryEntityToMinimalStoryDTO() {
            MinimalStoryDTO minimalStoryDTO = storyMapper.toMinimalStoryDTO(null);

            assertNull(minimalStoryDTO);
        }
    }

    @Nested
    class toDashBoardDTO {
        @Test
        @DisplayName("Should map Story entity to StoryDashboardDTO maintaining the same id, title and plot and setting the paragraphCount and orphanChoicesCount")
        void shouldMapStoryEntityToStoryDashboardDTOMaintainingIdTitleAndPlot() {
            Story story = getStory();
            Integer paragraphCount = 5;
            Integer orphanChoicesCount = 2;
            Integer itemCount = 3;
            Integer attributeCount = 1;
            Integer enemyCount = 0;

            StoryDashboardDTO dashboardDTO = storyMapper.toStoryDashboardDTO(story, paragraphCount, orphanChoicesCount, itemCount, attributeCount, enemyCount);

            assertEquals(story.getId(), dashboardDTO.id());
            assertEquals(story.getTitle(), dashboardDTO.title());
            assertEquals(story.getPlot(), dashboardDTO.plot());
            assertEquals(paragraphCount, dashboardDTO.paragraphCount());
            assertEquals(orphanChoicesCount, dashboardDTO.orphanChoicesCount());
            assertEquals(itemCount, dashboardDTO.itemCount());
            assertEquals(attributeCount, dashboardDTO.attributeCount());
            assertEquals(enemyCount, dashboardDTO.enemyCount());
        }

        @Test
        @DisplayName("Should return null when mapping a null Story entity to StoryDashboardDTO")
        void shouldReturnNullWhenMappingNullStoryEntityToStoryDashboardDTO() {
            StoryDashboardDTO dashboardDTO = storyMapper.toStoryDashboardDTO((Story) null, null, null, null, null, null);

            assertNull(dashboardDTO);
        }

        @Test
        @DisplayName("Should map null Story entity to StoryDashboardDTO with paragraphCount and orphanChoicesCount set")
        void shouldMapNullStoryEntityToStoryDashboardDTOWithParagraphCountAndOrphanChoicesCount() {
            Integer paragraphCount = 5;
            Integer orphanChoicesCount = 2;
            Integer itemCount = 3;
            Integer attributeCount = 1;
            Integer enemyCount = 0;

            StoryDashboardDTO dashboardDTO = storyMapper.toStoryDashboardDTO(null, paragraphCount, orphanChoicesCount, itemCount, attributeCount, enemyCount);

            assertNull(dashboardDTO.id());
            assertNull(dashboardDTO.title());
            assertNull(dashboardDTO.plot());
            assertEquals(paragraphCount, dashboardDTO.paragraphCount());
            assertEquals(orphanChoicesCount, dashboardDTO.orphanChoicesCount());
            assertEquals(itemCount, dashboardDTO.itemCount());
            assertEquals(attributeCount, dashboardDTO.attributeCount());
            assertEquals(enemyCount, dashboardDTO.enemyCount());
        }
    }

}