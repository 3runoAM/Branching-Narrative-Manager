package com.brunoam.branching_narrative_manager.paragraph.dto;


import com.brunoam.branching_narrative_manager.attribute.dto.AttributeDTO;
import com.brunoam.branching_narrative_manager.item.dto.ItemDTO;
import com.brunoam.branching_narrative_manager.paragraph.OperationChoiceRequirement;
import com.brunoam.branching_narrative_manager.paragraph.RequirementType;
import com.nimbusds.jose.Requirement;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

import java.util.UUID;

@Builder(toBuilder = true)
public record FullRequirementDTO(
        ItemDTO item,
        AttributeDTO attribute,
        RequirementType requirementType,
        Long quantityNeeded,
        OperationChoiceRequirement operationChoiceRequirement
) {
}
