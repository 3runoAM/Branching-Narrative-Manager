package com.brunoam.branching_narrative_manager.attribute.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Builder;

import java.util.UUID;

@Builder(toBuilder = true)
public record MinimalAttributeSelectDTO (
        UUID id,
        String name
) {
}