package com.brunoam.branching_narrative_manager.paragraph.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;

import java.util.UUID;

@Builder(toBuilder = true)
public record OrphanChoicesByStorySearchDTO (
    @NotNull
    UUID storyId,
    Integer searchNumber,
    Integer pageNumber,
    Integer limit
){
}