package com.brunoam.branching_narrative_manager.story;

import com.brunoam.branching_narrative_manager.shared.dto.PageableResultDTO;
import com.brunoam.branching_narrative_manager.story.dto.MinimalStoryDTO;

import java.util.List;

interface StoryRepositoryCustom {
    PageableResultDTO<List<MinimalStoryDTO>> searchStories(String searchTerm, Integer pageNumber, Integer limit);
}
