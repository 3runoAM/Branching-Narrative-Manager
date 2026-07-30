package com.brunoam.branching_narrative_manager.paragraph.dto;

import com.brunoam.branching_narrative_manager.paragraph.Type;
import com.brunoam.branching_narrative_manager.validation.annotations.ValidChoices;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

import java.util.List;

@Builder(toBuilder = true)
@ValidChoices
public record ParagraphDTO(
        @NotNull Integer paragraphNumber,
        @NotNull String description,
        @NotNull Type type,
        @NotNull List<@Valid ChoiceDTO> choices
) {
}
