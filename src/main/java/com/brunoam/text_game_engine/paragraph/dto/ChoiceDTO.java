package com.brunoam.text_game_engine.paragraph.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Builder;

@Builder(toBuilder = true)
public record ChoiceDTO(
        @NotBlank String destinationNumber,
        @NotBlank String description
) {
}
