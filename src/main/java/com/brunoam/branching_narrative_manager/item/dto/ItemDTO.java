package com.brunoam.branching_narrative_manager.item.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;

import java.util.UUID;

@Builder(toBuilder = true)
public record ItemDTO(
        @NotNull UUID storyId,
        UUID itemId,
        @NotBlank @Size(max = 80) String name,
        @Size(max = 200) String description,
        @Size(max = 10) String prefix,
        @NotNull @Max(2) Integer decimalPlaces,
        @Size(max = 10) String tagGroup
) {
}
