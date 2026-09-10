package com.brunoam.branching_narrative_manager.item.dto;

import java.util.UUID;

public record MinimalItemDTO(
        UUID id,
        String name,
        String suffix,
        String tagGroup
) {
}
