package com.brunoam.branching_narrative_manager.paragraph.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;

import java.util.UUID;

@Builder(toBuilder = true)
public record ToWriteParagraphsDTOSSearch (
    @NotNull
    UUID storyId,
    Integer pageNumber,
    Integer limit
){
}