package com.brunoam.branching_narrative_manager.paragraph;

import com.brunoam.branching_narrative_manager.paragraph.dto.MinimalParagraphDTO;
import com.brunoam.branching_narrative_manager.paragraph.dto.ParagraphByStoryIdSearchDTO;
import com.brunoam.branching_narrative_manager.paragraph.dto.ParagraphDTO;
import com.brunoam.branching_narrative_manager.paragraph.dto.ToWriteParagraphsDTOSSearch;
import com.brunoam.branching_narrative_manager.shared.dto.PageableResultDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class ParagraphFacade {
    private final ParagraphService paragraphService;

    public void createParagraph(ParagraphDTO paragraphDTO) {
        paragraphService.createParagraph(paragraphDTO);
    }

    public PageableResultDTO<List<MinimalParagraphDTO>> searchParagraphsByStory(ParagraphByStoryIdSearchDTO searchDTO) {
        return paragraphService.searchParagraphsByStory(searchDTO);
    }

    public PageableResultDTO<List<Integer>> toWriteParagraphsByStory(ToWriteParagraphsDTOSSearch searchDTO) {
        return paragraphService.toWriteParagraphsByStory(searchDTO);
    }
}
