package com.brunoam.branching_narrative_manager.enemy.dto;

import java.util.UUID;

public record MinimalEnemySelectDTO(
        UUID id,
        String name
) {
}