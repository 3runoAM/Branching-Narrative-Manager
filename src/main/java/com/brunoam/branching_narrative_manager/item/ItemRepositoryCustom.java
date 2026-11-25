package com.brunoam.branching_narrative_manager.item;


import com.brunoam.branching_narrative_manager.item.dto.MinimalItemDTO;
import com.brunoam.branching_narrative_manager.paragraph.dto.MinimalParagraphDTO;
import com.brunoam.branching_narrative_manager.shared.dto.PageableResultDTO;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ItemRepositoryCustom {
    PageableResultDTO<List<MinimalItemDTO>> searchItemsByStoryId(UUID storyId, String searchTerm, Integer pageNumber, Integer limit, UUID userId);

    PageableResultDTO<List<MinimalParagraphDTO>> findParagraphsByItemIdAndUserId(UUID itemId, String searchTerm, Integer pageNumber, Integer limit, UUID userId);
}
