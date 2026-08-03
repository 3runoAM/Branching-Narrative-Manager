package com.brunoam.branching_narrative_manager.shared.dto;

public record SearchDTO(
        String searchTerm,
        Integer pageNumber,
        Integer limit
) {
}
