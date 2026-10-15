package com.brunoam.branching_narrative_manager.paragraph.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.UUID;

public record ItemChoiceDTO(
        @NotNull
        UUID itemId,
        @NotNull
        @Positive
        Long quantityGiven
) {
}
