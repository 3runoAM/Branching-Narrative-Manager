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
public record ParagraphDTO(
        @NotNull UUID storyId,
        @NotNull Integer paragraphNumber,
        @NotNull @Size(max = 2000) String description,
        @NotNull Type type,
        @NotNull @Size(max = 4) List<@Valid ChoiceDTO> choices,
        @Size(max = 2) List<UUID> enemiesIds
) {
}