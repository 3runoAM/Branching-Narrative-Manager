package com.brunoam.branching_narrative_manager.enemy.controller;

import com.brunoam.branching_narrative_manager.enemy.EnemyFacade;
import com.brunoam.branching_narrative_manager.enemy.dto.CreateEnemyDTO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(EnemyController.class)
class EnemyControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper mapper;

    @MockitoBean
    private EnemyFacade enemyFacade;

    private static final String API_URL = "/enemy";

    private final UUID storyId =
            UUID.fromString("0ed0367f-8fd2-4163-a9aa-d8597f47f113");

    private final UUID enemyId =
            UUID.fromString("52bfe6cf-5fe9-44d9-b048-ae76f9ec4ade");

    private CreateEnemyDTO getValidCreateEnemyDTO() {
        return CreateEnemyDTO.builder()
                .name("Goblin")
                .description("A dangerous goblin")
                .tagGroup("goblin")
                .storyId(storyId)
                .attributes(List.of(UUID.randomUUID()))
                .build();
    }

    @Nested
    class createEnemy {

        @Test
        @DisplayName("Should return ok when data is valid")
        void shouldReturnOk_WhenDataIsValid() throws Exception {
            CreateEnemyDTO enemyDTO = getValidCreateEnemyDTO();

            mockMvc.perform(post(API_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(mapper.writeValueAsString(enemyDTO))
            ).andExpect(status().isOk());

            verify(enemyFacade, times(1)).createEnemy(enemyDTO);
        }

        @Test
        @DisplayName("Should return bad request when tag group is invalid")
        void shouldReturnBadRequest_WhenTagGroupIsInvalid() throws Exception {
            CreateEnemyDTO enemyDTO = getValidCreateEnemyDTO()
                    .toBuilder()
                    .tagGroup("tag-group-with-more-than-ten-characters")
                    .build();

            mockMvc.perform(post(API_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(mapper.writeValueAsString(enemyDTO))
            ).andExpect(status().isBadRequest());

            verify(enemyFacade, never()).createEnemy(any());
        }
    }

    @Nested
    class searchEnemies {

        @Test
        @DisplayName("Should return ok when story id is valid")
        void shouldReturnOk_WhenStoryIdIsValid() throws Exception {
            mockMvc.perform(post(API_URL + "/{storyId}/all", storyId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{}")
            ).andExpect(status().isOk());

            verify(enemyFacade, times(1)).searchEnemies(
                    argThat(searchDTO ->
                            storyId.equals(searchDTO.storyId())
                    )
            );
        }

        @Test
        @DisplayName("Should return unprocessable entity when story id is invalid")
        void shouldReturnUnprocessableEntity_WhenStoryIdIsInvalid() throws Exception {
            mockMvc.perform(post(API_URL + "/{storyId}/all", "123456")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{}")
            ).andExpect(status().isUnprocessableContent());

            verify(enemyFacade, never()).searchEnemies(any());
        }
    }

    @Nested
    class getAllMinimalEnemyByStoryId {

        @Test
        @DisplayName("Should return ok when story id is valid")
        void shouldReturnOk_WhenStoryIdIsValid() throws Exception {
            mockMvc.perform(get(API_URL + "/{storyId}/all-minimal", storyId))
                    .andExpect(status().isOk());

            verify(enemyFacade, times(1))
                    .getAllMinimalEnemyByStoryId(storyId);
        }

        @Test
        @DisplayName("Should return unprocessable entity when story id is invalid")
        void shouldReturnUnprocessableEntity_WhenStoryIdIsInvalid() throws Exception {
            mockMvc.perform(get(API_URL + "/{storyId}/all-minimal", "123456"))
                    .andExpect(status().isUnprocessableContent());

            verify(enemyFacade, never())
                    .getAllMinimalEnemyByStoryId(any());
        }
    }

    @Nested
    class getEnemyById {

        @Test
        @DisplayName("Should return ok when enemy id is valid")
        void shouldReturnOk_WhenEnemyIdIsValid() throws Exception {
            mockMvc.perform(get(API_URL + "/{enemyId}", enemyId))
                    .andExpect(status().isOk());

            verify(enemyFacade, times(1)).getEnemyById(enemyId);
        }

        @Test
        @DisplayName("Should return unprocessable entity when enemy id is invalid")
        void shouldReturnUnprocessableEntity_WhenEnemyIdIsInvalid() throws Exception {
            mockMvc.perform(get(API_URL + "/{enemyId}", "123456"))
                    .andExpect(status().isUnprocessableContent());

            verify(enemyFacade, never()).getEnemyById(any());
        }
    }

    @Nested
    class updateEnemy {

        @Test
        @DisplayName("Should return ok when data is valid")
        void shouldReturnOk_WhenDataIsValid() throws Exception {
            CreateEnemyDTO enemyDTO = getValidCreateEnemyDTO();

            mockMvc.perform(put(API_URL + "/{enemyId}", enemyId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(mapper.writeValueAsString(enemyDTO))
            ).andExpect(status().isOk());

            verify(enemyFacade, times(1)).updateEnemy(
                    eq(enemyId),
                    argThat(updatedEnemy ->
                            enemyId.equals(updatedEnemy.id())
                    )
            );
        }

        @Test
        @DisplayName("Should return unprocessable entity when enemy id is invalid")
        void shouldReturnUnprocessableEntity_WhenEnemyIdIsInvalid() throws Exception {
            CreateEnemyDTO enemyDTO = getValidCreateEnemyDTO();

            mockMvc.perform(put(API_URL + "/{enemyId}", "123456")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(mapper.writeValueAsString(enemyDTO))
            ).andExpect(status().isUnprocessableContent());

            verify(enemyFacade, never()).updateEnemy(any(), any());
        }

        @Test
        @DisplayName("Should return bad request when tag group is invalid")
        void shouldReturnBadRequest_WhenTagGroupIsInvalid() throws Exception {
            CreateEnemyDTO enemyDTO = getValidCreateEnemyDTO()
                    .toBuilder()
                    .tagGroup("tag-group-with-more-than-ten-characters")
                    .build();

            mockMvc.perform(put(API_URL + "/{enemyId}", enemyId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(mapper.writeValueAsString(enemyDTO))
            ).andExpect(status().isBadRequest());

            verify(enemyFacade, never()).updateEnemy(any(), any());
        }
    }

    @Nested
    class deleteEnemy {

        @Test
        @DisplayName("Should return ok when enemy id is valid")
        void shouldReturnOk_WhenEnemyIdIsValid() throws Exception {
            mockMvc.perform(delete(API_URL + "/{enemyId}", enemyId))
                    .andExpect(status().isOk());

            verify(enemyFacade, times(1)).deleteEnemy(enemyId);
        }

        @Test
        @DisplayName("Should return unprocessable entity when enemy id is invalid")
        void shouldReturnUnprocessableEntity_WhenEnemyIdIsInvalid() throws Exception {
            mockMvc.perform(delete(API_URL + "/{enemyId}", "123456"))
                    .andExpect(status().isUnprocessableContent());

            verify(enemyFacade, never()).deleteEnemy(any());
        }
    }
}