package com.brunoam.branching_narrative_manager.item;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
class ItemService {

    private final ItemRepository itemRepository;

    public Integer countItemsByStory(UUID storyId) {
        return Optional.ofNullable(storyId)
                .map(itemRepository::countItemsByStoryId)
                .orElseThrow(() -> new IllegalArgumentException("Story ID cannot be null"));
    }
}
