package com.brunoam.branching_narrative_manager.story.dto;

import java.util.UUID;

public record MinimalStoryDTO(
        UUID id,
        String title
) {
}
