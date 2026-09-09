package com.brunoam.branching_narrative_manager.item;

import com.brunoam.branching_narrative_manager.item.dto.ItemDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
class ItemService {

    private final ItemRepository itemRepository;

    private final ItemMapper itemMapper;

    public void createItem(ItemDTO itemDTO) {
        Optional.ofNullable(itemDTO)
                .map(itemMapper::toEntity)
                .ifPresent(itemRepository::save);
    }

    public ItemDTO getItem(UUID itemId) {
        return Optional.ofNullable(itemId)
                .map(itemRepository::findItemById)
                .map(itemMapper::toDTO)
                .orElseThrow(() -> new IllegalArgumentException("Item not found for ID: " + itemId));
    }

    public ItemDTO updateItem(UUID itemId, ItemDTO itemDTO) {
        return Optional.ofNullable(itemId)
                .map(id -> {
                    Item updatedItem = itemMapper.toEntity(id, itemDTO);
                    return itemRepository.save(updatedItem);
                })
                .map(itemMapper::toDTO)
                .orElseThrow(() -> new IllegalArgumentException("Item ID cannot be null"));
    }

    public Integer countItemsByStory(UUID storyId) {
        return Optional.ofNullable(storyId)
                .map(itemRepository::countItemsByStoryId)
                .orElseThrow(() -> new IllegalArgumentException("Story ID cannot be null"));
    }
}
