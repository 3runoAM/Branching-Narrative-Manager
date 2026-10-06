package com.brunoam.branching_narrative_manager.paragraph;

import com.brunoam.branching_narrative_manager.paragraph.dto.ChoiceDTO;
import com.brunoam.branching_narrative_manager.paragraph.dto.ParagraphDTO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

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

    @Test
    @DisplayName("Should call ParagraphService service when getting a paragraph by id")
    void getParagraphByIdCallsServiceMethodWhenGettingAParagraphById() {
        paragraphFacade.getParagraphById(any());

        verify(paragraphService, times(1)).getParagraphById(any());
    }

    @Test
    @DisplayName("Should call ParagraphService service when updating a paragraph")
    void updateParagraphCallsServiceMethodWhenUpdatingAParagraph() {
        ParagraphDTO paragraphDTO = getValidParagraphDTO();

        paragraphFacade.updateParagraph(UUID.randomUUID(), paragraphDTO);

        verify(paragraphService, times(1)).updateParagraph(any(), any(ParagraphDTO.class));
    }

    @Test
    @DisplayName("Should call ParagraphService service when searching paragraphs by story")
    void searchParagraphsByStoryCallsServiceMethodWhenSearchingParagraphsByStory() {
        paragraphFacade.searchParagraphsByStory(any());

        verify(paragraphService, times(1)).searchParagraphsByStory(any());
    }

    @Test
    @DisplayName("Should call ParagraphService service when searching orphan choices by story")
    void orphanChoicesByStoryCallsServiceMethodWhenSearchingOrphanChoicesByStory() {
        paragraphFacade.orphanChoicesByStory(any());

        verify(paragraphService, times(1)).orphanChoicesByStory(any());
    }

    @Test
    @DisplayName("Should call ParagraphService service when deleting a paragraph")
    void deleteParagraphCallsServiceMethodWhenDeletingAParagraph() {
        paragraphFacade.deleteParagraph(any());

        verify(paragraphService, times(1)).deleteParagraph(any());
    }

    @Test
    @DisplayName("Should call ParagraphService service when getting a full paragraph by id")
    void getFullParagraphByIdCallsServiceMethodWhenGettingAFullParagraphById() {
        paragraphFacade.getFullParagraphById(any());

        verify(paragraphService, times(1)).getFullParagraphById(any());
    }
}