package com.brunoam.text_game_engine.dtos;

import lombok.Builder;

import java.util.List;

@Builder(toBuilder = true)
public record Paragraph(
        String node,
        String text,
        List<Choice> choices
) {
}
