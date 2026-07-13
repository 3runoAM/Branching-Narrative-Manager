package com.brunoam.text_game_engine.paragraph.controller;

import com.brunoam.text_game_engine.paragraph.ParagraphFacade;
import com.brunoam.text_game_engine.paragraph.Type;
import com.brunoam.text_game_engine.paragraph.dto.ChoiceDTO;
import com.brunoam.text_game_engine.paragraph.dto.ParagraphDTO;
import org.junit.jupiter.api.DisplayName;
import org.mockito.Mock;
import org.springframework.http.MediaType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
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
                .number("1")
                .description("Description test")
                .choices(List.of(ChoiceDTO.builder().description("Test CHOICE").destinationNumber("2").build()))
                .type(Type.STORY)
                .build();
    }

    private ParagraphDTO getInvalidParagraphDTO() {
        return ParagraphDTO.builder()
                .number(null)
                .description(null)
                .choices(null)
                .type(null)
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
    @DisplayName("Should return Bad Request when creating a paragraph with invalid data")
    void createParagraphReturnsBadRequestWhenDataIsInvalid() throws Exception {
        ParagraphDTO paragraphDTO = getInvalidParagraphDTO();

        mockMvc.perform(post(this.API_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(paragraphDTO))
        ).andExpect(status().isBadRequest());

        verify(paragraphFacade, times(0)).createParagraph(any(ParagraphDTO.class));
    }
}