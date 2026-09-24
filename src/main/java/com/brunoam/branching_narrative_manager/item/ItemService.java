package com.brunoam.branching_narrative_manager.item;

import com.brunoam.branching_narrative_manager.item.dto.ItemByStoryIdSearchDTO;
import com.brunoam.branching_narrative_manager.item.dto.ItemDTO;
import com.brunoam.branching_narrative_manager.item.dto.MinimalItemDTO;
import com.brunoam.branching_narrative_manager.item.dto.MinimalSelectItemDTO;
import com.brunoam.branching_narrative_manager.shared.dto.PageableResultDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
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
            .map(itemRepository::save)
            .orElseThrow(() -> new IllegalArgumentException("ItemDTO cannot be null"));;
    }

    public ItemDTO getItem(UUID itemId) {
        return Optional.ofNullable(itemId)
            .map(itemRepository::findItemById)
            .map(itemMapper::toDTO)
            .orElseThrow(() -> new IllegalArgumentException("Item not found for ID: " + itemId));
    }

    public List<MinimalSelectItemDTO> getAllMinimalItemsByStoryId(UUID storyId) {
        return Optional.ofNullable(storyId)
                .map(itemRepository::findAllMinimalItemsByStoryId)
                .orElseThrow(() -> new IllegalArgumentException("Story ID cannot be null"));
    }

    public PageableResultDTO<List<MinimalItemDTO>> searchItemsByStory(UUID storyId, ItemByStoryIdSearchDTO searchDTO) {
        return itemRepository.searchItemsByStoryId(storyId, searchDTO.searchTerm(), searchDTO.pageNumber(), searchDTO.limit());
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

    public void deleteItem(UUID itemId) {
        Optional.ofNullable(itemId)
            .ifPresent(id -> {
                if (!itemRepository.existsById(id)) {
                    throw new IllegalArgumentException("Item not found for ID: " + id);
                }
                itemRepository.deleteById(id);
            });
    }

    public Integer countItemsByStory(UUID storyId) {
        return Optional.ofNullable(storyId)
                .map(itemRepository::countItemsByStoryId)
                .orElseThrow(() -> new IllegalArgumentException("Story ID cannot be null"));
    }
}
