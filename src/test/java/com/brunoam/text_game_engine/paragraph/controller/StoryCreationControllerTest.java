package com.brunoam.text_game_engine.paragraph.controller;

import com.brunoam.text_game_engine.paragraph.ParagraphFacade;
import com.brunoam.text_game_engine.paragraph.RequirementType;
import com.brunoam.text_game_engine.paragraph.Type;
import com.brunoam.text_game_engine.paragraph.dto.ChoiceDTO;
import com.brunoam.text_game_engine.paragraph.dto.ParagraphDTO;
import com.brunoam.text_game_engine.paragraph.dto.RequirementDTO;
import org.junit.jupiter.api.DisplayName;
import org.springframework.http.MediaType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(StoryCreationController.class)
public class StoryCreationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ParagraphFacade paragraphFacade;

    @Autowired
    private ObjectMapper objectMapper;

    private final String API_URL = "/storycreation/paragraph";

    private ParagraphDTO getValidParagraphDTO() {
        return ParagraphDTO.builder()
                .name("1")
                .description("Description test")
                .type(Type.STORY)
                .choices(List.of(ChoiceDTO.builder().destinationName("2").description("Test CHOICE").requirements(List.of()).build())).build();
    }

    private ParagraphDTO getInvalidParagraphDTO() {
        return ParagraphDTO.builder()
                .name(null)
                .description("Description test")
                .choices(List.of(ChoiceDTO.builder().description("Test CHOICE").destinationName("2").requirements(List.of()).build()))
                .type(Type.STORY)
                .build();
    }

    @Test
    @DisplayName("Should return OK when creating a paragraph with valid data")
    void createParagraphReturnsOkWhenDataIsValid() throws Exception {
        ParagraphDTO paragraphDTO = getValidParagraphDTO();

        mockMvc.perform(post(this.API_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(paragraphDTO))
        ).andExpect(status().isOk());

        verify(paragraphFacade, times(1)).createParagraph(any(ParagraphDTO.class));
    }


    @Test
    @DisplayName("createParagraph should return bad request when a paragraph choice points to itself")
    void shouldReturnBadRequestWhenParagraphChoicePointsToItself() throws Exception {
        ParagraphDTO paragraphDTO = getValidParagraphDTO().toBuilder()
                .choices(List.of(ChoiceDTO.builder().description("Test CHOICE").destinationName("1").build()))
                .build();

        mockMvc.perform(post(this.API_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(paragraphDTO))
        ).andExpect(status().isUnprocessableContent());

        verify(paragraphFacade, times(0)).createParagraph(any(ParagraphDTO.class));
    }

    @Test
    @DisplayName("createParagraph should return bad request when data is invalid")
    void shouldReturnBadRequestWhenDataIsInvalid() throws Exception {
        ParagraphDTO paragraphDTO = getInvalidParagraphDTO();

        mockMvc.perform(post(this.API_URL)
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

        mockMvc.perform(post(this.API_URL)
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

        mockMvc.perform(post(this.API_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(paragraphDTO))
        ).andExpect(status().isBadRequest());

        verify(paragraphFacade, times(0)).createParagraph(any(ParagraphDTO.class));
    }

    @Test
    @DisplayName("createParagraph should return bad request when a paragraph has choices that point to the same destination")
    void shouldReturnBadRequestWhenParagraphHasChoicesThatPointToTheSameDestination() throws Exception {
        ParagraphDTO paragraphDTO = getValidParagraphDTO().toBuilder()
                .choices(List.of(
                        ChoiceDTO.builder().description("Test CHOICE 2").destinationName("2").build(),
                        ChoiceDTO.builder().description("Test CHOICE 2").destinationName("2").build()
                ))
                .build();


        mockMvc.perform(post(this.API_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(paragraphDTO))
        ).andExpect(status().isUnprocessableContent());

        verify(paragraphFacade, times(0)).createParagraph(any(ParagraphDTO.class));
    }

    @Test
    @DisplayName("createParagraph should return bad request when a paragraph has choices that have the same requirement reference")
    void shouldReturnBadRequestWhenParagraphHasChoicesThatHaveTheSameRequirementReference() throws Exception {
        ParagraphDTO paragraphDTO = getValidParagraphDTO().toBuilder()
                .choices(List.of(ChoiceDTO.builder().description("Test CHOICE 1").destinationName("1").requirements(
                        List.of(RequirementDTO.builder().type(RequirementType.HAS_ITEM).requirementRef("ref1").build(),
                                RequirementDTO.builder().type(RequirementType.HAS_ITEM).requirementRef("ref1").build())).build()))
                .build();

        mockMvc.perform(post(this.API_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(paragraphDTO))
        ).andExpect(status().isBadRequest());

        verify(paragraphFacade, times(0)).createParagraph(any(ParagraphDTO.class));
    }
}