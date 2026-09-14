package com.brunoam.branching_narrative_manager.item.dto;

import lombok.Builder;

import java.util.UUID;

@Builder(toBuilder = true)
public record MinimalItemDTO(
        UUID id,
        String name,
        String prefix,
        String tagGroup
) {
}
