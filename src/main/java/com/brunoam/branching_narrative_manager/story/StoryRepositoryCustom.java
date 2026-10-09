package com.brunoam.branching_narrative_manager.story;

import com.brunoam.branching_narrative_manager.shared.dto.PageableResultDTO;
import com.brunoam.branching_narrative_manager.story.dto.MinimalStoryDTO;

import java.util.List;
import java.util.UUID;

interface StoryRepositoryCustom {
    PageableResultDTO<List<MinimalStoryDTO>> searchStories(String searchTerm, Integer pageNumber, Integer limit, UUID userId);
}
