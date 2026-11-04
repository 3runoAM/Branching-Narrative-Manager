package com.brunoam.branching_narrative_manager.enemy.dto;


import com.brunoam.branching_narrative_manager.attribute.dto.AttributeDTO;
import lombok.Builder;

import java.util.List;
import java.util.UUID;

@Builder(toBuilder = true)
public record EnemyDTO(
        UUID id,
        String name,
        String description,
        String tagGroup,
        UUID storyId,
        List<AttributeDTO> attributes
) {
}
