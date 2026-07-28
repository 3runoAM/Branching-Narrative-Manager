package com.brunoam.text_game_engine.story.dto;

import java.util.UUID;

public record MinimalStoryDTO(
        UUID id,
        String title
) {
}
