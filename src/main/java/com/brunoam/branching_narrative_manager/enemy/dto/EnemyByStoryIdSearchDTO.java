package com.brunoam.branching_narrative_manager.enemy.dto;

import lombok.Builder;

import java.util.UUID;

@Builder(toBuilder = true)
public record EnemyByStoryIdSearchDTO(
        UUID storyId,
        String searchTerm,
        Integer pageNumber,
        Integer limit
) {
}
