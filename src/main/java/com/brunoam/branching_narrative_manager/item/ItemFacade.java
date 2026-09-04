package com.brunoam.branching_narrative_manager.item;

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

}
