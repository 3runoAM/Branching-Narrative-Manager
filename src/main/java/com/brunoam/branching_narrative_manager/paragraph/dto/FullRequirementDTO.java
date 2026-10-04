package com.brunoam.branching_narrative_manager.paragraph.dto;


import com.brunoam.branching_narrative_manager.item.dto.ItemDTO;
import com.brunoam.branching_narrative_manager.paragraph.OperationChoiceRequirement;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

import java.util.UUID;

@Builder(toBuilder = true)
public record FullRequirementDTO(
        ItemDTO item,
        Long quantityNeeded,
        OperationChoiceRequirement operationChoiceRequirement
) {
}
