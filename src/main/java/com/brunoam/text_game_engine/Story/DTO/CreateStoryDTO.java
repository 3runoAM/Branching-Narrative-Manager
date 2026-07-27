package com.brunoam.text_game_engine.Story.DTO;

import jakarta.validation.constraints.NotBlank;

public record CreateStoryDTO(
        @NotBlank String title,
        @NotBlank String plotSummary
) {
}
