package com.brunoam.branching_narrative_manager.story.controller;

import com.brunoam.branching_narrative_manager.story.StoryFacade;
import com.brunoam.branching_narrative_manager.story.dto.CreateStoryDTO;
import org.junit.jupiter.api.DisplayName;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(StoryController.class)
public class StoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper mapper;

    @MockitoBean
    private StoryFacade storyFacade;

    private final String API_URL = "/story";


    @Nested
    class createStory {
        private CreateStoryDTO getValidCreateStoryDTO() {
            return new CreateStoryDTO("Valid Title", "Valid Plot Summary");
        }

        private CreateStoryDTO getEmptyCreateStoryDTO() {
            return new CreateStoryDTO("", "");
        }

        private CreateStoryDTO getNullCreateStoryDTO() {
            return new CreateStoryDTO(null, null);
        }

        @Test
        @DisplayName("Should return ok when data is valid")
        void shouldReturnOk_WhenDataIsValid() throws Exception {
            CreateStoryDTO story = getValidCreateStoryDTO();

            mockMvc.perform(post(API_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(mapper.writeValueAsString(story))
            ).andExpect(status().isOk());

            verify(storyFacade, times(1)).createStory(story);
        }

        @Test
        @DisplayName("Should return bad request when data is invalid")
        void shouldReturnBadRequest_WhenDataIsInvalid() throws Exception {
            CreateStoryDTO story = getEmptyCreateStoryDTO();

            mockMvc.perform(post(API_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(mapper.writeValueAsString(story))
            ).andExpect(status().isBadRequest());

            verify(storyFacade, never()).createStory(story);
        }

        @Test
        @DisplayName("Should return bad request when data is null")
        void shouldReturnBadRequest_WhenDataIsNull() throws Exception {
            CreateStoryDTO story = getNullCreateStoryDTO();

            mockMvc.perform(post(API_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(mapper.writeValueAsString(story))
            ).andExpect(status().isBadRequest());

            verify(storyFacade, never()).createStory(story);
        }
    }

}