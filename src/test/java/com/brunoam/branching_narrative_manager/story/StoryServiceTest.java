package com.brunoam.branching_narrative_manager.story;

import com.brunoam.branching_narrative_manager.item.ItemFacade;
import com.brunoam.branching_narrative_manager.security.SecurityUtils;
import com.brunoam.branching_narrative_manager.shared.dto.PageableResultDTO;
import com.brunoam.branching_narrative_manager.story.dto.CreateStoryDTO;
import com.brunoam.branching_narrative_manager.story.dto.MinimalStoryDTO;
import com.brunoam.branching_narrative_manager.story.dto.StoryDashboardDTO;
import com.brunoam.branching_narrative_manager.story.dto.UpdateStoryDTO;
import com.brunoam.branching_narrative_manager.user.UserRepository;
import com.brunoam.branching_narrative_manager.user.Users;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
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

    @Mock
    private UserRepository userRepository;

    private Story getStoryEntity() {
        Users user = new Users();
        user.setId(UUID.fromString("6120665c-9aee-431a-9818-d9c361633747"));
        user.setEmail("user@email.com");
        user.setPassword("password123456");

        Story story = new Story();

        story.setId(UUID.fromString("5e9a5494-e1c2-4522-bfef-d12ce47ce057"));
        story.setTitle("Valid Title");
        story.setPlot("Valid Plot Summary");
        story.setParagraphs(List.of());
        story.setUsers(user);

        return story;
    }

    private Story getUpdatedStoryEntity() {
        Users user = new Users();
        user.setId(UUID.fromString("6120665c-9aee-431a-9818-d9c361633747"));
        user.setEmail("user@email.com");
        user.setPassword("password123456");

        Story story = new Story();

        story.setId(UUID.fromString("5e9a5494-e1c2-4522-bfef-d12ce47ce057"));
        story.setTitle("Updated Title");
        story.setPlot("Updated Plot Summary");
        story.setUsers(user);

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
            Users user = storyEntity.getUsers();
            UUID userId = user.getId();

            try (MockedStatic<SecurityUtils> securityMock = mockStatic(SecurityUtils.class)) {
                securityMock.when(SecurityUtils::getCurrentUserId).thenReturn(userId);

                when(storyMapper.toEntity(storyDTO)).thenReturn(storyEntity);
                when(storyRepository.findByTitleAndUsersId(storyEntity.getTitle(), userId)).thenReturn(Optional.empty());
                when(userRepository.getReferenceById(userId)).thenReturn(user);
                when(storyRepository.save(any(Story.class))).thenReturn(storyEntity);

                storyService.createStory(storyDTO);

                verify(storyRepository).save(storyEntity);
            }
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when invalid data is provided")
        void shouldThrowException_WhenInvalidDataIsProvided() {
            var exception = assertThrows(IllegalArgumentException.class, () -> storyService.createStory(null));

            verify(storyRepository, never()).findByTitleAndUsersId(null, null);
            verify(storyRepository, never()).save(any(Story.class));

            assertEquals("Invalid story data", exception.getMessage());
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when a Story with the same title already exists")
        void shouldThrowException_WhenStoryWithSameTitleExists() {
            CreateStoryDTO storyDTO = getValidCreateStoryDTO();
            Story storyEntity = getStoryEntity();
            Users user = storyEntity.getUsers();
            UUID userId = user.getId();

            try (MockedStatic<SecurityUtils> securityMock = mockStatic(SecurityUtils.class)) {
                securityMock.when(SecurityUtils::getCurrentUserId).thenReturn(userId);

                when(storyMapper.toEntity(storyDTO)).thenReturn(storyEntity);
                when(storyRepository.findByTitleAndUsersId(storyEntity.getTitle(), userId))
                        .thenReturn(Optional.of(storyEntity));

                var exception = assertThrows(IllegalArgumentException.class, () -> storyService.createStory(storyDTO));

                assertEquals("A story with this title already exists", exception.getMessage());
                verify(storyRepository, never()).save(any(Story.class));
            }
        }
    }

    @Nested
    class getStory {
        @Test
        @DisplayName("Should return a StoryDashboardDTO when the story exists")
        void shouldReturnStoryDashboard_WhenItExists() {
            UUID storyID = UUID.fromString("5e9a5494-e1c2-4522-bfef-d12ce47ce057");
            Story storyEntity = getStoryEntity();
            StoryDashboardDTO expectedDTO = new StoryDashboardDTO(storyID, "Valid Title", "Valid Plot Summary", 5, 2, 3, 1, 0);
            Users user = storyEntity.getUsers();
            UUID userId = user.getId();

            try (MockedStatic<SecurityUtils> securityMock = mockStatic(SecurityUtils.class)) {
                securityMock.when(SecurityUtils::getCurrentUserId).thenReturn(userId);

                when(storyRepository.getByIdAndUsersId(storyID, userId)).thenReturn(Optional.of(storyEntity));
                when(storyRepository.countParagraphsFromStoryByIdAndUsersId(storyID, userId)).thenReturn(5L);
                when(storyRepository.countOrphanChoicesByStoryIdAndUsersId(storyID, userId)).thenReturn(2L);
                when(storyRepository.countItemsByStoryIdAndUsersId(storyID, userId)).thenReturn(3L);
                when(storyRepository.countAttributesByStoryIdAndUsersId(storyID, userId)).thenReturn(1L);
                when(storyRepository.countEnemiesByStoryIdAndUsersId(storyID, userId)).thenReturn(0L);
                when(storyMapper.toStoryDashboardDTO(storyEntity, 5, 2, 3, 1, 0)).thenReturn(expectedDTO);

                storyService.getStory(storyID);
            }
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when the story does not exist")
        void shouldThrowException_WhenStoryDoesNotExist() {
            UUID storyID = UUID.fromString("5e9a5494-e1c2-4522-bfef-d12ce47ce057");
            UUID userId = UUID.fromString("6120665c-9aee-431a-9818-d9c361633747");

            try (MockedStatic<SecurityUtils> securityMock = mockStatic(SecurityUtils.class)) {
                securityMock.when(SecurityUtils::getCurrentUserId).thenReturn(userId);

                when(storyRepository.getByIdAndUsersId(storyID, userId)).thenReturn(Optional.empty());

                var exception = assertThrows(IllegalArgumentException.class, () -> storyService.getStory(storyID));

                assertEquals("Story not found with id: " + storyID, exception.getMessage());
            }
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
            UUID userId = UUID.randomUUID();

            try (MockedStatic<SecurityUtils> securityMock = mockStatic(SecurityUtils.class)) {
                securityMock.when(SecurityUtils::getCurrentUserId).thenReturn(userId);

                when(storyRepository.searchStories(searchTerm, pageNumber, limit, userId)).thenReturn(expectedResult);

                storyService.search(searchTerm, pageNumber, limit);

                verify(storyRepository, times(1)).searchStories(searchTerm, pageNumber, limit, userId);
            }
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
            UUID userId = storyEntity.getUsers().getId();

            try (MockedStatic<SecurityUtils> securityMock = mockStatic(SecurityUtils.class)) {
                securityMock.when(SecurityUtils::getCurrentUserId).thenReturn(userId);

                when(storyRepository.getByIdAndUsersId(storyID, userId)).thenReturn(Optional.of(storyEntity));
                when(storyMapper.toMinimalStoryDTO(storyEntity)).thenReturn(expectedDTO);

                storyService.getMinimalStory(storyID);
            }
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when the story does not exist")
        void shouldThrowException_WhenStoryDoesNotExist() {
            UUID storyID = UUID.fromString("5e9a5494-e1c2-4522-bfef-d12ce47ce057");
            UUID userId = UUID.fromString("6120665c-9aee-431a-9818-d9c361633747");

            try (MockedStatic<SecurityUtils> securityMock = mockStatic(SecurityUtils.class)) {
                securityMock.when(SecurityUtils::getCurrentUserId).thenReturn(userId);

                when(storyRepository.getByIdAndUsersId(storyID, userId)).thenReturn(Optional.empty());

                var exception = assertThrows(IllegalArgumentException.class, () -> storyService.getMinimalStory(storyID));

                assertEquals("Story not found with id: " + storyID, exception.getMessage());
            }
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
            UUID storyId = UUID.fromString("5e9a5494-e1c2-4522-bfef-d12ce47ce057");
            UpdateStoryDTO updateStoryDTO = new UpdateStoryDTO(storyId, "Updated Title", "Updated Plot Summary");
            Story updatedStoryEntity = getUpdatedStoryEntity();
            updatedStoryEntity.setId(storyId);

            Users user = updatedStoryEntity.getUsers();
            UUID userId = user.getId();

            try (MockedStatic<SecurityUtils> securityMock = mockStatic(SecurityUtils.class)) {
                securityMock.when(SecurityUtils::getCurrentUserId).thenReturn(userId);

                when(storyMapper.toEntity(updateStoryDTO)).thenReturn(updatedStoryEntity);
                when(storyRepository.getByIdAndUsersId(storyId, userId)).thenReturn(Optional.of(updatedStoryEntity));
                when(storyRepository.findByTitleAndUsersId(updatedStoryEntity.getTitle(), userId)).thenReturn(Optional.empty());
                when(userRepository.getReferenceById(userId)).thenReturn(user);
                when(storyRepository.save(any(Story.class))).thenReturn(updatedStoryEntity);

                storyService.updateStory(updateStoryDTO);

                verify(storyRepository).save(updatedStoryEntity);
            }
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when story with the same title already exists")
        void shouldThrowException_WhenStoryWithSameTitleExists() {
            UUID storyId = UUID.fromString("5e9a5494-e1c2-4522-bfef-d12ce47ce057");
            UpdateStoryDTO updateStoryDTO = new UpdateStoryDTO(storyId, "Updated Title", "Updated Plot Summary");

            Story updatedStoryEntity = getUpdatedStoryEntity();
            updatedStoryEntity.setId(storyId);

            Story existingStoryEntity = getStoryEntity();
            existingStoryEntity.setId(UUID.fromString("1fd2b584-3a58-4855-9e52-2ed54b4656f1"));

            UUID userId = updatedStoryEntity.getUsers().getId();

            try (MockedStatic<SecurityUtils> securityMock = mockStatic(SecurityUtils.class)) {
                securityMock.when(SecurityUtils::getCurrentUserId).thenReturn(userId);

                when(storyMapper.toEntity(updateStoryDTO)).thenReturn(updatedStoryEntity);
                when(storyRepository.getByIdAndUsersId(storyId, userId)).thenReturn(Optional.of(updatedStoryEntity));
                when(storyRepository.findByTitleAndUsersId(updatedStoryEntity.getTitle(), userId))
                        .thenReturn(Optional.of(existingStoryEntity));

                var exception = assertThrows(IllegalArgumentException.class,
                        () -> storyService.updateStory(updateStoryDTO));

                assertEquals("A story with this title already exists", exception.getMessage());
                verify(storyRepository, never()).save(any(Story.class));
            }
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
            UUID userId = UUID.fromString("6120665c-9aee-431a-9818-d9c361633747");

            try (MockedStatic<SecurityUtils> securityMock = mockStatic(SecurityUtils.class)) {
                securityMock.when(SecurityUtils::getCurrentUserId).thenReturn(userId);

                when(storyRepository.getByIdAndUsersId(storyId, userId)).thenReturn(Optional.of(getStoryEntity()));

                storyService.deleteStory(storyId);

                verify(storyRepository).deleteById(storyId);
            }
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