package com.brunoam.branching_narrative_manager.paragraph.dto;

import com.brunoam.branching_narrative_manager.paragraph.Type;

import java.util.UUID;

public record MinimalParagraphDTO(
        UUID id,
        Integer paragraphNumber,
        Type type
) {
}
