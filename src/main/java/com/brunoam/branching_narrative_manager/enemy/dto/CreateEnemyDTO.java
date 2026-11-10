package com.brunoam.branching_narrative_manager.enemy.dto;

import jakarta.validation.constraints.Size;
import lombok.Builder;

import java.util.List;
import java.util.UUID;

@Builder(toBuilder = true)
public record CreateEnemyDTO(
        UUID id,
        String name,
        String description,
        @Size(max = 10) String tagGroup,
        UUID storyId,
        List<UUID> attributes
) {
}
