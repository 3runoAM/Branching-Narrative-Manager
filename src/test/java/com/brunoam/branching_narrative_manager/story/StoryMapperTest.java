package com.brunoam.branching_narrative_manager.story;

import com.brunoam.branching_narrative_manager.story.dto.CreateStoryDTO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public class StoryMapperTest {

    private final StoryMapper storyMapper = Mappers.getMapper(StoryMapper.class);

    private CreateStoryDTO getCreateStoryDTO() {
        return new CreateStoryDTO("Test Story", "This is a test plot for the story");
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


}