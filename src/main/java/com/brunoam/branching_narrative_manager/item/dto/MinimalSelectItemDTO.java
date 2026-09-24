package com.brunoam.branching_narrative_manager.item.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Builder;

import java.util.UUID;

@Builder(toBuilder = true)
public record MinimalSelectItemDTO(
        UUID id,
        String name
) {
}