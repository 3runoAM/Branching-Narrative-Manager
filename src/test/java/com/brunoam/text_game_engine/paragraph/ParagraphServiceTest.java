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
                .number("1")
                .description("Description test")
                .choices(List.of(ChoiceDTO.builder().description("Test CHOICE").destinationNumber("2").build()))
                .type(Type.STORY)
                .build();
    }

    private Paragraph getValidParagraph() {
        return new Paragraph(UUID.fromString("52bfe6cf-5fe9-44d9-b048-ae76f9ec4ade"),
                "1", "Description test",
                List.of(
                        new Choice(
                                UUID.fromString("074bf77e-4320-4592-9a39-db26db7127fd"),
                                "Test CHOICE",
                                "2")
                ),
                Type.STORY);
    }

    @Test
    @DisplayName("createParagraph should create a new paragraph when it doesn't already exist")
    void createParagraphShouldCreateParagraph() {
        ParagraphDTO paragraphDTO = getValidParagraphDTO();

        when(paragraphRepository.existsByNumber(paragraphDTO.number())).thenReturn(false);
        when(paragraphMapper.toEntity(paragraphDTO)).thenReturn(getValidParagraph());

        paragraphService.createParagraph(paragraphDTO);

        verify(paragraphRepository, times(1)).save(any(Paragraph.class));
    }

    @Test
    @DisplayName("createParagraph should throw an exception when the paragraph already exists")
    void shouldThrowExceptionWhenParagraphAlreadyExists() {
        ParagraphDTO paragraphDTO = getValidParagraphDTO();

        when(paragraphRepository.existsByNumber(paragraphDTO.number())).thenReturn(true);

        var exception = assertThrows(IllegalArgumentException.class, () -> paragraphService.createParagraph(paragraphDTO));

        assertEquals("Paragraph with number " + paragraphDTO.number() + " already exists", exception.getMessage());
        verify(paragraphRepository, never()).save(any(Paragraph.class));
    }

    @Test
    @DisplayName("createParagraph should throw an exception when a paragraph choice points to itself")
    void shouldThrowExceptionWhenParagraphChoicePointsToItself() {
        ParagraphDTO paragraphDTO = getValidParagraphDTO().toBuilder()
                .choices(List.of(ChoiceDTO.builder().description("Test CHOICE").destinationNumber("1").build()))
                .build();

        var exception = assertThrows(IllegalArgumentException.class, () -> paragraphService.createParagraph(paragraphDTO));

        assertEquals("Paragraph with number " + paragraphDTO.number() + " has choices that point to itself", exception.getMessage());
        verify(paragraphRepository, never()).save(any(Paragraph.class));
    }

    @Test
    @DisplayName("createParagraph should throw an exception when a NO_RETURN typed paragraph has choices")
    void shouldThrowExceptionWhenNoReturnTypeHasChoices() {
        ParagraphDTO paragraphDTO = getValidParagraphDTO().toBuilder()
                .type(Type.NO_RETURN)
                .build();

        var exception = assertThrows(IllegalArgumentException.class, () -> paragraphService.createParagraph(paragraphDTO));

        assertEquals("Paragraph of type NO_RETURN (Victory or Death) cannot have choices", exception.getMessage());
        verify(paragraphRepository, never()).save(any(Paragraph.class));
    }
}