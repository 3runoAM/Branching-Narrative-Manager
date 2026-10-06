package com.brunoam.branching_narrative_manager.item;

import com.brunoam.branching_narrative_manager.item.dto.ItemByStoryIdSearchDTO;
import com.brunoam.branching_narrative_manager.item.dto.ItemDTO;
import com.brunoam.branching_narrative_manager.shared.dto.SearchDTO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class ItemFacadeTest {
    @Mock
    private ItemService itemService;

    @InjectMocks
    private ItemFacade itemFacade;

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

    @Test
    @DisplayName("Should call ItemService service when creating an item")
    void createItemShould_CallServiceMethod_WhenCreatingAnItem() {
        ItemDTO itemDTO = getValidItemDTO();

        itemFacade.createItem(itemDTO);

        verify(itemService, times(1)).createItem(itemDTO);
    }

    @Test
    @DisplayName("Should call ItemService service when getting an item by id")
    void getItemByIdShould_CallServiceMethod_WhenGettingAnItemById() {
        UUID itemId = UUID.randomUUID();

        itemFacade.getItem(itemId);

        verify(itemService, times(1)).getItem(itemId);
    }

    @Test
    @DisplayName("Should call ItemService service when updating an item")
    void updateItemShould_CallServiceMethod_WhenUpdatingAnItem() {
        UUID itemId = UUID.randomUUID();
        ItemDTO itemDTO = getValidItemDTO();

        itemFacade.updateItem(itemId, itemDTO);

        verify(itemService, times(1)).updateItem(itemId, itemDTO);
    }

    @Test
    @DisplayName("Should call ItemService service when searching items by story")
    void searchItemsByStoryShould_CallServiceMethod_WhenSearchingItemsByStory() {
        UUID storyId = UUID.randomUUID();
        ItemByStoryIdSearchDTO searchDTO = new ItemByStoryIdSearchDTO(storyId, "Key", 1, 10);

        itemFacade.searchItemsByStory(storyId, searchDTO);

        verify(itemService, times(1)).searchItemsByStory(storyId, searchDTO);
    }

    @Test
    @DisplayName("Should call ItemService service when deleting an item")
    void deleteItemShould_CallServiceMethod_WhenDeletingAnItem() {
        UUID itemId = UUID.randomUUID();

        itemFacade.deleteItem(itemId);

        verify(itemService, times(1)).deleteItem(itemId);
    }

    @Test
    @DisplayName("Should call ItemService service when counting items by story")
    void countItemsByStoryShould_CallServiceMethod_WhenCountingItemsByStory() {
        UUID storyId = UUID.randomUUID();

        itemFacade.countItemsByStory(storyId);

        verify(itemService, times(1)).countItemsByStory(storyId);
    }

    @Test
    @DisplayName("Should call ItemService service when getting all minimal items by story id")
    void getAllMinimalItemsByStoryIdShould_CallServiceMethod_WhenGettingAllMinimalItemsByStoryId() {
        UUID storyId = UUID.randomUUID();

        itemFacade.getAllMinimalItemsByStoryId(storyId);

        verify(itemService, times(1)).getAllMinimalItemsByStoryId(storyId);
    }
}
