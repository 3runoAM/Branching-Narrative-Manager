package com.brunoam.branching_narrative_manager.item;

import com.brunoam.branching_narrative_manager.item.dto.ItemByStoryIdSearchDTO;
import com.brunoam.branching_narrative_manager.item.dto.ItemDTO;
import com.brunoam.branching_narrative_manager.item.dto.MinimalItemDTO;
import com.brunoam.branching_narrative_manager.item.dto.MinimalSelectItemDTO;
import com.brunoam.branching_narrative_manager.security.SecurityUtils;
import com.brunoam.branching_narrative_manager.shared.dto.PageableResultDTO;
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
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ItemServiceTest {

    @Mock
    private ItemRepository itemRepository;

    @Mock
    private ItemMapper itemMapper;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ItemService itemService;

    private final UUID userId = UUID.fromString("6120665c-9aee-431a-9818-d9c361633747");
    private final UUID storyId = UUID.fromString("0ed0367f-8fd2-4163-a9aa-d8597f47f113");

    private ItemDTO getValidItemDTO() {
        return ItemDTO.builder()
                .name("Golden Key")
                .description("A really shiny key, made of pure gold")
                .prefix("")
                .decimalPlaces(0)
                .tagGroup("key")
                .storyId(storyId)
                .build();
    }

    private Item getValidItem() {
        Users user = new Users();
        user.setId(userId);
        user.setEmail("user@email.com");
        user.setPassword("password123456");

        var item = new Item();
        item.setId(storyId);
        item.setName("Golden Key");
        item.setDescription("A really shiny key, made of pure gold");
        item.setPrefix("");
        item.setDecimalPlaces(0);
        item.setTagGroup("key");
        item.setUsers(user);
        return item;
    }

    private MinimalItemDTO getValidMinimalStoryDTO() {
        return MinimalItemDTO.builder()
                .id(storyId)
                .name("Golden Key")
                .prefix("")
                .tagGroup("key")
                .build();
    }

    @Nested
    class createItem {
        @Test
        @DisplayName("Should create an item when valid ItemDTO is provided")
        void shouldCreateItemWhen_ValidItemDTOIsProvided() {
            ItemDTO itemDTO = getValidItemDTO();
            Item item = getValidItem();
            Users user = item.getUsers();

            try (MockedStatic<SecurityUtils> mockedSecurityUtils = mockStatic(SecurityUtils.class)) {
                mockedSecurityUtils.when(SecurityUtils::getCurrentUserId).thenReturn(userId);

                when(itemRepository.existsStoryByIdAndUserId(itemDTO.storyId(), userId)).thenReturn(true);
                when(itemMapper.toEntity(itemDTO)).thenReturn(item);
                when(userRepository.getReferenceById(userId)).thenReturn(user);
                when(itemRepository.save(item)).thenReturn(item);

                itemService.createItem(itemDTO);

                verify(itemRepository).existsStoryByIdAndUserId(itemDTO.storyId(), userId);
                verify(itemMapper).toEntity(itemDTO);
                verify(userRepository).getReferenceById(userId);
                verify(itemRepository).save(item);
            }
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when null ItemDTO is provided")
        void shouldThrowIllegalArgumentExceptionWhen_NullItemDTOIsProvided() {
            var exception = assertThrows(IllegalArgumentException.class, () -> itemService.createItem(null));

            verify(itemRepository, never()).save(any(Item.class));
            assertEquals("ItemDTO cannot be null", exception.getMessage());
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when story does not exist for the user")
        void shouldThrowIllegalArgumentExceptionWhen_StoryDoesNotExistForUser() {
            ItemDTO itemDTO = getValidItemDTO();

            try (MockedStatic<SecurityUtils> mockedSecurityUtils = mockStatic(SecurityUtils.class)) {
                mockedSecurityUtils.when(SecurityUtils::getCurrentUserId).thenReturn(userId);

                when(itemRepository.existsStoryByIdAndUserId(itemDTO.storyId(), userId)).thenReturn(false);

                var exception = assertThrows(IllegalArgumentException.class, () -> itemService.createItem(itemDTO));

                verify(itemRepository).existsStoryByIdAndUserId(itemDTO.storyId(), userId);
                verify(itemMapper, never()).toEntity(any(ItemDTO.class));
                verify(userRepository, never()).getReferenceById(any(UUID.class));
                verify(itemRepository, never()).save(any(Item.class));
                assertEquals("Story with ID " + itemDTO.storyId() + " does not exist", exception.getMessage());
            }
        }
    }

    @Nested
    class getItem {
        @Test
        @DisplayName("Should return ItemDTO when valid itemId is provided")
        void shouldReturnItemDTOWhen_ValidItemIdIsProvided() {
            UUID itemId = storyId;
            Item item = getValidItem();
            ItemDTO itemDTO = getValidItemDTO();

            try (MockedStatic<SecurityUtils> mockedSecurityUtils = mockStatic(SecurityUtils.class)) {
                mockedSecurityUtils.when(SecurityUtils::getCurrentUserId).thenReturn(userId);

                when(itemRepository.findItemByIdAndUsersId(itemId, userId)).thenReturn(Optional.of(item));
                when(itemMapper.toDTO(item)).thenReturn(itemDTO);

                ItemDTO result = itemService.getItem(itemId);

                verify(itemRepository).findItemByIdAndUsersId(itemId, userId);
                verify(itemMapper).toDTO(item);
                assertEquals(itemDTO, result);
            }
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when null itemId is provided")
        void shouldThrowIllegalArgumentExceptionWhen_NullItemIdIsProvided() {
            var exception = assertThrows(IllegalArgumentException.class, () -> itemService.getItem(null));

            verify(itemRepository, never()).findItemByIdAndUsersId(any(UUID.class), any(UUID.class));
            assertEquals("Item not found for ID: null", exception.getMessage());
        }
    }

    @Nested
    class searchItemsByStory {
        @Test
        @DisplayName("Should return PageableResultDTO when valid storyId and searchDTO are provided")
        void shouldReturnPageableResultDTOWhen_ValidStoryIdAndSearchDTOAreProvided() {
            ItemByStoryIdSearchDTO searchDTO = new ItemByStoryIdSearchDTO(storyId, "key", 1, 10);
            List<MinimalItemDTO> expectedItems = List.of(getValidMinimalStoryDTO());
            PageableResultDTO<List<MinimalItemDTO>> expectedResult = new PageableResultDTO<>(expectedItems, 1L, 1, 10);

            try (MockedStatic<SecurityUtils> mockedSecurityUtils = mockStatic(SecurityUtils.class)) {
                mockedSecurityUtils.when(SecurityUtils::getCurrentUserId).thenReturn(userId);

                when(itemRepository.searchItemsByStoryId(
                        storyId,
                        searchDTO.searchTerm(),
                        searchDTO.pageNumber(),
                        searchDTO.limit(),
                        userId
                )).thenReturn(expectedResult);

                PageableResultDTO<List<MinimalItemDTO>> result = itemService.searchItemsByStory(storyId, searchDTO);

                verify(itemRepository).searchItemsByStoryId(
                        storyId,
                        searchDTO.searchTerm(),
                        searchDTO.pageNumber(),
                        searchDTO.limit(),
                        userId
                );
                assertEquals(expectedResult, result);
            }
        }
    }

    @Nested
    class updateItem {
        @Test
        @DisplayName("Should update an item when valid itemId and ItemDTO are provided")
        void shouldUpdateItemWhen_ValidItemIdAndItemDTOAreProvided() {
            UUID itemId = storyId;
            ItemDTO itemDTO = getValidItemDTO();
            Item updatedItem = getValidItem();
            ItemDTO updatedItemDTO = getValidItemDTO();

            try (MockedStatic<SecurityUtils> mockedSecurityUtils = mockStatic(SecurityUtils.class)) {
                mockedSecurityUtils.when(SecurityUtils::getCurrentUserId).thenReturn(userId);

                when(itemRepository.findItemByIdAndUsersId(itemId, userId)).thenReturn(Optional.of(updatedItem));
                when(itemMapper.toEntity(itemId, itemDTO)).thenReturn(updatedItem);
                when(userRepository.getReferenceById(userId)).thenReturn(updatedItem.getUsers());
                when(itemRepository.save(updatedItem)).thenReturn(updatedItem);
                when(itemMapper.toDTO(updatedItem)).thenReturn(updatedItemDTO);

                ItemDTO result = itemService.updateItem(itemId, itemDTO);

                verify(itemRepository).findItemByIdAndUsersId(itemId, userId);
                verify(itemMapper).toEntity(itemId, itemDTO);
                verify(userRepository).getReferenceById(userId);
                verify(itemRepository).save(updatedItem);
                verify(itemMapper).toDTO(updatedItem);
                assertEquals(updatedItemDTO, result);
            }
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when null itemId is provided")
        void shouldThrowIllegalArgumentExceptionWhen_NullItemIdIsProvided() {
            ItemDTO itemDTO = getValidItemDTO();

            var exception = assertThrows(IllegalArgumentException.class, () -> itemService.updateItem(null, itemDTO));

            verify(itemRepository, never()).save(any(Item.class));
            assertEquals("Item ID cannot be null", exception.getMessage());
        }
    }

    @Nested
    class deleteItem {
        @Test
        @DisplayName("Should delete an item when valid itemId is provided")
        void shouldDeleteItemWhen_ValidItemIdIsProvided() {
            UUID itemId = storyId;
            Item item = getValidItem();

            try (MockedStatic<SecurityUtils> mockedSecurityUtils = mockStatic(SecurityUtils.class)) {
                mockedSecurityUtils.when(SecurityUtils::getCurrentUserId).thenReturn(userId);

                when(itemRepository.findItemByIdAndUsersId(itemId, userId)).thenReturn(Optional.of(item));

                itemService.deleteItem(itemId);

                verify(itemRepository).findItemByIdAndUsersId(itemId, userId);
                verify(itemRepository).deleteById(itemId);
            }
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when item is not found")
        void shouldThrowIllegalArgumentExceptionWhen_ItemIsNotFound() {
            UUID itemId = storyId;

            try (MockedStatic<SecurityUtils> mockedSecurityUtils = mockStatic(SecurityUtils.class)) {
                mockedSecurityUtils.when(SecurityUtils::getCurrentUserId).thenReturn(userId);

                when(itemRepository.findItemByIdAndUsersId(itemId, userId)).thenReturn(Optional.empty());

                var exception = assertThrows(IllegalArgumentException.class, () -> itemService.deleteItem(itemId));

                verify(itemRepository, never()).deleteById(any(UUID.class));
                assertEquals("Item not found for ID: " + itemId, exception.getMessage());
            }
        }
    }

    @Nested
    class countItemsByStory {
        @Test
        @DisplayName("Should return the count of items when valid storyId is provided")
        void shouldReturnCountOfItemsWhen_ValidStoryIdIsProvided() {
            Integer expectedCount = 5;

            try (MockedStatic<SecurityUtils> mockedSecurityUtils = mockStatic(SecurityUtils.class)) {
                mockedSecurityUtils.when(SecurityUtils::getCurrentUserId).thenReturn(userId);

                when(itemRepository.countItemsByStoryIdAndUsersId(storyId, userId)).thenReturn(expectedCount);

                Integer result = itemService.countItemsByStory(storyId);

                verify(itemRepository).countItemsByStoryIdAndUsersId(storyId, userId);
                assertEquals(expectedCount, result);
            }
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when null storyId is provided")
        void shouldThrowIllegalArgumentExceptionWhen_NullStoryIdIsProvided() {
            var exception = assertThrows(IllegalArgumentException.class, () -> itemService.countItemsByStory(null));

            verify(itemRepository, never()).countItemsByStoryIdAndUsersId(any(UUID.class), any(UUID.class));
            assertEquals("Story ID cannot be null", exception.getMessage());
        }
    }

    @Nested
    class getAllMinimalItemsByStoryId {
        @Test
        @DisplayName("Should return a list of MinimalSelectItemDTO when valid storyId is provided")
        void shouldReturnListOfMinimalItemDTOWhen_ValidStoryIdIsProvided() {
            List<MinimalSelectItemDTO> expectedItems = List.of(new MinimalSelectItemDTO(UUID.randomUUID(), "Golden Key"));

            try (MockedStatic<SecurityUtils> mockedSecurityUtils = mockStatic(SecurityUtils.class)) {
                mockedSecurityUtils.when(SecurityUtils::getCurrentUserId).thenReturn(userId);

                when(itemRepository.findAllMinimalItemsByStoryIdAndUsersId(storyId, userId)).thenReturn(expectedItems);

                List<MinimalSelectItemDTO> result = itemService.getAllMinimalItemsByStoryId(storyId);

                verify(itemRepository).findAllMinimalItemsByStoryIdAndUsersId(storyId, userId);
                assertEquals(expectedItems, result);
            }
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when null storyId is provided")
        void shouldThrowIllegalArgumentExceptionWhen_NullStoryIdIsProvided() {
            var exception = assertThrows(IllegalArgumentException.class, () -> itemService.getAllMinimalItemsByStoryId(null));

            verify(itemRepository, never()).findAllMinimalItemsByStoryIdAndUsersId(any(UUID.class), any(UUID.class));
            assertEquals("Story ID cannot be null", exception.getMessage());
        }
    }
}