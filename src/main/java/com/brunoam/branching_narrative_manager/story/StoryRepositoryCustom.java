package com.brunoam.branching_narrative_manager.story;

import com.brunoam.branching_narrative_manager.compartilhado.dto.PageableResultDTO;
import com.brunoam.branching_narrative_manager.story.dto.MinimalStoryDTO;

import java.util.List;

interface StoryRepositoryCustom {
    PageableResultDTO<List<MinimalStoryDTO>> searchStories(String busca, Integer pagina, Integer limite);
}
