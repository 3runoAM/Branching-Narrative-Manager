package com.brunoam.branching_narrative_manager.paragraph;

import com.brunoam.branching_narrative_manager.paragraph.dto.*;
import com.brunoam.branching_narrative_manager.shared.dto.PageableResultDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class ParagraphFacade {
    private final ParagraphService paragraphService;

    public void createParagraph(ParagraphDTO paragraphDTO) {
        paragraphService.createParagraph(paragraphDTO);
    }

    public ParagraphDTO getParagraphById(UUID paragraphId) {
        return paragraphService.getParagraphById(paragraphId);
    }

    public PageableResultDTO<List<MinimalParagraphDTO>> searchParagraphsByStory(ParagraphByStoryIdSearchDTO searchDTO) {
        return paragraphService.searchParagraphsByStory(searchDTO);
    }

    public PageableResultDTO<List<Integer>> orphanChoicesByStory(OrphanChoicesByStorySearchDTO searchDTO) {
        return paragraphService.orphanChoicesByStory(searchDTO);
    }

    public void updateParagraph(UUID paragraphId, ParagraphDTO paragraphDTO) {
        paragraphService.updateParagraph(paragraphId, paragraphDTO);
    }

    public void deleteParagraph(UUID paragraphId) {
        paragraphService.deleteParagraph(paragraphId);
    }

    public FullParagraphDTO getFullParagraphById(UUID paragraphId) {
        return paragraphService.getFullParagraphById(paragraphId);
    }
}
