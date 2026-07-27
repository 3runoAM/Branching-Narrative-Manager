package com.brunoam.text_game_engine.Story.DTO;

import java.util.UUID;

public record MinimalStoryDTO(
        UUID id,
        String title
) {
}
