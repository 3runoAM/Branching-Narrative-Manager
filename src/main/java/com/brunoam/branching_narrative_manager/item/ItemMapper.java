package com.brunoam.branching_narrative_manager.item;

import com.brunoam.branching_narrative_manager.item.dto.ItemDTO;
import com.brunoam.branching_narrative_manager.item.dto.MinimalSelectItemDTO;
import com.brunoam.branching_narrative_manager.story.Story;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.UUID;

@Mapper(componentModel = "spring")
public interface ItemMapper {
    @Mapping(target = "storyId", source = "story.id")
    ItemDTO toDTO(Item item);

    @Mapping(target = "story", source = "storyId", qualifiedByName = "storyIdToStory")
    Item toEntity(ItemDTO itemDTO);

    @Mapping(target = "id", source = "itemId")
    @Mapping(target = "story", source = "itemDTO.storyId", qualifiedByName = "storyIdToStory")
    Item toEntity(UUID itemId, ItemDTO itemDTO);

    Item toItem(MinimalSelectItemDTO item);

    MinimalSelectItemDTO toMinimalSelectItem(Item item);

    @Named("storyIdToStory")
    default Story storyIdToStory(UUID storyId) {
        Story story = new Story();
        story.setId(storyId);
        return story;
    }
}
