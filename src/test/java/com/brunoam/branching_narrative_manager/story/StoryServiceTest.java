package com.brunoam.branching_narrative_manager.story;

import com.brunoam.branching_narrative_manager.item.ItemFacade;
import com.brunoam.branching_narrative_manager.shared.dto.PageableResultDTO;
import com.brunoam.branching_narrative_manager.story.dto.CreateStoryDTO;
import com.brunoam.branching_narrative_manager.story.dto.MinimalStoryDTO;
import com.brunoam.branching_narrative_manager.story.dto.StoryDashboardDTO;
import com.brunoam.branching_narrative_manager.story.dto.UpdateStoryDTO;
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
    private ItemFacade itemFacade;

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

    private Story getUpdatedStoryEntity() {
        Story story = new Story();

        story.setId(UUID.fromString("5e9a5494-e1c2-4522-bfef-d12ce47ce057"));
        story.setTitle("Updated Title");
        story.setPlot("Updated Plot Summary");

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
            when(storyRepository.findByTitle(storyEntity.getTitle())).thenReturn(java.util.Optional.empty());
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
            when(storyRepository.findByTitle(storyEntity.getTitle())).thenReturn(Optional.of(storyEntity));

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
            StoryDashboardDTO expectedDTO = new StoryDashboardDTO(storyID, "Valid Title", "Valid Plot Summary", 5, 2, 3);

            when(storyRepository.findById(storyID)).thenReturn(Optional.of(storyEntity));
            when(storyRepository.countParagraphsFromStoryById(storyID)).thenReturn(5L);
            when(storyRepository.countOrphanChoicesByStoryId(storyID)).thenReturn(2L);
            when(itemFacade.countItemsByStory(storyID)).thenReturn(3);
            when(storyMapper.toStoryDashboardDTO(storyEntity, 5, 2, 3)).thenReturn(expectedDTO);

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

    @Nested
    class getMinimalStory {
        @Test
        @DisplayName("Should return a MinimalStoryDTO when the story exists")
        void shouldReturnMinimalStory_WhenItExists() {
            UUID storyID = UUID.fromString("5e9a5494-e1c2-4522-bfef-d12ce47ce057");
            Story storyEntity = getStoryEntity();
            MinimalStoryDTO expectedDTO = new MinimalStoryDTO(storyID, "Valid Title");

            when(storyRepository.findById(storyID)).thenReturn(Optional.of(storyEntity));
            when(storyMapper.toMinimalStoryDTO(storyEntity)).thenReturn(expectedDTO);

            storyService.getMinimalStory(storyID);
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when the story does not exist")
        void shouldThrowException_WhenStoryDoesNotExist() {
            UUID storyID = UUID.fromString("5e9a5494-e1c2-4522-bfef-d12ce47ce057");

            when(storyRepository.findById(storyID)).thenReturn(Optional.empty());

            var exception = assertThrows(IllegalArgumentException.class, () -> storyService.getMinimalStory(storyID));

            assertEquals("Story not found with id: " + storyID, exception.getMessage());
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when the story ID is null")
        void shouldThrowException_WhenStoryIdIsNull() {
            var exception = assertThrows(IllegalArgumentException.class, () -> storyService.getMinimalStory(null));

            assertEquals("Story ID cannot be null", exception.getMessage());
        }
    }

    @Nested
    class UpdateStory {
        @Test
        @DisplayName("Should update a Story when valid data is provided")
        void shouldUpdateStory_WhenValidDataIsProvided() {
            UUID storyId = UUID.randomUUID();
            UpdateStoryDTO updateStoryDTO = new UpdateStoryDTO(storyId, "Updated Title", "Updated Plot Summary");
            Story updatedStoryEntity = getUpdatedStoryEntity();

            when(storyMapper.toEntity(updateStoryDTO)).thenReturn(updatedStoryEntity);
            when(storyRepository.findByTitle(updatedStoryEntity.getTitle())).thenReturn(Optional.empty());
            when(storyRepository.save(any(Story.class))).thenReturn(updatedStoryEntity);

            storyService.updateStory(updateStoryDTO);

            verify(storyRepository).save(updatedStoryEntity);
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when story with the same title already exists")
        void shouldThrowException_WhenStoryWithSameTitleExists() {
            UUID storyId = UUID.randomUUID();
            UpdateStoryDTO updateStoryDTO = new UpdateStoryDTO(storyId, "Updated Title", "Updated Plot Summary");
            Story updatedStoryEntity = getUpdatedStoryEntity();
            Story existingStoryEntity = getStoryEntity();
            existingStoryEntity.setId(storyId);

            when(storyMapper.toEntity(updateStoryDTO)).thenReturn(updatedStoryEntity);
            when(storyRepository.findByTitle(updatedStoryEntity.getTitle())).thenReturn(Optional.of(existingStoryEntity));

            var exception = assertThrows(IllegalArgumentException.class, () -> storyService.updateStory(updateStoryDTO));

            assertEquals("A story with this title already exists", exception.getMessage());
            verify(storyRepository, never()).save(any(Story.class));
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when invalid data is provided")
        void shouldThrowException_WhenInvalidDataIsProvided() {
            var exception = assertThrows(IllegalArgumentException.class, () -> storyService.updateStory(null));

            assertEquals("Invalid story data", exception.getMessage());
            verify(storyRepository, never()).save(any(Story.class));
        }
    }

    @Nested
    class DeleteStory {
        @Test
        @DisplayName("Should delete a Story when valid story ID is provided")
        void shouldDeleteStory_WhenValidStoryIdIsProvided() {
            UUID storyId = UUID.randomUUID();

            storyService.deleteStory(storyId);

            verify(storyRepository).deleteById(storyId);
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when story ID is null")
        void shouldThrowException_WhenStoryIdIsNull() {
            var exception = assertThrows(IllegalArgumentException.class, () -> storyService.deleteStory(null));

            assertEquals("Story ID cannot be null", exception.getMessage());
            verify(storyRepository, never()).deleteById(any(UUID.class));
        }
    }
}
