package com.brunoam.text_game_engine.paragraph.dto;

import com.brunoam.text_game_engine.paragraph.RequirementType;
import lombok.Builder;

@Builder(toBuilder = true)
public record RequirementDTO(
        RequirementType type,
        String requirementRef
) {
}
