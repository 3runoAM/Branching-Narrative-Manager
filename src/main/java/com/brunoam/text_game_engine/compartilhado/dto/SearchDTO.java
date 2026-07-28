package com.brunoam.text_game_engine.compartilhado.dto;

public record SearchDTO(
        String searchTerm,
        Integer pageNumber,
        Integer limite
) {
}
