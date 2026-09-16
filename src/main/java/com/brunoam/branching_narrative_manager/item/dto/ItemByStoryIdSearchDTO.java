package com.brunoam.branching_narrative_manager.item.dto;

import java.util.UUID;

public record ItemByStoryIdSearchDTO(
        UUID storyId,
        String searchTerm,
        Integer pageNumber,
        Integer limit
) {
}
