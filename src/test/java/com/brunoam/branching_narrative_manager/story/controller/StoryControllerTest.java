package com.brunoam.branching_narrative_manager.story.controller;

import com.brunoam.branching_narrative_manager.shared.dto.SearchDTO;
import com.brunoam.branching_narrative_manager.story.StoryFacade;
import com.brunoam.branching_narrative_manager.story.dto.CreateStoryDTO;
import com.brunoam.branching_narrative_manager.story.dto.UpdateStoryDTO;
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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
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
    class getStory  {
        @Test
        @DisplayName("Should return ok when storyId is valid")
        void shouldReturnOk_WhenStoryIdIsValid() throws Exception {
            UUID storyId = UUID.randomUUID();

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

    @Nested
    class getMinimalStory {
        @Test
        @DisplayName("Should return ok when storyId is valid")
        void shouldReturnOk_WhenStoryIdIsValid() throws Exception {
            UUID storyId = UUID.randomUUID();

            mockMvc.perform(get(API_URL + "/minimal/" + storyId)).andExpect(status().isOk());

            verify(storyFacade, times(1)).getMinimalStory(any());
        }

        @Test
        @DisplayName("Should return unprocessable entity when storyId is invalid")
        void shouldReturnBadRequest_WhenStoryIdIsNull() throws Exception {
            mockMvc.perform(get(API_URL + "/minimal/{storyId}", "123456")).andExpect(status().isUnprocessableContent());

            verify(storyFacade, never()).getMinimalStory(any());
        }
    }

    @Nested
    class updateStory {
        @Test
        @DisplayName("Should return ok when storyId is valid")
        void shouldReturnOk_WhenStoryIdIsValid() throws Exception {
            UUID storyId = UUID.randomUUID();
            UpdateStoryDTO storyUpdate = new UpdateStoryDTO(storyId, "Updated Title", "Updated Plot Summary");

            mockMvc.perform(put(API_URL + "/" + storyId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(mapper.writeValueAsString(storyUpdate))
            ).andExpect(status().isOk());

            verify(storyFacade, times(1)).updateStory(eq(storyUpdate));
        }


        @Test
        @DisplayName("Should return unprocessable entity when storyId is invalid")
        void shouldReturnBadRequest_WhenStoryIdIsNull() throws Exception {
            UpdateStoryDTO storyUpdate = new UpdateStoryDTO(null, "Updated Title", "Updated Plot Summary");

            mockMvc.perform(put(API_URL + "/{storyId}", "123456")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(mapper.writeValueAsString(storyUpdate))
            ).andExpect(status().isUnprocessableContent());

            verify(storyFacade, never()).updateStory(storyUpdate);
        }

        @Test
        @DisplayName("Should return bad request when data is invalid")
        void shouldReturnBadRequest_WhenDataIsInvalid() throws Exception {
            UUID storyId = UUID.randomUUID();
            UpdateStoryDTO storyUpdate = new UpdateStoryDTO(storyId, "", "");

            mockMvc.perform(put(API_URL + "/" + storyId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(mapper.writeValueAsString(storyUpdate))
            ).andExpect(status().isBadRequest());

            verify(storyFacade, never()).updateStory(storyUpdate);
        }
    }

    @Nested
    class deleteStory {
        @Test
        @DisplayName("Should return ok when storyId is valid")
        void shouldReturnOk_WhenStoryIdIsValid() throws Exception {
            UUID storyId = UUID.randomUUID();

            mockMvc.perform(delete(API_URL + "/" + storyId)).andExpect(status().isOk());

            verify(storyFacade, times(1)).deleteStory(any());
        }

        @Test
        @DisplayName("Should return unprocessable entity when storyId is invalid")
        void shouldReturnBadRequest_WhenStoryIdIsNull() throws Exception {
            mockMvc.perform(delete(API_URL + "/{storyId}", "123456")).andExpect(status().isUnprocessableContent());

            verify(storyFacade, never()).deleteStory(any());
        }
    }
}