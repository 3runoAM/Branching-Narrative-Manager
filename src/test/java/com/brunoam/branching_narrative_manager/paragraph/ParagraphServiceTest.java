package com.brunoam.branching_narrative_manager.paragraph;

import com.brunoam.branching_narrative_manager.item.dto.ItemDTO;
import com.brunoam.branching_narrative_manager.paragraph.dto.*;
import com.brunoam.branching_narrative_manager.shared.dto.PageableResultDTO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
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
                .storyId(UUID.fromString("52bfe6cf-5fe9-44d9-b048-ae76f9ec4ade"))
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
        choice.setRequirements(List.of());
        choice.setParagraph(paragraph);
        paragraph.setChoices(List.of(choice));
        return paragraph;
    }

    private FullParagraphDTO getValidFullParagraphDTO() {
        UUID storyId = UUID.fromString("52bfe6cf-5fe9-44d9-b048-ae76f9ec4ade");
        ItemDTO itemDTO = ItemDTO.builder()
                .storyId(storyId)
                .itemId(UUID.fromString("074bf77e-4320-4592-9a39-db26db7127fd"))
                .name("Test Item")
                .decimalPlaces(0)
                .description("Test Item Description")
                .build();

        FullRequirementDTO requirementDTO = FullRequirementDTO.builder()
                .item(itemDTO)
                .quantityNeeded(1L)
                .operationChoiceRequirement(OperationChoiceRequirement.EQUAL)
                .build();

        FullChoiceDTO choiceDTO = FullChoiceDTO.builder()
                .description("Test CHOICE")
                .destinationNumber(2)
                .requirements(List.of(requirementDTO))
                .build();

        FullParagraphDTO fullParagraphDTO = FullParagraphDTO.builder()
                .storyId(storyId)
                .paragraphNumber(1)
                .description("Description test")
                .choices(List.of(choiceDTO))
                .type(Type.STORY)
                .build();

        return fullParagraphDTO;
    }

    @Nested
    class createParagraph {
        @Test
        @DisplayName("createParagraph should create a new paragraph when it doesn't already exist")
        void createParagraphShouldCreateParagraph() {
            ParagraphDTO paragraphDTO = getValidParagraphDTO();
            Paragraph paragraph = getValidParagraph();

            when(paragraphRepository.findByParagraphNumberAndStoryId(paragraphDTO.paragraphNumber(), paragraphDTO.storyId())).thenReturn(Optional.empty());
            when(paragraphMapper.toEntity(paragraphDTO)).thenReturn(paragraph);
            when(paragraphRepository.save(paragraph)).thenReturn(paragraph);

            paragraphService.createParagraph(paragraphDTO);

            verify(paragraphRepository, times(1)).save(any(Paragraph.class));
        }

        @Test
        @DisplayName("createParagraph should throw an exception when the paragraph already exists")
        void shouldThrowExceptionWhenParagraphAlreadyExists() {
            ParagraphDTO paragraphDTO = getValidParagraphDTO();

            when(paragraphRepository.findByParagraphNumberAndStoryId(paragraphDTO.paragraphNumber(), paragraphDTO.storyId())).thenReturn(Optional.of(getValidParagraph()));

            var exception = assertThrows(IllegalArgumentException.class, () -> paragraphService.createParagraph(paragraphDTO));

            assertEquals("Paragraph with number " + paragraphDTO.paragraphNumber() + " already exists in the story with ID " + paragraphDTO.storyId(), exception.getMessage());
            verify(paragraphRepository, never()).save(any(Paragraph.class));
        }
    }

    @Nested
    class updateParagraph {
        @Test
        @DisplayName("updateParagraph should update an existing paragraph")
        void updateParagraphShouldUpdateParagraph() {
            UUID paragraphId = UUID.randomUUID();
            ParagraphDTO paragraphDTO = getValidParagraphDTO();
            Paragraph paragraph = getValidParagraph();

            when(paragraphRepository.findByParagraphNumberAndStoryId(paragraphDTO.paragraphNumber(), paragraphDTO.storyId())).thenReturn(Optional.empty());
            when(paragraphMapper.toEntity(paragraphId, paragraphDTO)).thenReturn(paragraph);
            when(paragraphRepository.save(paragraph)).thenReturn(paragraph);

            paragraphService.updateParagraph(paragraphId, paragraphDTO);

            verify(paragraphRepository, times(1)).save(any(Paragraph.class));
        }

        @Test
        @DisplayName("updateParagraph should throw an exception when the paragraph already exists with a different ID")
        void shouldThrowExceptionWhenUpdatingToExistingParagraph() {
            UUID paragraphId = UUID.randomUUID();
            ParagraphDTO paragraphDTO = getValidParagraphDTO();
            Paragraph existingParagraph = getValidParagraph();

            when(paragraphRepository.findByParagraphNumberAndStoryId(paragraphDTO.paragraphNumber(), paragraphDTO.storyId())).thenReturn(Optional.of(existingParagraph));

            var exception = assertThrows(IllegalArgumentException.class, () -> paragraphService.updateParagraph(paragraphId, paragraphDTO));

            assertEquals("Paragraph with number " + paragraphDTO.paragraphNumber() + " already exists in the story with ID " + paragraphDTO.storyId(), exception.getMessage());
            verify(paragraphRepository, never()).save(any(Paragraph.class));
        }
    }

    @Nested
    class getParagraphById {
        @Test
        @DisplayName("getParagraphById should return the paragraph when it exists")
        void getParagraphByIdShouldReturnParagraph() {
            UUID paragraphId = UUID.randomUUID();
            Paragraph paragraph = getValidParagraph();
            ParagraphDTO paragraphDTO = getValidParagraphDTO();

            when(paragraphRepository.findById(paragraphId)).thenReturn(Optional.of(paragraph));
            when(paragraphMapper.toDTO(paragraph)).thenReturn(paragraphDTO);

            var result = paragraphService.getParagraphById(paragraphId);

            assertEquals(paragraphDTO, result);
        }

        @Test
        @DisplayName("getParagraphById should throw an exception when the paragraph does not exist")
        void getParagraphByIdShouldThrowExceptionWhenNotFound() {
            UUID paragraphId = UUID.randomUUID();

            when(paragraphRepository.findById(paragraphId)).thenReturn(Optional.empty());

            var exception = assertThrows(IllegalArgumentException.class, () -> paragraphService.getParagraphById(paragraphId));

            assertEquals("Paragraph with ID " + paragraphId + " does not exist", exception.getMessage());
        }
    }

    @Nested
    class searchParagraphsByStory {
        @Test
        @DisplayName("searchParagraphsByStory should call the repository method with the correct parameters")
        void searchParagraphsByStoryShouldCallRepository() {
            var searchDTO = new ParagraphByStoryIdSearchDTO(UUID.randomUUID(), "test", 1, 10);
            PageableResultDTO<List<MinimalParagraphDTO>> expectedResult = new PageableResultDTO<>(List.of(), 0L, 1, 10);

            when(paragraphRepository.searchParagraphsByStory(searchDTO.storyId(), searchDTO.searchTerm(), searchDTO.pageNumber(), searchDTO.limit()))
                    .thenReturn(expectedResult);

            var result = paragraphService.searchParagraphsByStory(searchDTO);

            assertEquals(expectedResult, result);
            verify(paragraphRepository, times(1)).searchParagraphsByStory(searchDTO.storyId(), searchDTO.searchTerm(), searchDTO.pageNumber(), searchDTO.limit());
        }
    }

    @Nested
    class orphanChoicesByStory {
        @Test
        @DisplayName("searchOrphanChoicesByStory should call the repository method with the correct parameters")
        void orphanChoicesByStoryShouldCallRepository() {
            var searchDTO = new OrphanChoicesByStorySearchDTO(UUID.randomUUID(), 0,1, 10);
            PageableResultDTO<List<Integer>> expectedResult = new PageableResultDTO<>(List.of(), 0L, 1, 10);

            when(paragraphRepository.searchOrphanChoicesByStory(searchDTO.storyId(), searchDTO.searchNumber(), searchDTO.pageNumber(), searchDTO.limit()))
                    .thenReturn(expectedResult);

            var result = paragraphService.orphanChoicesByStory(searchDTO);

            assertEquals(expectedResult, result);
            verify(paragraphRepository, times(1)).searchOrphanChoicesByStory(searchDTO.storyId(), searchDTO.searchNumber(), searchDTO.pageNumber(), searchDTO.limit());
        }
    }

    @Nested
    class deleteParagraph {
        @Test
        @DisplayName("deleteParagraph should call the repository method with the correct parameters")
        void deleteParagraphShouldCallRepository() {
            UUID paragraphId = UUID.randomUUID();

            paragraphService.deleteParagraph(paragraphId);

            verify(paragraphRepository, times(1)).deleteById(paragraphId);
        }

        @Test
        @DisplayName("deleteParagraph should throw an exception when the paragraph is not found")
        void deleteParagraphShouldThrowExceptionWhenNotFound() {
            UUID paragraphId = null;

            var exception = assertThrows(IllegalArgumentException.class, () -> paragraphService.deleteParagraph(paragraphId));

            assertEquals("Paragraph ID cannot be null", exception.getMessage());
        }
    }

    @Nested
    class getFullParagraphById {
        @Test
        @DisplayName("Should return the full paragraph when it exists")
        void getFullParagraphByIdShouldReturnFullParagraph() {
            UUID paragraphId = UUID.randomUUID();
            Paragraph paragraph = getValidParagraph();
            FullParagraphDTO fullParagraphDTO = getValidFullParagraphDTO();

            when(paragraphRepository.findById(paragraphId)).thenReturn(Optional.of(paragraph));
            when(paragraphMapper.toFullParagraphDTO(paragraph)).thenReturn(fullParagraphDTO);

            var result = paragraphService.getFullParagraphById(paragraphId);

            assertEquals(fullParagraphDTO, result);
        }

        @Test
        @DisplayName("Should throw an exception when the paragraph does not exist")
        void getFullParagraphByIdShouldThrowExceptionWhenNotFound() {
            UUID paragraphId = UUID.randomUUID();

            when(paragraphRepository.findById(paragraphId)).thenReturn(Optional.empty());

            var exception = assertThrows(IllegalArgumentException.class, () -> paragraphService.getFullParagraphById(paragraphId));

            assertEquals("Paragraph with ID " + paragraphId + " does not exist", exception.getMessage());
        }
    }
}
