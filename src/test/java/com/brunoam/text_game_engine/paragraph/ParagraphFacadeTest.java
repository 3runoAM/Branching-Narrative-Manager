package com.brunoam.text_game_engine.paragraph;

import com.brunoam.text_game_engine.paragraph.dto.ChoiceDTO;
import com.brunoam.text_game_engine.paragraph.dto.ParagraphDTO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class ParagraphFacadeTest {

    @Mock
    private ParagraphService paragraphService;

    @InjectMocks
    private ParagraphFacade paragraphFacade;

    private ParagraphDTO getValidParagraphDTO() {
        return ParagraphDTO.builder()
                .paragraphNumber(1)
                .description("Description test")
                .choices(List.of(ChoiceDTO.builder().description("Test CHOICE").destinationNumber(2).build()))
                .type(Type.STORY)
                .build();
    }

    @Test
    @DisplayName("Should call ParagraphService service when creating a paragraph")
    void createParagraphCallsServiceMethodWhenCreatingAParagraph() {
        ParagraphDTO paragraphDTO = getValidParagraphDTO();

        paragraphFacade.createParagraph(paragraphDTO);

        verify(paragraphService, times(1)).createParagraph(any(ParagraphDTO.class));
    }
}