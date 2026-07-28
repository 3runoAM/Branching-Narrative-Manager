package com.brunoam.text_game_engine.paragraph;

import com.brunoam.text_game_engine.paragraph.dto.ChoiceDTO;
import com.brunoam.text_game_engine.paragraph.dto.ParagraphDTO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ParagraphServiceTest {
    @Mock
    private ParagraphRepository paragraphRepository;

    @Mock
    private ParagraphMapper paragraphMapper;

    @InjectMocks
    private ParagraphService paragraphService;

    private ParagraphDTO getValidParagraphDTO() {
        return ParagraphDTO.builder()
                .paragraphNumber(1)
                .description("Description test")
                .choices(List.of(ChoiceDTO.builder().description("Test CHOICE").destinationNumber(2).build()))
                .type(Type.STORY)
                .build();
    }

    private Paragraph getValidParagraph() {
         var paragraph = new Paragraph();
         paragraph.setId(UUID.fromString("52bfe6cf-5fe9-44d9-b048-ae76f9ec4ade"));
         paragraph.setParagraphNumber(1);
         paragraph.setDescription("Description test");
         paragraph.setType(Type.STORY);
         var choice = new Choice();
         choice.setId(UUID.fromString("074bf77e-4320-4592-9a39-db26db7127fd"));
         choice.setDestinationNumber(2);
         choice.setDescription("Test CHOICE");
         choice.setOrphan(false);
         choice.setRequirements(List.of());
         choice.setParagraph(paragraph);
         paragraph.setChoices(List.of(choice));
         return paragraph;
    }

    @Test
    @DisplayName("createParagraph should create a new paragraph when it doesn't already exist")
    void createParagraphShouldCreateParagraph() {
        ParagraphDTO paragraphDTO = getValidParagraphDTO();

        when(paragraphRepository.existsByParagraphNumber(paragraphDTO.paragraphNumber())).thenReturn(false);
        when(paragraphMapper.toEntity(paragraphDTO)).thenReturn(getValidParagraph());

        paragraphService.createParagraph(paragraphDTO);

        verify(paragraphRepository, times(1)).save(any(Paragraph.class));
    }

    @Test
    @DisplayName("createParagraph should throw an exception when the paragraph already exists")
    void shouldThrowExceptionWhenParagraphAlreadyExists() {
        ParagraphDTO paragraphDTO = getValidParagraphDTO();

        when(paragraphRepository.existsByParagraphNumber(paragraphDTO.paragraphNumber())).thenReturn(true);

        var exception = assertThrows(IllegalArgumentException.class, () -> paragraphService.createParagraph(paragraphDTO));

        assertEquals("Paragraph with number " + paragraphDTO.paragraphNumber() + " already exists", exception.getMessage());
        verify(paragraphRepository, never()).save(any(Paragraph.class));
    }
}