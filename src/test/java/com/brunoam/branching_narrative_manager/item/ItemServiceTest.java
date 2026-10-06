package com.brunoam.branching_narrative_manager.item;

import com.brunoam.branching_narrative_manager.item.dto.ItemByStoryIdSearchDTO;
import com.brunoam.branching_narrative_manager.item.dto.ItemDTO;
import com.brunoam.branching_narrative_manager.item.dto.MinimalItemDTO;
import com.brunoam.branching_narrative_manager.item.dto.MinimalSelectItemDTO;
import com.brunoam.branching_narrative_manager.shared.dto.PageableResultDTO;
import com.brunoam.branching_narrative_manager.shared.dto.SearchDTO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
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

    @InjectMocks
    private  ItemService itemService;

    private ItemDTO getValidItemDTO() {
        return ItemDTO.builder()
                .name("Golden Key")
                .description("A really shiny key, made of pure gold")
                .prefix("")
                .decimalPlaces(0)
                .tagGroup("key")
                .storyId(UUID.fromString("0ed0367f-8fd2-4163-a9aa-d8597f47f113"))
                .build();
    }

    private Item getValidItem() {
        var item = new Item();
        item.setId(UUID.fromString("0ed0367f-8fd2-4163-a9aa-d8597f47f113"));
        item.setName("Golden Key");
        item.setDescription("A really shiny key, made of pure gold");
        item.setPrefix("");
        item.setDecimalPlaces(0);
        item.setTagGroup("key");
        return item;
    }

    private MinimalItemDTO getValidMinimalStoryDTO() {
        return MinimalItemDTO.builder()
                .id(UUID.fromString("0ed0367f-8fd2-4163-a9aa-d8597f47f113"))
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

            when(itemMapper.toEntity(itemDTO)).thenReturn(item);
            when(itemRepository.save(item)).thenReturn(item);

            itemService.createItem(itemDTO);

            verify(itemRepository).save(item);
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when null ItemDTO is provided")
        void shouldThrowIllegalArgumentExceptionWhen_NullItemDTOIsProvided() {
            var exception = assertThrows(IllegalArgumentException.class, () -> itemService.createItem(null));

            verify(itemRepository, never()).save(any(Item.class));
            assertEquals("ItemDTO cannot be null", exception.getMessage());
        }
    }

    @Nested
    class getItem {
        @Test
        @DisplayName("Should return ItemDTO when valid itemId is provided")
        void shouldReturnItemDTOWhen_ValidItemIdIsProvided() {
            UUID itemId = UUID.fromString("0ed0367f-8fd2-4163-a9aa-d8597f47f113");
            Item item = getValidItem();
            ItemDTO itemDTO = getValidItemDTO();

            when(itemRepository.findItemById(itemId)).thenReturn(item);
            when(itemMapper.toDTO(item)).thenReturn(itemDTO);

            ItemDTO result = itemService.getItem(itemId);

            verify(itemRepository).findItemById(itemId);
            verify(itemMapper).toDTO(item);
            assertEquals(itemDTO, result);
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when null itemId is provided")
        void shouldThrowIllegalArgumentExceptionWhen_NullItemIdIsProvided() {
            var exception = assertThrows(IllegalArgumentException.class, () -> itemService.getItem(null));

            verify(itemRepository, never()).findItemById(any(UUID.class));
            assertEquals("Item not found for ID: null", exception.getMessage());
        }
    }

    @Nested
    class searchItemsByStory {
        @Test
        @DisplayName("Should return PageableResultDTO when valid storyId and searchDTO are provided")
        void shouldReturnPageableResultDTOWhen_ValidStoryIdAndSearchDTOAreProvided() {
            UUID storyId = UUID.fromString("0ed0367f-8fd2-4163-a9aa-d8597f47f113");
            ItemByStoryIdSearchDTO searchDTO = new ItemByStoryIdSearchDTO(storyId, "key", 1, 10);
            List<MinimalItemDTO> expectedItems = List.of(getValidMinimalStoryDTO());
            PageableResultDTO<List<MinimalItemDTO>> expectedResult = new PageableResultDTO<>(expectedItems, 1L, 1, 10);

            when(itemRepository.searchItemsByStoryId(storyId, searchDTO.searchTerm(), searchDTO.pageNumber(), searchDTO.limit())).thenReturn(expectedResult);

            PageableResultDTO<List<MinimalItemDTO>> result = itemService.searchItemsByStory(storyId, searchDTO);

            verify(itemRepository).searchItemsByStoryId(storyId, searchDTO.searchTerm(), searchDTO.pageNumber(), searchDTO.limit());
            assertEquals(expectedResult, result);
        }
    }

    @Nested
    class updateItem {
        @Test
        @DisplayName("Should update an item when valid itemId and ItemDTO are provided")
        void shouldUpdateItemWhen_ValidItemIdAndItemDTOAreProvided() {
            UUID itemId = UUID.fromString("0ed0367f-8fd2-4163-a9aa-d8597f47f113");
            ItemDTO itemDTO = getValidItemDTO();
            Item updatedItem = getValidItem();
            ItemDTO updatedItemDTO = getValidItemDTO();

            when(itemMapper.toEntity(itemId, itemDTO)).thenReturn(updatedItem);
            when(itemRepository.save(updatedItem)).thenReturn(updatedItem);
            when(itemMapper.toDTO(updatedItem)).thenReturn(updatedItemDTO);

            ItemDTO result = itemService.updateItem(itemId, itemDTO);

            verify(itemRepository).save(updatedItem);
            verify(itemMapper).toDTO(updatedItem);
            assertEquals(updatedItemDTO, result);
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
            UUID itemId = UUID.fromString("0ed0367f-8fd2-4163-a9aa-d8597f47f113");

            when(itemRepository.existsById(itemId)).thenReturn(true);

            itemService.deleteItem(itemId);

            verify(itemRepository).deleteById(itemId);
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when null itemId is provided")
        void shouldThrowIllegalArgumentExceptionWhen_NullItemIdIsProvided() {
            UUID itemId = UUID.fromString("0ed0367f-8fd2-4163-a9aa-d8597f47f113");

            when(itemRepository.existsById(itemId)).thenReturn(false);

            var exception = assertThrows(IllegalArgumentException.class, () -> itemService.deleteItem(itemId));

            verify(itemRepository, never()).deleteById(any(UUID.class));
            assertEquals("Item not found for ID: 0ed0367f-8fd2-4163-a9aa-d8597f47f113", exception.getMessage());
        }
    }

    @Nested
    class countItemsByStory {
        @Test
        @DisplayName("Should return the count of items when valid storyId is provided")
        void shouldReturnCountOfItemsWhen_ValidStoryIdIsProvided() {
            UUID storyId = UUID.fromString("0ed0367f-8fd2-4163-a9aa-d8597f47f113");
            Integer expectedCount = 5;

            when(itemRepository.countItemsByStoryId(storyId)).thenReturn(expectedCount);

            Integer result = itemService.countItemsByStory(storyId);

            verify(itemRepository).countItemsByStoryId(storyId);
            assertEquals(expectedCount, result);
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when null storyId is provided")
        void shouldThrowIllegalArgumentExceptionWhen_NullStoryIdIsProvided() {
            var exception = assertThrows(IllegalArgumentException.class, () -> itemService.countItemsByStory(null));

            verify(itemRepository, never()).countItemsByStoryId(any(UUID.class));
            assertEquals("Story ID cannot be null", exception.getMessage());
        }
    }

    @Nested
    class getAllMinimalItemsByStoryId {
        @Test
        @DisplayName("Should return a list of MinimalSelectItemDTO when valid storyId is provided")
        void shouldReturnListOfMinimalItemDTOWhen_ValidStoryIdIsProvided() {
            UUID storyId = UUID.fromString("0ed0367f-8fd2-4163-a9aa-d8597f47f113");
            List<MinimalSelectItemDTO> expectedItems = List.of(new MinimalSelectItemDTO(UUID.randomUUID(), "Golden Key"));

            when(itemRepository.findAllMinimalItemsByStoryId(storyId)).thenReturn(expectedItems);

            List<MinimalSelectItemDTO> result = itemService.getAllMinimalItemsByStoryId(storyId);

            verify(itemRepository).findAllMinimalItemsByStoryId(storyId);
            assertEquals(expectedItems, result);
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when null storyId is provided")
        void shouldThrowIllegalArgumentExceptionWhen_NullStoryIdIsProvided() {
            var exception = assertThrows(IllegalArgumentException.class, () -> itemService.getAllMinimalItemsByStoryId(null));

            verify(itemRepository, never()).findAllMinimalItemsByStoryId(any(UUID.class));
            assertEquals("Story ID cannot be null", exception.getMessage());
        }
    }
}
