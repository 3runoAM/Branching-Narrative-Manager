package com.brunoam.branching_narrative_manager.story.dto;

import java.util.UUID;

public record StoryDashboardDTO(
        UUID id,
        String title,
        String plot,
        Integer paragraphCount,
        Integer orphanChoicesCount,
        Integer itemCount,
        Integer attributeCount,
        Integer enemyCount
) {
}