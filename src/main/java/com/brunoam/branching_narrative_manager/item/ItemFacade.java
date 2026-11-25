package com.brunoam.branching_narrative_manager.item;

import com.brunoam.branching_narrative_manager.item.dto.*;
import com.brunoam.branching_narrative_manager.paragraph.dto.MinimalParagraphDTO;
import com.brunoam.branching_narrative_manager.shared.dto.PageableResultDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class ItemFacade {

    private final ItemService itemService;

    public void createItem(ItemDTO itemDTO) {
        itemService.createItem(itemDTO);
    }

    public ItemDTO getItem(UUID itemId) {
        return itemService.getItem(itemId);
    }

    public PageableResultDTO<List<MinimalItemDTO>> searchItemsByStory(UUID storyId, ItemByStoryIdSearchDTO searchDTO) {
        return itemService.searchItemsByStory(storyId, searchDTO);
    }

    public ItemDTO updateItem(UUID itemId, ItemDTO itemDTO) {
        return itemService.updateItem(itemId, itemDTO);
    }

    public void deleteItem(UUID itemId) {
        itemService.deleteItem(itemId);
    }

    public Integer countItemsByStory(UUID storyId) {
        return itemService.countItemsByStory(storyId);
    }

    public List<MinimalSelectItemDTO> getAllMinimalItemsByStoryId(UUID storyId) {
        return itemService.getAllMinimalItemsByStoryId(storyId);
    }

    public PageableResultDTO<List<MinimalParagraphDTO>> findParagraphsByItemIdAndUserId(ParagraphsByItemIdSearchDTO searchDTO) {
        return itemService.findParagraphsByItemIdAndUserId(searchDTO);
    }
}
