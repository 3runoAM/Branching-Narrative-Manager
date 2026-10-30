package com.brunoam.branching_narrative_manager.paragraph;

import com.brunoam.branching_narrative_manager.item.dto.ItemDTO;
import com.brunoam.branching_narrative_manager.paragraph.dto.*;
import com.brunoam.branching_narrative_manager.security.SecurityUtils;
import com.brunoam.branching_narrative_manager.shared.dto.PageableResultDTO;
import com.brunoam.branching_narrative_manager.user.Users;
import com.brunoam.branching_narrative_manager.user.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.MockedStatic;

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

    @Mock
    private UserRepository userRepository;

    private static final UUID USER_ID = UUID.fromString("6120665c-9aee-431a-9818-d9c361633747");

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
        Users user = new Users();
        user.setId(USER_ID);
        user.setEmail("user@email.com");
        user.setPassword("password123456");

        var paragraph = new Paragraph();
        paragraph.setId(UUID.fromString("52bfe6cf-5fe9-44d9-b048-ae76f9ec4ade"));
        paragraph.setParagraphNumber(1);
        paragraph.setDescription("Description test");
        paragraph.setType(Type.STORY);
        paragraph.setUsers(user);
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

        return FullParagraphDTO.builder()
                .storyId(storyId)
                .paragraphNumber(1)
                .description("Description test")
                .choices(List.of(choiceDTO))
                .type(Type.STORY)
                .build();
    }

    @Nested
    class createParagraph {
        @Test
        @DisplayName("createParagraph should create a new paragraph when it doesn't already exist")
        void createParagraphShouldCreateParagraph() {
            try (MockedStatic<SecurityUtils> securityUtilsMock = mockStatic(SecurityUtils.class)) {
                securityUtilsMock.when(SecurityUtils::getCurrentUserId).thenReturn(USER_ID);

                ParagraphDTO paragraphDTO = getValidParagraphDTO();
                Paragraph paragraph = getValidParagraph();

                when(paragraphRepository.findByParagraphNumberAndStoryIdAndUsersId(
                        paragraphDTO.paragraphNumber(),
                        paragraphDTO.storyId(),
                        USER_ID
                )).thenReturn(Optional.empty());
                when(paragraphRepository.existsStoryByIdAndUserId(paragraphDTO.storyId(), USER_ID)).thenReturn(true);
                when(paragraphMapper.toEntity(paragraphDTO)).thenReturn(paragraph);
                when(userRepository.getReferenceById(USER_ID)).thenReturn(paragraph.getUsers());
                when(paragraphRepository.save(any(Paragraph.class))).thenReturn(paragraph);

                paragraphService.createParagraph(paragraphDTO);

                verify(paragraphRepository, times(1)).save(any(Paragraph.class));
            }
        }

        @Test
        @DisplayName("createParagraph should throw an exception when the paragraph already exists")
        void shouldThrowExceptionWhenParagraphAlreadyExists() {
            try (MockedStatic<SecurityUtils> securityUtilsMock = mockStatic(SecurityUtils.class)) {
                securityUtilsMock.when(SecurityUtils::getCurrentUserId).thenReturn(USER_ID);

                ParagraphDTO paragraphDTO = getValidParagraphDTO();
                Paragraph paragraph = getValidParagraph();

                when(paragraphRepository.findByParagraphNumberAndStoryIdAndUsersId(
                        paragraphDTO.paragraphNumber(),
                        paragraphDTO.storyId(),
                        USER_ID
                )).thenReturn(Optional.of(paragraph));

                var exception = assertThrows(IllegalArgumentException.class, () -> paragraphService.createParagraph(paragraphDTO));

                assertEquals("Paragraph with number " + paragraphDTO.paragraphNumber() + " already exists in the story with ID " + paragraphDTO.storyId(), exception.getMessage());
                verify(paragraphRepository, never()).save(any(Paragraph.class));
            }
        }

        @Test
        @DisplayName("createParagraph should throw an exception when the story does not exist for the user")
        void shouldThrowExceptionWhenStoryDoesNotExistForUser() {
            try (MockedStatic<SecurityUtils> securityUtilsMock = mockStatic(SecurityUtils.class)) {
                securityUtilsMock.when(SecurityUtils::getCurrentUserId).thenReturn(USER_ID);

                ParagraphDTO paragraphDTO = getValidParagraphDTO();
                Paragraph paragraph = getValidParagraph();

                when(paragraphRepository.findByParagraphNumberAndStoryIdAndUsersId(
                        paragraphDTO.paragraphNumber(),
                        paragraphDTO.storyId(),
                        USER_ID
                )).thenReturn(Optional.empty());
                when(paragraphMapper.toEntity(paragraphDTO)).thenReturn(paragraph);
                when(paragraphRepository.existsStoryByIdAndUserId(paragraphDTO.storyId(), USER_ID))
                        .thenReturn(false);

                var exception = assertThrows(
                        IllegalArgumentException.class,
                        () -> paragraphService.createParagraph(paragraphDTO)
                );

                assertEquals(
                        "Story with ID " + paragraphDTO.storyId() + " does not exist",
                        exception.getMessage()
                );
                verify(paragraphRepository).existsStoryByIdAndUserId(paragraphDTO.storyId(), USER_ID);
                verify(userRepository, never()).getReferenceById(any(UUID.class));
                verify(paragraphRepository, never()).save(any(Paragraph.class));
            }
        }
    }

    @Nested
    class updateParagraph {
        @Test
        @DisplayName("updateParagraph should update an existing paragraph")
        void updateParagraphShouldUpdateParagraph() {
            try (MockedStatic<SecurityUtils> securityUtilsMock = mockStatic(SecurityUtils.class)) {
                securityUtilsMock.when(SecurityUtils::getCurrentUserId).thenReturn(USER_ID);

                UUID paragraphId = UUID.randomUUID();
                ParagraphDTO paragraphDTO = getValidParagraphDTO();
                Paragraph paragraph = getValidParagraph();

                when(paragraphRepository.findByIdAndUsersId(paragraphId, USER_ID)).thenReturn(Optional.of(paragraph));
                when(paragraphRepository.findByParagraphNumberAndStoryIdAndUsersId(paragraphDTO.paragraphNumber(), paragraphDTO.storyId(), USER_ID)).thenReturn(Optional.empty());
                when(paragraphMapper.toEntity(paragraphId, paragraphDTO)).thenReturn(paragraph);
                when(paragraphRepository.save(paragraph)).thenReturn(paragraph);

                paragraphService.updateParagraph(paragraphId, paragraphDTO);

                verify(paragraphRepository, times(1)).save(any(Paragraph.class));
            }
        }

        @Test
        @DisplayName("updateParagraph should throw an exception when the paragraph already exists with a different ID")
        void shouldThrowExceptionWhenUpdatingToExistingParagraph() {
            try (MockedStatic<SecurityUtils> securityUtilsMock = mockStatic(SecurityUtils.class)) {
                securityUtilsMock.when(SecurityUtils::getCurrentUserId).thenReturn(USER_ID);

                UUID paragraphId = UUID.randomUUID();
                ParagraphDTO paragraphDTO = getValidParagraphDTO();
                Paragraph existingParagraph = getValidParagraph();

                when(paragraphRepository.findByIdAndUsersId(paragraphId, USER_ID)).thenReturn(Optional.of(existingParagraph));
                when(paragraphRepository.findByParagraphNumberAndStoryIdAndUsersId(paragraphDTO.paragraphNumber(), paragraphDTO.storyId(), USER_ID))
                        .thenReturn(Optional.of(existingParagraph));

                var exception = assertThrows(IllegalArgumentException.class, () -> paragraphService.updateParagraph(paragraphId, paragraphDTO));

                assertEquals("Paragraph with number " + paragraphDTO.paragraphNumber() + " already exists in the story with ID " + paragraphDTO.storyId(), exception.getMessage());
                verify(paragraphRepository, never()).save(any(Paragraph.class));
            }
        }
    }

    @Nested
    class getParagraphById {
        @Test
        @DisplayName("getParagraphById should return the paragraph when it exists")
        void getParagraphByIdShouldReturnParagraph() {
            try (MockedStatic<SecurityUtils> securityUtilsMock = mockStatic(SecurityUtils.class)) {
                securityUtilsMock.when(SecurityUtils::getCurrentUserId).thenReturn(USER_ID);

                UUID paragraphId = UUID.randomUUID();
                Paragraph paragraph = getValidParagraph();
                ParagraphDTO paragraphDTO = getValidParagraphDTO();

                when(paragraphRepository.findByIdAndUsersId(paragraphId, USER_ID)).thenReturn(Optional.of(paragraph));
                when(paragraphMapper.toDTO(paragraph)).thenReturn(paragraphDTO);

                var result = paragraphService.getParagraphById(paragraphId);

                assertEquals(paragraphDTO, result);
            }
        }

        @Test
        @DisplayName("getParagraphById should throw an exception when the paragraph does not exist")
        void getParagraphByIdShouldThrowExceptionWhenNotFound() {
            try (MockedStatic<SecurityUtils> securityUtilsMock = mockStatic(SecurityUtils.class)) {
                securityUtilsMock.when(SecurityUtils::getCurrentUserId).thenReturn(USER_ID);

                UUID paragraphId = UUID.randomUUID();

                when(paragraphRepository.findByIdAndUsersId(paragraphId, USER_ID)).thenReturn(Optional.empty());

                var exception = assertThrows(IllegalArgumentException.class, () -> paragraphService.getParagraphById(paragraphId));

                assertEquals("Paragraph with ID " + paragraphId + " does not exist", exception.getMessage());
            }
        }
    }

    @Nested
    class searchParagraphsByStory {
        @Test
        @DisplayName("searchParagraphsByStory should call the repository method with the correct parameters")
        void searchParagraphsByStoryShouldCallRepository() {
            try (MockedStatic<SecurityUtils> securityUtilsMock = mockStatic(SecurityUtils.class)) {
                securityUtilsMock.when(SecurityUtils::getCurrentUserId).thenReturn(USER_ID);

                var searchDTO = new ParagraphByStoryIdSearchDTO(UUID.randomUUID(), "test", 1, 10);
                PageableResultDTO<List<MinimalParagraphDTO>> expectedResult = new PageableResultDTO<>(List.of(), 0L, 1, 10);

                when(paragraphRepository.searchParagraphsByStory(searchDTO.storyId(), searchDTO.searchTerm(), searchDTO.pageNumber(), searchDTO.limit(), USER_ID))
                        .thenReturn(expectedResult);

                var result = paragraphService.searchParagraphsByStory(searchDTO);

                assertEquals(expectedResult, result);
                verify(paragraphRepository, times(1)).searchParagraphsByStory(searchDTO.storyId(), searchDTO.searchTerm(), searchDTO.pageNumber(), searchDTO.limit(), USER_ID);
            }
        }
    }

    @Nested
    class orphanChoicesByStory {
        @Test
        @DisplayName("searchOrphanChoicesByStory should call the repository method with the correct parameters")
        void orphanChoicesByStoryShouldCallRepository() {
            try (MockedStatic<SecurityUtils> securityUtilsMock = mockStatic(SecurityUtils.class)) {
                securityUtilsMock.when(SecurityUtils::getCurrentUserId).thenReturn(USER_ID);

                var searchDTO = new OrphanChoicesByStorySearchDTO(UUID.randomUUID(), 0, 1, 10);
                PageableResultDTO<List<Integer>> expectedResult = new PageableResultDTO<>(List.of(), 0L, 1, 10);

                when(paragraphRepository.searchOrphanChoicesByStory(searchDTO.storyId(), searchDTO.searchNumber(), searchDTO.pageNumber(), searchDTO.limit(), USER_ID))
                        .thenReturn(expectedResult);

                var result = paragraphService.orphanChoicesByStory(searchDTO);

                assertEquals(expectedResult, result);
                verify(paragraphRepository, times(1)).searchOrphanChoicesByStory(searchDTO.storyId(), searchDTO.searchNumber(), searchDTO.pageNumber(), searchDTO.limit(), USER_ID);
            }
        }
    }

    @Nested
    class deleteParagraph {
        @Test
        @DisplayName("deleteParagraph should call the repository method with the correct parameters")
        void deleteParagraphShouldCallRepository() {
            try (MockedStatic<SecurityUtils> securityUtilsMock = mockStatic(SecurityUtils.class)) {
                securityUtilsMock.when(SecurityUtils::getCurrentUserId).thenReturn(USER_ID);

                UUID paragraphId = UUID.randomUUID();
                Paragraph paragraph = getValidParagraph();

                when(paragraphRepository.findByIdAndUsersId(paragraphId, USER_ID)).thenReturn(Optional.of(paragraph));
                doNothing().when(paragraphRepository).deleteById(paragraphId);

                paragraphService.deleteParagraph(paragraphId);

                verify(paragraphRepository, times(1)).deleteById(paragraphId);
            }
        }

        @Test
        @DisplayName("deleteParagraph should throw an exception when the paragraph is not found")
        void deleteParagraphShouldThrowExceptionWhenNotFound() {
            try (MockedStatic<SecurityUtils> securityUtilsMock = mockStatic(SecurityUtils.class)) {
                securityUtilsMock.when(SecurityUtils::getCurrentUserId).thenReturn(USER_ID);

                UUID paragraphId = UUID.randomUUID();

                when(paragraphRepository.findByIdAndUsersId(paragraphId, USER_ID)).thenReturn(Optional.empty());

                var exception = assertThrows(IllegalArgumentException.class, () -> paragraphService.deleteParagraph(paragraphId));

                assertEquals("Paragraph with ID " + paragraphId + " does not exist for the current user", exception.getMessage());
            }
        }
    }

    @Nested
    class getFullParagraphById {
        @Test
        @DisplayName("Should return the full paragraph when it exists")
        void getFullParagraphByIdShouldReturnFullParagraph() {
            try (MockedStatic<SecurityUtils> securityUtilsMock = mockStatic(SecurityUtils.class)) {
                securityUtilsMock.when(SecurityUtils::getCurrentUserId).thenReturn(USER_ID);

                UUID paragraphId = UUID.randomUUID();
                Paragraph paragraph = getValidParagraph();
                FullParagraphDTO fullParagraphDTO = getValidFullParagraphDTO();

                when(paragraphRepository.findByIdAndUsersId(paragraphId, USER_ID)).thenReturn(Optional.of(paragraph));
                when(paragraphMapper.toFullParagraphDTO(paragraph)).thenReturn(fullParagraphDTO);

                var result = paragraphService.getFullParagraphById(paragraphId);

                assertEquals(fullParagraphDTO, result);
            }
        }

        @Test
        @DisplayName("Should throw an exception when the paragraph does not exist")
        void getFullParagraphByIdShouldThrowExceptionWhenNotFound() {
            try (MockedStatic<SecurityUtils> securityUtilsMock = mockStatic(SecurityUtils.class)) {
                securityUtilsMock.when(SecurityUtils::getCurrentUserId).thenReturn(USER_ID);

                UUID paragraphId = UUID.randomUUID();

                when(paragraphRepository.findByIdAndUsersId(paragraphId, USER_ID)).thenReturn(Optional.empty());

                var exception = assertThrows(IllegalArgumentException.class, () -> paragraphService.getFullParagraphById(paragraphId));

                assertEquals("Paragraph with ID " + paragraphId + " does not exist", exception.getMessage());
            }
        }
    }
}