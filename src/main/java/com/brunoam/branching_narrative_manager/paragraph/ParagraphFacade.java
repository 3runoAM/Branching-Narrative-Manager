package com.brunoam.branching_narrative_manager.paragraph;

import com.brunoam.branching_narrative_manager.paragraph.dto.ParagraphDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ParagraphFacade {
    private final ParagraphService paragraphService;

    public void createParagraph(ParagraphDTO paragraphDTO) {
        paragraphService.createParagraph(paragraphDTO);
    }
}
