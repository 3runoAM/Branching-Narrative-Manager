package com.brunoam.branching_narrative_manager.item.controller;

import com.brunoam.branching_narrative_manager.item.ItemFacade;
import com.brunoam.branching_narrative_manager.item.dto.ItemDTO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


import java.util.UUID;

@WebMvcTest(ItemController.class)
public class ItemControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper mapper;

    @MockitoBean
    private ItemFacade itemFacade;

    private final String API_URL = "/item";

    private ItemDTO getValidItemDTO() {
        return ItemDTO.builder()
                .name("Golden Key")
                .description("A really shiny key, made of pure gold")
                .prefix("")
                .decimalPlaces(0)
                .tagGroup("key")
                .storyId(UUID.fromString("0ed0367f-8fd2-4163-a9aa-d8597f47f113"))
                .build();
    }

    @Nested
    class createItem {
        @Test
        @DisplayName("Should return ok when data is valid")
        void shouldReturnOk_WhenDataIsValid() throws Exception {
            ItemDTO item = getValidItemDTO();

            mockMvc.perform(post(API_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(mapper.writeValueAsString(item))
            ).andExpect(status().isOk());

            verify(itemFacade, times(1)).createItem(item);
        }

        @Test
        @DisplayName("Should return bad request when data is invalid")
        void shouldReturnBadRequest_WhenDataIsInvalid() throws Exception {
            ItemDTO item = getValidItemDTO().toBuilder()
                    .name("")
                    .build();

            mockMvc.perform(post(API_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(mapper.writeValueAsString(item))
            ).andExpect(status().isBadRequest());

            verify(itemFacade, never()).createItem(item);
        }
    }

    @Nested
    class getItemById {
        @Test
        @DisplayName("Should return ok when item exists")
        void shouldReturnOk_WhenItemExists() throws Exception {
            UUID itemId = UUID.fromString("0ed0367f-8fd2-4163-a9aa-d8597f47f113");
            ItemDTO item = getValidItemDTO();

            when(itemFacade.getItem(itemId)).thenReturn(item);

            mockMvc.perform(get(API_URL + "/{itemId}", itemId)).andExpect(status().isOk());

            verify(itemFacade, times(1)).getItem(itemId);
        }

        @Test
        @DisplayName("Should return unprocessable entity when itemId is invalid")
        void shouldReturnUnprocessableEntity_WhenItemIdIsInvalid() throws Exception {

            mockMvc.perform(get(API_URL + "/{itemId}", "123456")
            ).andExpect(status().isUnprocessableContent());

            verify(itemFacade, never()).getItem(any());
        }
    }

    @Nested
    class searchItemsByStory {
        @Test
        @DisplayName("Should return ok when storyId is valid")
        void shouldReturnOk_WhenStoryIdIsValid() throws Exception {
            UUID storyId = UUID.fromString("0ed0367f-8fd2-4163-a9aa-d8597f47f113");

            mockMvc.perform(post(API_URL + "/{storyId}/all", storyId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{}")
            ).andExpect(status().isOk());

            verify(itemFacade, times(1)).searchItemsByStory(eq(storyId), any());
        }

        @Test
        @DisplayName("Should return unprocessable entity when storyId is invalid")
        void shouldReturnUnprocessableEntity_WhenStoryIdIsInvalid() throws Exception {

            mockMvc.perform(post(API_URL + "/{storyId}/all", "123456")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{}")
            ).andExpect(status().isUnprocessableContent());

            verify(itemFacade, never()).searchItemsByStory(any(), any());
        }

        @Test
        @DisplayName("Should return ok when story id is not found")
        void shouldReturnOk_WhenStoryIdIsNotFound() throws Exception {
            UUID storyId = UUID.fromString("0ed0367f-8fd2-4163-a9aa-d8597f47f113");

            mockMvc.perform(post(API_URL + "/{storyId}/all", storyId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{}")
            ).andExpect(status().isOk());

            verify(itemFacade, times(1)).searchItemsByStory(eq(storyId), any());
        }
    }

    @Nested
    class updateItem {
        @Test
        @DisplayName("Should return ok when itemId is valid")
        void shouldReturnOk_WhenItemIdIsValid() throws Exception {
            UUID itemId = UUID.fromString("0ed0367f-8fd2-4163-a9aa-d8597f47f113");
            ItemDTO item = getValidItemDTO();

            mockMvc.perform(put(API_URL + "/{itemId}", itemId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(mapper.writeValueAsString(item))
            ).andExpect(status().isOk());

            verify(itemFacade, times(1)).updateItem(eq(itemId), any());
        }

        @Test
        @DisplayName("Should return unprocessable entity when itemId is invalid")
        void shouldReturnUnprocessableEntity_WhenItemIdIsInvalid() throws Exception {
            ItemDTO item = getValidItemDTO();

            mockMvc.perform(put(API_URL + "/{itemId}", "123456")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(mapper.writeValueAsString(item))
            ).andExpect(status().isUnprocessableContent());

            verify(itemFacade, never()).updateItem(any(), any());
        }

        @Test
        @DisplayName("Should return bad request when data is invalid")
        void shouldReturnBadRequest_WhenDataIsInvalid() throws Exception {
            UUID itemId = UUID.fromString("0ed0367f-8fd2-4163-a9aa-d8597f47f113");
            ItemDTO item = getValidItemDTO().toBuilder()
                    .name("")
                    .build();


            mockMvc.perform(put(API_URL + "/{itemId}", itemId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(mapper.writeValueAsString(item))
            ).andExpect(status().isBadRequest());
        }
    }

    @Nested
    class deleteItem {
        @Test
        @DisplayName("Should return no content when itemId is valid")
        void shouldReturnNoContent_WhenItemIdIsValid() throws Exception {
            UUID itemId = UUID.fromString("0ed0367f-8fd2-4163-a9aa-d8597f47f113");

            mockMvc.perform(delete(API_URL + "/{itemId}", itemId)).andExpect(status().isNoContent());

            verify(itemFacade, times(1)).deleteItem(eq(itemId));
        }

        @Test
        @DisplayName("Should return unprocessable entity when itemId is invalid")
        void shouldReturnUnprocessableEntity_WhenItemIdIsInvalid() throws Exception {

            mockMvc.perform(delete(API_URL + "/{itemId}", "123456")
            ).andExpect(status().isUnprocessableContent());

            verify(itemFacade, never()).deleteItem(any());
        }
    }

    @Nested
    class getAllMinimalItemsByStoryId {
        @Test
        @DisplayName("Should return ok when storyId is valid")
        void shouldReturnOk_WhenStoryIdIsValid() throws Exception {
            UUID storyId = UUID.fromString("0ed0367f-8fd2-4163-a9aa-d8597f47f113");

            mockMvc.perform(get(API_URL + "/{storyId}/all-minimal", storyId)
                    .contentType(MediaType.APPLICATION_JSON)
            ).andExpect(status().isOk());

            verify(itemFacade, times(1)).getAllMinimalItemsByStoryId(eq(storyId));
        }

        @Test
        @DisplayName("Should return unprocessable entity when storyId is invalid")
        void shouldReturnUnprocessableEntity_WhenStoryIdIsInvalid() throws Exception {

            mockMvc.perform(get(API_URL + "/{storyId}/all-minimal", "123456")
                    .contentType(MediaType.APPLICATION_JSON)
            ).andExpect(status().isUnprocessableContent());

            verify(itemFacade, never()).getAllMinimalItemsByStoryId(any());
        }
    }
}
