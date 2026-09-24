package com.brunoam.branching_narrative_manager.item.dto;

import lombok.Builder;

@Builder(toBuilder = true)
public record MinimalSelectItemDTO(
        String id,
        String name
) {
}