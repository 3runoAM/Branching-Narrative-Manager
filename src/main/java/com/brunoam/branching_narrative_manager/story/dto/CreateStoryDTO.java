package com.brunoam.branching_narrative_manager.story.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Builder;

@Builder(toBuilder = true)
public record CreateStoryDTO(
        @Size(max = 100)
        @NotBlank
        String title,

        @Size(max = 10000)
        @NotBlank
        String plot
) {
}