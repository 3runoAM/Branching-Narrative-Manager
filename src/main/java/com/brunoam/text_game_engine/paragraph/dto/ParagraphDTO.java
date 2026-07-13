package com.brunoam.text_game_engine.paragraph.dto;

import com.brunoam.text_game_engine.paragraph.Type;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

import java.util.List;

@Builder(toBuilder = true)
public record ParagraphDTO(
        @NotNull String number,
        @NotNull String description,
        @NotNull List<ChoiceDTO> choices,
        @NotNull Type type
) {
}
