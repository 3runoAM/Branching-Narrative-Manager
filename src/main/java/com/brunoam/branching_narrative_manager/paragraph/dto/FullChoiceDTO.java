package com.brunoam.branching_narrative_manager.paragraph.dto;

import lombok.Builder;

import java.util.List;

@Builder(toBuilder = true)
public record FullChoiceDTO(
        Integer destinationNumber,
        String description,
        List<FullRequirementDTO> requirements,
        List<FullItemChoiceDTO> itemChoices
) {
}
