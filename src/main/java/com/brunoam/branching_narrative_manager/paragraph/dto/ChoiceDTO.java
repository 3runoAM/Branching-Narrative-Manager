package com.brunoam.branching_narrative_manager.paragraph.dto;

import com.brunoam.branching_narrative_manager.validation.annotations.ValidRequirements;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;

import java.util.List;

@ValidRequirements
@Builder(toBuilder = true)
public record ChoiceDTO(
        @NotNull Integer destinationNumber,
        @NotBlank String description,
        @Size(max = 4) List<RequirementDTO> requirements
) {
}
