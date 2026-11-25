package com.brunoam.branching_narrative_manager.attribute.dto;

import lombok.Builder;

import java.util.UUID;

@Builder(toBuilder = true)
public record ParagraphsByAttributeIdSearchDTO(
        UUID attributeId,
        String searchTerm,
        Integer pageNumber,
        Integer limit
) {
}