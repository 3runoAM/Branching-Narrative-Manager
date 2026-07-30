package com.brunoam.branching_narrative_manager.story.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateStoryDTO(
        @NotBlank String title,
        @NotBlank String plotSummary
) {
}