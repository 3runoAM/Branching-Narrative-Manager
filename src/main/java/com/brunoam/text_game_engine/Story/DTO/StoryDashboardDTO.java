package com.brunoam.text_game_engine.story.dto;

import java.util.UUID;

public record StoryDashboardDTO(
        UUID id,
        String title,
        String plot,
        Integer paragraphCount,
        Integer orphanChoicesCount
) {
}