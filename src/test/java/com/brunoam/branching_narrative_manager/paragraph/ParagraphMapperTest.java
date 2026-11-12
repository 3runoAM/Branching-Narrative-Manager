package com.brunoam.branching_narrative_manager.paragraph;

import com.brunoam.branching_narrative_manager.paragraph.dto.ChoiceDTO;
import com.brunoam.branching_narrative_manager.paragraph.dto.ParagraphDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ParagraphMapperTest {

    @Mock
    private ChoiceMapper choiceMapper;

    private ParagraphMapper paragraphMapper;

    @BeforeEach
    void setUp() {
        ParagraphMapperImpl impl = new ParagraphMapperImpl();
        ReflectionTestUtils.setField(impl, "choiceMapper", choiceMapper);

        this.paragraphMapper = impl;
    }

    private Paragraph getParagraph() {
        Paragraph paragraph = new Paragraph();
        paragraph.setParagraphNumber(1);
        paragraph.setDescription("Test paragraph");
        paragraph.setType(Type.STORY);

        Choice choice1 = new Choice();
        choice1.setDestinationNumber(1);
        choice1.setDescription("Choice 1");
        choice1.setRequirements(List.of());
        Choice choice2 = new Choice();
        choice2.setDestinationNumber(2);
        choice2.setDescription("Choice 2");
        choice2.setRequirements(List.of());
        paragraph.setChoices(List.of(choice1, choice2));

        return paragraph;
    }

    @Nested
    class ToDTO {
        @Test
        @DisplayName("Should map Paragraph to ParagraphDTO")
        void shouldMapParagraphToParagraphDTO() {
            Paragraph paragraph = getParagraph();

            when(choiceMapper.toDTO(paragraph.getChoices().get(0))).thenReturn(new ChoiceDTO(1, "Choice 1", List.of(), List.of()));
            when(choiceMapper.toDTO(paragraph.getChoices().get(1))).thenReturn(new ChoiceDTO(2, "Choice 2", List.of(), List.of()));

            ParagraphDTO paragraphDTO = paragraphMapper.toDTO(paragraph);

            assertEquals(paragraphDTO.paragraphNumber(), paragraph.getParagraphNumber());
            assertEquals(paragraphDTO.description(), paragraph.getDescription());
            assertEquals(paragraphDTO.type(), paragraph.getType());
            assertEquals(paragraphDTO.choices().size(), paragraph.getChoices().size());
        }

        @Test
        @DisplayName("Should map Paragraph with null choices to ParagraphDTO with null choices")
        void shouldMapParagraphWithNullChoicesToParagraphDTOWithNullChoices() {
            Paragraph paragraph = getParagraph();
            paragraph.setChoices(null);

            ParagraphDTO paragraphDTO = paragraphMapper.toDTO(paragraph);

            assertEquals(paragraphDTO.paragraphNumber(), paragraph.getParagraphNumber());
            assertEquals(paragraphDTO.description(), paragraph.getDescription());
            assertEquals(paragraphDTO.type(), paragraph.getType());
            assertNull(paragraphDTO.choices());
        }

        @Test
        @DisplayName("Should return null when mapping null Paragraph to ParagraphDTO")
        void shouldReturnNullWhenMappingNullParagraphToParagraphDTO() {
            ParagraphDTO paragraphDTO = paragraphMapper.toDTO(null);

            assertNull(paragraphDTO);
        }
    }

    @Nested
    class ToEntity {
        @Test
        @DisplayName("Should map ParagraphDTO to Paragraph")
        void shouldMapParagraphDTOToParagraph() {
            UUID storyId = UUID.randomUUID();
            ChoiceDTO choiceDTO1 = new ChoiceDTO(1, "Choice 1", List.of(), List.of());
            ChoiceDTO choiceDTO2 = new ChoiceDTO(2, "Choice 2", List.of(), List.of());
            ParagraphDTO paragraphDTO = new ParagraphDTO(storyId, 1, "Test paragraph", Type.STORY, List.of(choiceDTO1, choiceDTO2), List.of());

            when(choiceMapper.toEntity(choiceDTO1)).thenReturn(new Choice(UUID.randomUUID(), 1, "Choice 1", List.of(), List.of(), null));
            when(choiceMapper.toEntity(choiceDTO2)).thenReturn(new Choice(UUID.randomUUID(), 2, "Choice 2", List.of(), List.of(), null));

            Paragraph paragraph = paragraphMapper.toEntity(paragraphDTO);

            assertEquals(paragraph.getParagraphNumber(), paragraphDTO.paragraphNumber());
            assertEquals(paragraph.getStory().getId(), paragraphDTO.storyId());
            assertEquals(paragraph.getDescription(), paragraphDTO.description());
            assertEquals(paragraph.getType(), paragraphDTO.type());
            assertEquals(paragraph.getChoices().size(), paragraphDTO.choices().size());
        }

        @Test
        @DisplayName("Should map ParagraphDTO with null choices to Paragraph with null choices")
        void shouldMapParagraphDTOWithNullChoicesToParagraphWithEmptyChoices() {
            UUID storyId = UUID.randomUUID();
            ParagraphDTO paragraphDTO = new ParagraphDTO(storyId, 1, "Test paragraph", Type.STORY, null, List.of());

            Paragraph paragraph = paragraphMapper.toEntity(paragraphDTO);

            assertEquals(paragraph.getParagraphNumber(), paragraphDTO.paragraphNumber());
            assertEquals(paragraph.getDescription(), paragraphDTO.description());
            assertEquals(paragraph.getType(), paragraphDTO.type());
            assertNull(paragraph.getChoices());
        }

        @Test
        @DisplayName("Should return null when mapping null ParagraphDTO to Paragraph")
        void shouldReturnNullWhenMappingNullParagraphDTOToParagraph() {
            Paragraph paragraph = paragraphMapper.toEntity(null);

            assertNull(paragraph);
        }
    }
}
