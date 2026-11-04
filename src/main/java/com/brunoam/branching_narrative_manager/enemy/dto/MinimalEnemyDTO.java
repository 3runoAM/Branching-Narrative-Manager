package com.brunoam.branching_narrative_manager.enemy.dto;

import java.util.UUID;

public record MinimalEnemyDTO(
        UUID id,
        String name,
        String description,
        String tagGroup
) {
}
