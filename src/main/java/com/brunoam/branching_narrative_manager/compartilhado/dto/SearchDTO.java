package com.brunoam.branching_narrative_manager.compartilhado.dto;

public record SearchDTO(
        String searchTerm,
        Integer pageNumber,
        Integer limite
) {
}
