package com.brunoam.branching_narrative_manager.paragraph.controller;

import com.brunoam.branching_narrative_manager.paragraph.OperationChoiceRequirement;
import com.brunoam.branching_narrative_manager.paragraph.ParagraphFacade;
import com.brunoam.branching_narrative_manager.paragraph.Type;
import com.brunoam.branching_narrative_manager.paragraph.dto.ChoiceDTO;
import com.brunoam.branching_narrative_manager.paragraph.dto.ParagraphDTO;
import com.brunoam.branching_narrative_manager.paragraph.dto.RequirementDTO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.springframework.http.MediaType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ParagraphController.class)
public class ParagraphControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ParagraphFacade paragraphFacade;

    @Autowired
    private ObjectMapper objectMapper;

    private final String API_URL = "/paragraph";

    private ParagraphDTO getValidParagraphDTO() {
        return ParagraphDTO.builder()
                .storyId(UUID.fromString("52bfe6cf-5fe9-44d9-b048-ae76f9ec4ade"))
                .paragraphNumber(1)
                .description("Description test")
                .type(Type.STORY)
                .choices(List.of(ChoiceDTO.builder().destinationNumber(2).description("Test CHOICE").requirements(List.of()).build())).build();
    }

    private ParagraphDTO getInvalidParagraphDTO() {
        return ParagraphDTO.builder()
                .paragraphNumber(null)
                .description("Description test")
                .choices(List.of(ChoiceDTO.builder().destinationNumber(2).description("Test CHOICE").requirements(List.of()).build()))
                .type(Type.STORY)
                .build();
    }

    @Nested
    class createParagraph {
        @Test
        @DisplayName("Should return OK when creating a paragraph with valid data")
        void createParagraphReturnsOkWhenDataIsValid() throws Exception {
            ParagraphDTO paragraphDTO = getValidParagraphDTO();

            mockMvc.perform(post(API_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(paragraphDTO))
            ).andExpect(status().isOk());

            verify(paragraphFacade, times(1)).createParagraph(any(ParagraphDTO.class));
        }

        @Test
        @DisplayName("createParagraph should return bad request when a paragraph choice points to itself")
        void shouldReturnBadRequestWhenParagraphChoicePointsToItself() throws Exception {
            ParagraphDTO paragraphDTO = getValidParagraphDTO().toBuilder()
                    .paragraphNumber(1)
                    .choices(List.of(ChoiceDTO.builder().description("Test CHOICE").destinationNumber(1).build()))
                    .build();

            mockMvc.perform(post(API_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(paragraphDTO))
            ).andExpect(status().isUnprocessableContent());

            verify(paragraphFacade, times(0)).createParagraph(any(ParagraphDTO.class));
        }

        @Test
        @DisplayName("createParagraph should return bad request when data is invalid")
        void shouldReturnBadRequestWhenDataIsInvalid() throws Exception {
            ParagraphDTO paragraphDTO = getInvalidParagraphDTO();

            mockMvc.perform(post(API_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(paragraphDTO))
            ).andExpect(status().isBadRequest());

            verify(paragraphFacade, times(0)).createParagraph(any(ParagraphDTO.class));
        }

        @Test
        @DisplayName("createParagraph should return bad request when a NO_RETURN typed paragraph has choices")
        void shouldReturnBadRequestWhenNoReturnTypeHasChoices() throws Exception {
            ParagraphDTO paragraphDTO = getValidParagraphDTO().toBuilder()
                    .type(Type.NO_RETURN)
                    .build();

            mockMvc.perform(post(API_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(paragraphDTO))
            ).andExpect(status().isBadRequest());

            verify(paragraphFacade, times(0)).createParagraph(any(ParagraphDTO.class));
        }

        @Test
        @DisplayName("createParagraph should return bad request when a non NO_RETURN typed paragraph has no choices")
        void shouldReturnBadRequestWhenNonNoReturnTypeHasNoChoices() throws Exception {
            ParagraphDTO paragraphDTO = getValidParagraphDTO().toBuilder()
                    .choices(List.of())
                    .build();

            mockMvc.perform(post(API_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(paragraphDTO))
            ).andExpect(status().isBadRequest());

            verify(paragraphFacade, times(0)).createParagraph(any(ParagraphDTO.class));
        }

        @Test
        @DisplayName("createParagraph should return bad request when a paragraph has choices that point to the same destination")
        void shouldReturnBadRequestWhenParagraphHasChoicesThatPointToTheSameDestination() throws Exception {
            ParagraphDTO paragraphDTO = getValidParagraphDTO().toBuilder()
                    .paragraphNumber(1)
                    .choices(List.of(
                            ChoiceDTO.builder().description("Test CHOICE 2").destinationNumber(2).build(),
                            ChoiceDTO.builder().description("Test CHOICE 2").destinationNumber(2).build()
                    ))
                    .build();

            mockMvc.perform(post(API_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(paragraphDTO))
            ).andExpect(status().isUnprocessableContent());

            verify(paragraphFacade, times(0)).createParagraph(any(ParagraphDTO.class));
        }

        @Test
        @DisplayName("createParagraph should return bad request when a paragraph has choices that have the same requirement reference")
        void shouldReturnBadRequestWhenParagraphHasChoicesThatHaveTheSameRequirementReference() throws Exception {
            ParagraphDTO paragraphDTO = getValidParagraphDTO().toBuilder()
                    .choices(List.of(ChoiceDTO.builder().description("Test CHOICE 1").destinationNumber(1).requirements(
                            List.of(RequirementDTO.builder().operationChoiceRequirement(OperationChoiceRequirement.EQUAL).itemId(UUID.randomUUID()).quantityNeeded(1L).build(),
                                    RequirementDTO.builder().operationChoiceRequirement(OperationChoiceRequirement.EQUAL).itemId(UUID.randomUUID()).quantityNeeded(1L).build())).build())).build();

            mockMvc.perform(post(API_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(paragraphDTO))
            ).andExpect(status().isBadRequest());

            verify(paragraphFacade, times(0)).createParagraph(any(ParagraphDTO.class));
        }
    }

    @Nested
    class getParagraphById {
        @Test
        @DisplayName("Should return OK when getting a paragraph by id with valid data")
        void getParagraphByIdReturnsOkWhenDataIsValid() throws Exception {
            mockMvc.perform(get(API_URL + "/{paragraphId}", "00000000-0000-0000-0000-000000000000")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{}")
            ).andExpect(status().isOk());

            verify(paragraphFacade, times(1)).getParagraphById(any());
        }

        @Test
        @DisplayName("Should return unprocessable entity when getting a paragraph by id with invalid UUID")
        void getParagraphByIdReturnsUnprocessableEntityWhenUUIDIsInvalid() throws Exception {
            mockMvc.perform(get(API_URL + "/{paragraphId}", "invalid-uuid")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{}")
            ).andExpect(status().isUnprocessableContent());

            verify(paragraphFacade, times(0)).getParagraphById(any());
        }
    }

    @Nested
    class searchParagraphsByStory {
        @Test
        @DisplayName("Should return OK when searching paragraphs by story with valid data")
        void searchParagraphsByStoryReturnsOkWhenDataIsValid() throws Exception {
            mockMvc.perform(post(API_URL + "/{storyId}/all", "00000000-0000-0000-0000-000000000000")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{}")
            ).andExpect(status().isOk());

            verify(paragraphFacade, times(1)).searchParagraphsByStory(any());
        }

        @Test
        @DisplayName("Should return unprocessable entity when searching paragraphs by story with invalid UUID")
        void searchParagraphsByStoryReturnsUnprocessableEntityWhenUUIDIsInvalid() throws Exception {
            mockMvc.perform(post(API_URL + "/{storyId}/all", "invalid-uuid")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{}")
            ).andExpect(status().isUnprocessableContent());

            verify(paragraphFacade, times(0)).searchParagraphsByStory(any());
        }

        @Test
        @DisplayName("Should return ok when story id is not found")
        void searchParagraphsByStoryReturnsEmptyDataWhenStoryIdIsNotFound() throws Exception {
            mockMvc.perform(post(API_URL + "/{storyId}/all", "00000000-0000-0000-0000-000000000000")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{}")
            ).andExpect(status().isOk());

            verify(paragraphFacade, times(1)).searchParagraphsByStory(any());
        }
    }

    @Nested
    class searchOrphanChoicesByStory {
        @Test
        @DisplayName("Should return OK when searching orphan choices by story with valid data")
        void searchOrphanChoicesByStoryReturnsOkWhenDataIsValid() throws Exception {
            mockMvc.perform(post(API_URL + "/{storyId}/orphan", "00000000-0000-0000-0000-000000000000")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{}")
            ).andExpect(status().isOk());

            verify(paragraphFacade, times(1)).orphanChoicesByStory(any());
        }

        @Test
        @DisplayName("Should return unprocessable entity when searching orphan choices by story with invalid UUID")
        void searchOrphanChoicesByStoryReturnsUnprocessableEntityWhenUUIDIsInvalid() throws Exception {
            mockMvc.perform(post(API_URL + "/{storyId}/orphan", "invalid-uuid")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{}")
            ).andExpect(status().isUnprocessableContent());

            verify(paragraphFacade, times(0)).orphanChoicesByStory(any());
        }

        @Test
        @DisplayName("Should return ok when story id is not found")
        void searchOrphanChoicesByStoryReturnsEmptyDataWhenStoryIdIsNotFound() throws Exception {
            mockMvc.perform(post(API_URL + "/{storyId}/orphan", "00000000-0000-0000-0000-000000000000")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{}")
            ).andExpect(status().isOk());
        }
    }

    @Nested
    class updateParagraph {
        @Test
        @DisplayName("Should return OK when updating a paragraph with valid data")
        void updateParagraphReturnsOkWhenDataIsValid() throws Exception {
            ParagraphDTO paragraphDTO = getValidParagraphDTO();

            mockMvc.perform(put(API_URL + "/{paragraphId}", "00000000-0000-0000-0000-000000000000")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(paragraphDTO))
            ).andExpect(status().isOk());

            verify(paragraphFacade, times(1)).updateParagraph(any(), any(ParagraphDTO.class));
        }

        @Test
        @DisplayName("Should return unprocessable entity when updating a paragraph with invalid data")
        void updateParagraphReturnsUnprocessableEntityWhenUUIDIsInvalid() throws Exception {
            ParagraphDTO paragraphDTO = null;

            mockMvc.perform(put(API_URL + "/{paragraphId}", "invalid-uuid")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(paragraphDTO))
            ).andExpect(status().isUnprocessableContent());

            verify(paragraphFacade, times(0)).updateParagraph(any(), any(ParagraphDTO.class));
        }
    }

    @Nested
    class deleteParagraph {
        @Test
        @DisplayName("Should return OK when deleting a paragraph with valid data")
        void deleteParagraphReturnsOkWhenDataIsValid() throws Exception {
            mockMvc.perform(delete(API_URL + "/{paragraphId}", "00000000-0000-0000-0000-000000000000")
                    .contentType(MediaType.APPLICATION_JSON)
            ).andExpect(status().isOk());

            verify(paragraphFacade, times(1)).deleteParagraph(any());
        }

        @Test
        @DisplayName("Should return unprocessable entity when deleting a paragraph with invalid UUID")
        void deleteParagraphReturnsUnprocessableEntityWhenUUIDIsInvalid() throws Exception {
            mockMvc.perform(delete(API_URL + "/{paragraphId}", "invalid-uuid")
                    .contentType(MediaType.APPLICATION_JSON)
            ).andExpect(status().isUnprocessableContent());

            verify(paragraphFacade, times(0)).deleteParagraph(any());
        }
    }

    @Nested
    class getFullParagraphById {
        @Test
        @DisplayName("Should return OK when getting a full paragraph by id with valid data")
        void getFullParagraphByIdReturnsOkWhenDataIsValid() throws Exception {
            mockMvc.perform(get(API_URL + "/{paragraphId}/full", "00000000-0000-0000-0000-000000000000")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{}")
            ).andExpect(status().isOk());

            verify(paragraphFacade, times(1)).getFullParagraphById(any());
        }

        @Test
        @DisplayName("Should return unprocessable entity when getting a full paragraph by id with invalid UUID")
        void getFullParagraphByIdReturnsUnprocessableEntityWhenUUIDIsInvalid() throws Exception {
            mockMvc.perform(get(API_URL + "/{paragraphId}/full", "invalid-uuid")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{}")
            ).andExpect(status().isUnprocessableContent());

            verify(paragraphFacade, times(0)).getFullParagraphById(any());
        }
    }
}