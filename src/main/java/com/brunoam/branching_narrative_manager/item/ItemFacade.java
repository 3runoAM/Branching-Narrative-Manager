package com.brunoam.branching_narrative_manager.item;

import com.brunoam.branching_narrative_manager.item.dto.ItemDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class ItemFacade {

    private final ItemService itemService;

    public Integer countItemsByStory(UUID storyId) {
        return itemService.countItemsByStory(storyId);
    }

    public ItemDTO getItem(UUID itemId) {
        return itemService.getItem(itemId);
    }
}
