package com.brunoam.branching_narrative_manager.paragraph.dto;

import com.brunoam.branching_narrative_manager.enemy.dto.EnemyDTO;
import com.brunoam.branching_narrative_manager.paragraph.Type;
import com.brunoam.branching_narrative_manager.validation.annotations.ValidChoices;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;

import java.util.List;
import java.util.UUID;

@Builder(toBuilder = true)
@ValidChoices
public record FullParagraphDTO(
        UUID storyId,
        Integer paragraphNumber,
        String description,
        Type type,
        List<FullChoiceDTO> choices,
        List<EnemyDTO> enemiesIds
) {
}
