package com.brunoam.branching_narrative_manager.item;

import com.brunoam.branching_narrative_manager.item.dto.*;
import com.brunoam.branching_narrative_manager.paragraph.dto.MinimalParagraphDTO;
import com.brunoam.branching_narrative_manager.security.SecurityUtils;
import com.brunoam.branching_narrative_manager.shared.dto.PageableResultDTO;
import com.brunoam.branching_narrative_manager.user.UserRepository;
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

    private final UserRepository userRepository;

    public void createItem(ItemDTO itemDTO) {
        Optional.ofNullable(itemDTO)
                .map(dto -> {
                    var userId = SecurityUtils.getCurrentUserId();
                    if (!itemRepository.existsStoryByIdAndUserId(dto.storyId(), userId)) {
                        throw new IllegalArgumentException("Story with ID " + dto.storyId() + " does not exist");
                    }
                    var item = itemMapper.toEntity(dto);
                    item.setUsers(userRepository.getReferenceById(userId));
                    return item;
                })
                .map(itemRepository::save)
                .orElseThrow(() -> new IllegalArgumentException("ItemDTO cannot be null"));
    }

    public ItemDTO getItem(UUID itemId) {
        return Optional.ofNullable(itemId)
                .map(id -> itemRepository.findItemByIdAndUsersId(id, SecurityUtils.getCurrentUserId()).orElse(null))
                .map(itemMapper::toDTO)
                .orElseThrow(() -> new IllegalArgumentException("Item not found for ID: " + itemId));
    }

    public List<MinimalSelectItemDTO> getAllMinimalItemsByStoryId(UUID storyId) {
        return Optional.ofNullable(storyId)
                .map(id -> itemRepository.findAllMinimalItemsByStoryIdAndUsersId(id, SecurityUtils.getCurrentUserId()))
                .orElseThrow(() -> new IllegalArgumentException("Story ID cannot be null"));
    }

    public PageableResultDTO<List<MinimalItemDTO>> searchItemsByStory(UUID storyId, ItemByStoryIdSearchDTO searchDTO) {
        var userId = SecurityUtils.getCurrentUserId();
        return itemRepository.searchItemsByStoryId(storyId, searchDTO.searchTerm(), searchDTO.pageNumber(), searchDTO.limit(), userId);
    }

    public ItemDTO updateItem(UUID itemId, ItemDTO itemDTO) {
        return Optional.ofNullable(itemId)
                .map(id -> {
                    var userId = SecurityUtils.getCurrentUserId();
                    itemRepository.findItemByIdAndUsersId(id, userId)
                            .orElseThrow(() -> new IllegalArgumentException("Item not found for ID: " + id));
                    Item updatedItem = itemMapper.toEntity(id, itemDTO);
                    updatedItem.setUsers(userRepository.getReferenceById(userId));
                    return itemRepository.save(updatedItem);
                })
                .map(itemMapper::toDTO)
                .orElseThrow(() -> new IllegalArgumentException("Item ID cannot be null"));
    }

    public void deleteItem(UUID itemId) {
        Optional.ofNullable(itemId)
                .ifPresent(id -> {
                    itemRepository.findItemByIdAndUsersId(id, SecurityUtils.getCurrentUserId())
                            .orElseThrow(() -> new IllegalArgumentException("Item not found for ID: " + id));
                    itemRepository.deleteById(id);
                });
    }

    public Integer countItemsByStory(UUID storyId) {
        return Optional.ofNullable(storyId)
                .map(id -> itemRepository.countItemsByStoryIdAndUsersId(id, SecurityUtils.getCurrentUserId()))
                .orElseThrow(() -> new IllegalArgumentException("Story ID cannot be null"));
    }

    public PageableResultDTO<List<MinimalParagraphDTO>> findParagraphsByItemIdAndUserId(ParagraphsByItemIdSearchDTO searchDTO) {
        var current_user = SecurityUtils.getCurrentUserId();
        return itemRepository.findParagraphsByItemIdAndUserId(searchDTO.itemId(), searchDTO.searchTerm(), searchDTO.pageNumber(), searchDTO.limit(), current_user);
    }
}
