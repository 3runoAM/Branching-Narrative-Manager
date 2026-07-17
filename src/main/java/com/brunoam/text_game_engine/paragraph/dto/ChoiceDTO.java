package com.brunoam.text_game_engine.paragraph.dto;

import com.brunoam.text_game_engine.validation.annotations.ValidRequirements;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Builder;

import java.util.List;

@ValidRequirements
@Builder(toBuilder = true)
public record ChoiceDTO(
        @NotBlank String destinationName,
        @NotBlank String description,
        @Size(max = 4) List<RequirementDTO> requirements
) {
}
