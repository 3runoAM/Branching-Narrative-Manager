package com.brunoam.branching_narrative_manager.item.dto;

import lombok.Builder;

import java.util.UUID;

@Builder(toBuilder = true)
public record ParagraphsByItemIdSearchDTO(
        UUID itemId,
        String searchTerm,
        Integer pageNumber,
        Integer limit
) {
}