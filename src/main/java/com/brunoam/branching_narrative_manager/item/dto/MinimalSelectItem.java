package com.brunoam.branching_narrative_manager.item.dto;

import lombok.Builder;

@Builder(toBuilder = true)
public record MinimalSelectItem(
        String id,
        String name
) {
}