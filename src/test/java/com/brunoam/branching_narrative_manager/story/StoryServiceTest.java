package com.brunoam.branching_narrative_manager.story;

import com.brunoam.branching_narrative_manager.compartilhado.dto.PageableResultDTO;
import com.brunoam.branching_narrative_manager.story.dto.CreateStoryDTO;
import com.brunoam.branching_narrative_manager.story.dto.MinimalStoryDTO;
import com.brunoam.branching_narrative_manager.story.dto.StoryDashboardDTO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class StoryServiceTest {

    @InjectMocks
    private StoryService storyService;

    @Mock
    private StoryRepository storyRepository;

    @Mock
    private StoryMapper storyMapper;

    private Story getStoryEntity() {
        Story story = new Story();

        story.setId(UUID.fromString("5e9a5494-e1c2-4522-bfef-d12ce47ce057"));
        story.setTitle("Valid Title");
        story.setPlot("Valid Plot Summary");
        story.setParagraphs(List.of());

        return story;
    }

    @Nested
    class createStory {
        private CreateStoryDTO getValidCreateStoryDTO() {
            return new CreateStoryDTO("Valid Title", "Valid Plot Summary");
        }

        @Test
        @DisplayName("Should create a Story when valid data is provided")
        void shouldCreateStory_WhenValidDataIsProvided() {
            CreateStoryDTO storyDTO = getValidCreateStoryDTO();
            Story storyEntity = getStoryEntity();

            when(storyMapper.toEntity(storyDTO)).thenReturn(storyEntity);
            when(storyRepository.getByIdAndTitle(null, storyEntity.getTitle())).thenReturn(java.util.Optional.empty());
            when(storyRepository.save(any(Story.class))).thenReturn(storyEntity);

            storyService.createStory(storyDTO);

            verify(storyRepository).save(storyEntity);
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when invalid data is provided")
        void shouldThrowException_WhenInvalidDataIsProvided() {
            var exception = assertThrows(IllegalArgumentException.class, () -> storyService.createStory(null));

            verify(storyRepository, never()).getByIdAndTitle(null, null);
            verify(storyRepository, never()).save(any(Story.class));

            assertEquals("Invalid story data", exception.getMessage());
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when a Story with the same title already exists")
        void shouldThrowException_WhenStoryWithSameTitleExists() {
            CreateStoryDTO storyDTO = getValidCreateStoryDTO();
            Story storyEntity = getStoryEntity();

            when(storyMapper.toEntity(storyDTO)).thenReturn(storyEntity);
            when(storyRepository.getByIdAndTitle(null, storyEntity.getTitle())).thenReturn(Optional.of(storyEntity));

            var exception = assertThrows(IllegalArgumentException.class, () -> storyService.createStory(storyDTO));

            assertEquals("A story with this title already exists", exception.getMessage());
            verify(storyRepository, never()).save(any(Story.class));
        }
    }

    @Nested
    class getStory {
        @Test
        @DisplayName("Should return a StoryDashboardDTO when the story exists")
        void shouldReturnStoryDashboard_WhenItExists() {
            UUID storyID = UUID.fromString("5e9a5494-e1c2-4522-bfef-d12ce47ce057");
            Story storyEntity = getStoryEntity();
            StoryDashboardDTO expectedDTO = new StoryDashboardDTO(storyID, "Valid Title", "Valid Plot Summary", 5, 2);

            when(storyRepository.findById(storyID)).thenReturn(Optional.of(storyEntity));
            when(storyRepository.countParagraphsFromStoryById(storyID)).thenReturn(5L);
            when(storyRepository.countOrphanChoicesByStoryId(storyID)).thenReturn(2L);
            when(storyMapper.toStoryDashboardDTO(storyEntity, 5, 2)).thenReturn(expectedDTO);

            storyService.getStory(storyID);
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when the story does not exist")
        void shouldThrowException_WhenStoryDoesNotExist() {
            UUID storyID = UUID.fromString("5e9a5494-e1c2-4522-bfef-d12ce47ce057");

            when(storyRepository.findById(storyID)).thenReturn(Optional.empty());

            var exception = assertThrows(IllegalArgumentException.class, () -> storyService.getStory(storyID));

            assertEquals("Story not found with id: " + storyID, exception.getMessage());
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when the story ID is null")
        void shouldThrowException_WhenStoryIdIsNull() {
            var exception = assertThrows(IllegalArgumentException.class, () -> storyService.getStory(null));

            assertEquals("Story ID cannot be null", exception.getMessage());
        }

    }

    @Nested
    class search {
        @Test
        @DisplayName("Should call the repository's searchStories method with the correct parameters")
        void shouldCallRepositorySearchStoriesWithCorrectParameters() {
            String searchTerm = "test";
            Integer pageNumber = 1;
            Integer limit = 10;
            List<MinimalStoryDTO> expectedStories = List.of(new MinimalStoryDTO(UUID.randomUUID(), "Test Story"));
            PageableResultDTO<List<MinimalStoryDTO>> expectedResult = new PageableResultDTO<>(expectedStories, 1L, 1, 10);

            when(storyRepository.searchStories(searchTerm, pageNumber, limit)).thenReturn(expectedResult);

            storyService.search(searchTerm, pageNumber, limit);

            verify(storyRepository, times(1)).searchStories(searchTerm, pageNumber, limit);

        }
    }
}
