package com.brunoam.branching_narrative_manager.enemy.dto;

import lombok.Builder;

import java.util.UUID;

@Builder(toBuilder = true)
public record ParagraphsByEnemyIdSearchDTO(
        UUID enemyId,
        String searchTerm,
        Integer pageNumber,
        Integer limit
) {
}