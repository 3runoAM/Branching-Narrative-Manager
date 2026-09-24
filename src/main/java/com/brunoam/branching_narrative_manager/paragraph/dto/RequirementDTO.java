package com.brunoam.branching_narrative_manager.paragraph.dto;


import com.brunoam.branching_narrative_manager.item.dto.MinimalSelectItemDTO;
import com.brunoam.branching_narrative_manager.paragraph.OperationChoiceRequirement;
import lombok.Builder;

@Builder(toBuilder = true)
public record RequirementDTO(
        MinimalSelectItemDTO item,
        Long quantityNeeded,
        OperationChoiceRequirement operationChoiceRequirement
) {
}
