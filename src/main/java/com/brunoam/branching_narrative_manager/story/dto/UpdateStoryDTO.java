package com.brunoam.branching_narrative_manager.story.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Builder;

import java.util.UUID;

@Builder(toBuilder = true)
public record UpdateStoryDTO(
        @JsonIgnore UUID id,
        String title,
        String plot
) {
}
