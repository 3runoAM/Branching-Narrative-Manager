package com.brunoam.text_game_engine.dtos;

import lombok.Builder;

@Builder(toBuilder = true)
public record Choice(
        String node,
        String description
) {
}
