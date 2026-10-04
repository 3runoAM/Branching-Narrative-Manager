package com.brunoam.branching_narrative_manager.paragraph;

import com.brunoam.branching_narrative_manager.item.Item;
import com.brunoam.branching_narrative_manager.item.ItemMapper;
import com.brunoam.branching_narrative_manager.paragraph.dto.FullRequirementDTO;
import com.brunoam.branching_narrative_manager.paragraph.dto.RequirementDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.UUID;

@Mapper(componentModel = "spring", uses = {ItemMapper.class})
public interface RequirementMapper {
    @Mapping(target = "item.id", source = "itemId")
    Requirement toEntity(RequirementDTO requirementDTO);

    @Mapping(target = "itemId", source = "item.id")
    RequirementDTO toDTO(Requirement requirement);

    FullRequirementDTO toFullDTO(Requirement requirement);
}