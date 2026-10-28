package com.brunoam.branching_narrative_manager.paragraph;

import com.brunoam.branching_narrative_manager.attribute.Attribute;
import com.brunoam.branching_narrative_manager.attribute.AttributeMapper;
import com.brunoam.branching_narrative_manager.item.Item;
import com.brunoam.branching_narrative_manager.item.ItemMapper;
import com.brunoam.branching_narrative_manager.paragraph.dto.FullRequirementDTO;
import com.brunoam.branching_narrative_manager.paragraph.dto.RequirementDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.UUID;


@Mapper(componentModel = "spring", uses = {ItemMapper.class, AttributeMapper.class})
public interface RequirementMapper {

    @Mapping(target = "item", source = "itemId", qualifiedByName = "itemIdToItem")
    @Mapping(target = "attribute", source = "attributeId", qualifiedByName = "attributeIdToAttribute")
    Requirement toEntity(RequirementDTO requirementDTO);

    @Mapping(target = "itemId", source = "item.id")
    @Mapping(target = "attributeId", source = "attribute.id")
    RequirementDTO toDTO(Requirement requirement);

    FullRequirementDTO toFullDTO(Requirement requirement);

    @Named("itemIdToItem")
    default Item itemIdToItem(UUID itemId) {
        if (itemId == null) return null;
        Item item = new Item();
        item.setId(itemId);
        return item;
    }

    @Named("attributeIdToAttribute")
    default Attribute attributeIdToAttribute(UUID attributeId) {
        if (attributeId == null) return null;
        Attribute attribute = new Attribute();
        attribute.setId(attributeId);
        return attribute;
    }
}