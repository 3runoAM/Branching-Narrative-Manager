package com.brunoam.branching_narrative_manager.paragraph;

import com.brunoam.branching_narrative_manager.item.ItemMapper;
import com.brunoam.branching_narrative_manager.paragraph.dto.RequirementDTO;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = {ItemMapper.class})
public interface RequirementMapper {
    RequirementDTO toDTO(Requirement requirement);

    Requirement toEntity(RequirementDTO requirementDTO);

}
