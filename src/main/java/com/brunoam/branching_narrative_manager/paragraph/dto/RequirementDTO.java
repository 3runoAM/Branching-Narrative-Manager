package com.brunoam.branching_narrative_manager.paragraph.dto;


import com.brunoam.branching_narrative_manager.item.dto.MinimalSelectItem;
import com.brunoam.branching_narrative_manager.paragraph.OperationChoiceRequirement;
import lombok.Builder;

@Builder(toBuilder = true)
public record RequirementDTO(
        MinimalSelectItem item,
        Long quantityNeeded,
        OperationChoiceRequirement operationChoiceRequirement
) {
}
