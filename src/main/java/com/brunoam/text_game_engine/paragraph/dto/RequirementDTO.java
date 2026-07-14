package com.brunoam.text_game_engine.paragraph.dto;

import com.brunoam.text_game_engine.paragraph.RequirementType;

public record RequirementDTO(
        RequirementType type,
        String requirementRef
) {
}
