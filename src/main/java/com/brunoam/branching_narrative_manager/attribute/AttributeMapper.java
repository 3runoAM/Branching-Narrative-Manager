package com.brunoam.branching_narrative_manager.attribute;


import com.brunoam.branching_narrative_manager.attribute.dto.AttributeDTO;
import com.brunoam.branching_narrative_manager.story.Story;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.UUID;

@Mapper(componentModel = "spring", uses = {})
public interface AttributeMapper {
    @Mapping(target = "id", source = "attributeId")
    @Mapping(target = "story", source = "storyId", qualifiedByName = "storyIdToStoryOnAtrtibute")
    Attribute toEntity(AttributeDTO attributeDTO);

    @Mapping(target = "storyId", source = "story.id")
    @Mapping(target = "attributeId", source = "id")
    AttributeDTO toDTO(Attribute attribute);

    @Named("storyIdToStoryOnAtrtibute")
    default Story storyIdToStory(UUID storyId) {
        Story story = new Story();
        story.setId(storyId);
        return story;
    }
}
