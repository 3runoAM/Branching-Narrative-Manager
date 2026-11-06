package com.brunoam.branching_narrative_manager.enemy.dto;

import lombok.Builder;

import java.util.List;
import java.util.UUID;

@Builder(toBuilder = true)
public record CreateEnemyDTO(
        UUID id,
        String name,
        String description,
        String tagGroup,
        UUID storyId,
        List<UUID> attributes
) {
}
