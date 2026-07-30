package com.brunoam.branching_narrative_manager.paragraph.dto;

import com.brunoam.branching_narrative_manager.paragraph.RequirementType;
import lombok.Builder;

@Builder(toBuilder = true)
public record RequirementDTO(
        RequirementType type,
        String requirementRef
) {
}
