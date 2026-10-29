package com.brunoam.branching_narrative_manager.paragraph.dto;


import com.brunoam.branching_narrative_manager.paragraph.OperationChoiceRequirement;
import com.brunoam.branching_narrative_manager.paragraph.RequirementType;
import com.brunoam.branching_narrative_manager.validation.annotations.ValidRequirementTarget;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

import java.util.UUID;

@ValidRequirementTarget
@Builder(toBuilder = true)
public record RequirementDTO(
        UUID itemId,
        UUID attributeId,
        @NotNull RequirementType requirementType,
        @NotNull Long quantityNeeded,
        @NotNull OperationChoiceRequirement operationChoiceRequirement
) {
}
