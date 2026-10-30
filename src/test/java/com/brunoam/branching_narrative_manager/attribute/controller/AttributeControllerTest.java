package com.brunoam.branching_narrative_manager.attribute.controller;

import com.brunoam.branching_narrative_manager.attribute.AttributeFacade;
import com.brunoam.branching_narrative_manager.attribute.dto.AttributeDTO;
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

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AttributeController.class)
class AttributeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper mapper;

    @MockitoBean
    private AttributeFacade attributeFacade;

    private final String API_URL = "/attribute";

    private final UUID storyId = UUID.fromString("0ed0367f-8fd2-4163-a9aa-d8597f47f113");

    private final UUID attributeId = UUID.fromString("52bfe6cf-5fe9-44d9-b048-ae76f9ec4ade");

    private AttributeDTO getValidAttributeDTO() {
        return AttributeDTO.builder()
                .name("Strength")
                .maxValue(100L)
                .description("Character strength attribute")
                .prefix("")
                .storyId(storyId)
                .build();
    }

    @Nested
    class createAttribute {
        @Test
        @DisplayName("Should return ok when data is valid")
        void shouldReturnOk_WhenDataIsValid() throws Exception {
            AttributeDTO attributeDTO = getValidAttributeDTO();

            mockMvc.perform(post(API_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(mapper.writeValueAsString(attributeDTO))
            ).andExpect(status().isOk());

            verify(attributeFacade, times(1)).createAttribute(attributeDTO);
        }

        @Test
        @DisplayName("Should return bad request when data is invalid")
        void shouldReturnBadRequest_WhenDataIsInvalid() throws Exception {
            AttributeDTO attributeDTO = getValidAttributeDTO()
                    .toBuilder()
                    .name("")
                    .build();

            mockMvc.perform(post(API_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(mapper.writeValueAsString(attributeDTO))
            ).andExpect(status().isBadRequest());

            verify(attributeFacade, never()).createAttribute(any());
        }

        @Test
        @DisplayName("Should return bad request when storyId is null")
        void shouldReturnBadRequest_WhenStoryIdIsNull() throws Exception {
            AttributeDTO attributeDTO = getValidAttributeDTO()
                    .toBuilder()
                    .storyId(null)
                    .build();

            mockMvc.perform(post(API_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(mapper.writeValueAsString(attributeDTO))
            ).andExpect(status().isBadRequest());

            verify(attributeFacade, never()).createAttribute(any());
        }

        @Test
        @DisplayName("Should return bad request when maxValue is invalid")
        void shouldReturnBadRequest_WhenMaxValueIsInvalid() throws Exception {
            AttributeDTO attributeDTO = getValidAttributeDTO()
                    .toBuilder()
                    .maxValue(0L)
                    .build();

            mockMvc.perform(post(API_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(mapper.writeValueAsString(attributeDTO))
            ).andExpect(status().isBadRequest());

            verify(attributeFacade, never()).createAttribute(any());
        }
    }

    @Nested
    class searchAttributes {
        @Test
        @DisplayName("Should return ok when storyId is valid")
        void shouldReturnOk_WhenStoryIdIsValid() throws Exception {
            mockMvc.perform(post(API_URL + "/{storyId}/all", storyId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{}")
            ).andExpect(status().isOk());

            verify(attributeFacade, times(1)).searchAttributes(
                    argThat(searchDTO -> storyId.equals(searchDTO.storyId()))
            );
        }

        @Test
        @DisplayName("Should return unprocessable entity when storyId is invalid")
        void shouldReturnUnprocessableEntity_WhenStoryIdIsInvalid() throws Exception {
            mockMvc.perform(post(API_URL + "/{storyId}/all", "123456")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{}")
            ).andExpect(status().isUnprocessableContent());

            verify(attributeFacade, never()).searchAttributes(any());
        }

        @Test
        @DisplayName("Should return ok when no attributes are found")
        void shouldReturnOk_WhenNoAttributesAreFound() throws Exception {
            mockMvc.perform(post(API_URL + "/{storyId}/all", storyId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{}")
            ).andExpect(status().isOk());

            verify(attributeFacade, times(1)).searchAttributes(any());
        }
    }

    @Nested
    class getAllMinimalAttributesByStoryId {
        @Test
        @DisplayName("Should return ok when storyId is valid")
        void shouldReturnOk_WhenStoryIdIsValid() throws Exception {
            mockMvc.perform(get(API_URL + "/{storyId}/all-minimal", storyId))
                    .andExpect(status().isOk());

            verify(attributeFacade, times(1))
                    .getAllMinimalAttributesByStoryId(storyId);
        }

        @Test
        @DisplayName("Should return unprocessable entity when storyId is invalid")
        void shouldReturnUnprocessableEntity_WhenStoryIdIsInvalid() throws Exception {
            mockMvc.perform(get(API_URL + "/{storyId}/all-minimal", "123456"))
                    .andExpect(status().isUnprocessableContent());

            verify(attributeFacade, never())
                    .getAllMinimalAttributesByStoryId(any());
        }
    }

    @Nested
    class getAttributeById {
        @Test
        @DisplayName("Should return ok when attributeId is valid")
        void shouldReturnOk_WhenAttributeIdIsValid() throws Exception {
            mockMvc.perform(get(API_URL + "/{attributeId}", attributeId))
                    .andExpect(status().isOk());

            verify(attributeFacade, times(1))
                    .getAttributeById(attributeId);
        }

        @Test
        @DisplayName("Should return unprocessable entity when attributeId is invalid")
        void shouldReturnUnprocessableEntity_WhenAttributeIdIsInvalid() throws Exception {
            mockMvc.perform(get(API_URL + "/{attributeId}", "123456"))
                    .andExpect(status().isUnprocessableContent());

            verify(attributeFacade, never()).getAttributeById(any());
        }
    }

    @Nested
    class updateAttribute {
        @Test
        @DisplayName("Should return ok when data is valid")
        void shouldReturnOk_WhenDataIsValid() throws Exception {
            AttributeDTO attributeDTO = getValidAttributeDTO();

            mockMvc.perform(put(API_URL + "/{attributeId}", attributeId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(mapper.writeValueAsString(attributeDTO))
            ).andExpect(status().isOk());

            verify(attributeFacade, times(1)).updateAttribute(
                    eq(attributeId),
                    argThat(updatedAttribute ->
                            attributeId.equals(updatedAttribute.attributeId())
                    )
            );
        }

        @Test
        @DisplayName("Should return unprocessable entity when attributeId is invalid")
        void shouldReturnUnprocessableEntity_WhenAttributeIdIsInvalid() throws Exception {
            AttributeDTO attributeDTO = getValidAttributeDTO();

            mockMvc.perform(put(API_URL + "/{attributeId}", "123456")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(mapper.writeValueAsString(attributeDTO))
            ).andExpect(status().isUnprocessableContent());

            verify(attributeFacade, never()).updateAttribute(any(), any());
        }

        @Test
        @DisplayName("Should return bad request when data is invalid")
        void shouldReturnBadRequest_WhenDataIsInvalid() throws Exception {
            AttributeDTO attributeDTO = getValidAttributeDTO()
                    .toBuilder()
                    .name("")
                    .build();

            mockMvc.perform(put(API_URL + "/{attributeId}", attributeId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(mapper.writeValueAsString(attributeDTO))
            ).andExpect(status().isBadRequest());

            verify(attributeFacade, never()).updateAttribute(any(), any());
        }
    }

    @Nested
    class deleteAttribute {
        @Test
        @DisplayName("Should return ok when attributeId is valid")
        void shouldReturnOk_WhenAttributeIdIsValid() throws Exception {
            mockMvc.perform(delete(API_URL + "/{attributeId}", attributeId))
                    .andExpect(status().isOk());

            verify(attributeFacade, times(1)).deleteAttribute(attributeId);
        }

        @Test
        @DisplayName("Should return unprocessable entity when attributeId is invalid")
        void shouldReturnUnprocessableEntity_WhenAttributeIdIsInvalid() throws Exception {
            mockMvc.perform(delete(API_URL + "/{attributeId}", "123456"))
                    .andExpect(status().isUnprocessableContent());

            verify(attributeFacade, never()).deleteAttribute(any());
        }
    }
}