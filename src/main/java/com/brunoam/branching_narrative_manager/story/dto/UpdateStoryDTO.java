package com.brunoam.branching_narrative_manager.story.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Builder;

import java.util.UUID;

@Builder(toBuilder = true)
public record UpdateStoryDTO(
        @JsonIgnore
        UUID id,

        @Size(max = 100)
        @NotBlank
        String title,

        @Size(max = 10000)
        @NotBlank
        String plot
) {
}
