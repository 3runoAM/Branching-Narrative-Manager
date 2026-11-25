package com.brunoam.branching_narrative_manager.attribute;

import com.brunoam.branching_narrative_manager.attribute.dto.AttributeDTO;
import com.brunoam.branching_narrative_manager.paragraph.dto.MinimalParagraphDTO;
import com.brunoam.branching_narrative_manager.shared.dto.PageableResultDTO;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface AttributeRepositoryCustom {
    PageableResultDTO<List<AttributeDTO>> findAttributesByStoryIdAndUserId(UUID storyId, String searchTerm, Integer pageNumber, Integer limit, UUID userId);

    PageableResultDTO<List<MinimalParagraphDTO>> findParagraphsByAttributeIdAndUserId(UUID attributeId, String searchTerm, Integer pageNumber, Integer limit, UUID userId);

}
