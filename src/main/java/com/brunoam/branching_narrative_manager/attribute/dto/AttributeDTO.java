package com.brunoam.branching_narrative_manager.attribute.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Builder;

import java.util.UUID;

@Builder(toBuilder = true)
public record AttributeDTO(
        UUID attributeId,
        @NotBlank
        String name,
        @Positive
        Long maxValue,
        String description,
        String prefix,
        @NotNull
        UUID storyId
) {
}
