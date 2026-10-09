package com.brunoam.branching_narrative_manager.paragraph;

import com.brunoam.branching_narrative_manager.paragraph.dto.MinimalParagraphDTO;
import com.brunoam.branching_narrative_manager.shared.dto.PageableResultDTO;

import java.util.List;
import java.util.UUID;

public interface ParagraphRepositoryCustom {
    PageableResultDTO<List<MinimalParagraphDTO>> searchParagraphsByStory(UUID storyId, String searchTerm, Integer pageNumber, Integer limit, UUID userId);

    PageableResultDTO<List<Integer>> searchOrphanChoicesByStory(UUID storyId, Integer searchNumber, Integer pageNumber, Integer limit, UUID userId);
}
