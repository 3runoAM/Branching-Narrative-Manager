package com.brunoam.branching_narrative_manager.story.controller;

import com.brunoam.branching_narrative_manager.compartilhado.dto.SearchDTO;
import com.brunoam.branching_narrative_manager.story.StoryFacade;
import com.brunoam.branching_narrative_manager.story.dto.CreateStoryDTO;
import org.junit.jupiter.api.DisplayName;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.util.UUID;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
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

    @Nested
    class searchStories {

        private SearchDTO getSearchDTOWithTerm() {
            return new SearchDTO("searchTerm", 1, 10);
        }

        private SearchDTO getSearchDTOWithoutTerm() {
            return new SearchDTO("", 1, 10);
        }

        @Test
        @DisplayName("Should return ok when searchTerm is filled in")
        void shouldReturnOk_WhenSearchTermIsFilledIn() throws Exception {
            SearchDTO search = getSearchDTOWithTerm();

            mockMvc.perform(post(API_URL + "/search")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(mapper.writeValueAsString(search))
            ).andExpect(status().isOk());

            verify(storyFacade, times(1)).searchStories(search);

        }

        @Test
        @DisplayName("Should return ok when searchTerm is not filled in")
        void shouldReturnOk_WhenSearchTermIsNotFilledIn() throws Exception {
            SearchDTO search = getSearchDTOWithoutTerm();

            mockMvc.perform(post(API_URL + "/search")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(mapper.writeValueAsString(search))
            ).andExpect(status().isOk());

            verify(storyFacade, times(1)).searchStories(search);
        }
    }

    @Nested
    class getStory {
        @Test
        @DisplayName("Should return ok when storyId is valid")
        void shouldReturnOk_WhenStoryIdIsValid() throws Exception {
            UUID storyId = UUID.fromString("5f41bb96-250a-4a94-a94f-58d5bbba2ece");

            mockMvc.perform(get(API_URL + "/" + storyId)).andExpect(status().isOk());

            verify(storyFacade, times(1)).getStory(any());
        }

        @Test
        @DisplayName("Should return unprocessable entity when storyId is invalid")
        void shouldReturnBadRequest_WhenStoryIdIsNull() throws Exception {
            mockMvc.perform(get(API_URL + "/{storyId}", "123456")).andExpect(status().isUnprocessableContent());

            verify(storyFacade, never()).getStory(any());
        }
    }

}