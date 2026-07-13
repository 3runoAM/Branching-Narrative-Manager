package com.brunoam.text_game_engine.paragraph;

import com.brunoam.text_game_engine.paragraph.dto.ParagraphDTO;
import com.brunoam.text_game_engine.paragraph.ParagraphService;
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
