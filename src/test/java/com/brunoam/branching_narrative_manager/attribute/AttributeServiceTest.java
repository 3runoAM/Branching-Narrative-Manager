package com.brunoam.branching_narrative_manager.attribute;

import com.brunoam.branching_narrative_manager.attribute.dto.AttributeByStoryIdSearchDTO;
import com.brunoam.branching_narrative_manager.attribute.dto.AttributeDTO;
import com.brunoam.branching_narrative_manager.attribute.dto.MinimalAttributeSelectDTO;
import com.brunoam.branching_narrative_manager.security.SecurityUtils;
import com.brunoam.branching_narrative_manager.shared.dto.PageableResultDTO;
import com.brunoam.branching_narrative_manager.story.Story;
import com.brunoam.branching_narrative_manager.user.UserRepository;
import com.brunoam.branching_narrative_manager.user.Users;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AttributeServiceTest {

    @Mock
    private AttributeRepository attributeRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private AttributeMapper attributeMapper;

    @InjectMocks
    private AttributeService attributeService;

    private static final UUID USER_ID =
            UUID.fromString("6120665c-9aee-431a-9818-d9c361633747");

    private static final UUID STORY_ID =
            UUID.fromString("0ed0367f-8fd2-4163-a9aa-d8597f47f113");

    private static final UUID ATTRIBUTE_ID =
            UUID.fromString("52bfe6cf-5fe9-44d9-b048-ae76f9ec4ade");

    private AttributeDTO getValidAttributeDTO() {
        return AttributeDTO.builder()
                .attributeId(ATTRIBUTE_ID)
                .name("Strength")
                .maxValue(100L)
                .description("Character strength")
                .prefix("")
                .storyId(STORY_ID)
                .build();
    }

    private Attribute getValidAttribute() {
        Users user = new Users();
        user.setId(USER_ID);
        user.setEmail("user@email.com");
        user.setPassword("password123456");

        Story story = new Story();
        story.setId(STORY_ID);

        Attribute attribute = new Attribute();
        attribute.setId(ATTRIBUTE_ID);
        attribute.setName("Strength");
        attribute.setMaxValue(100L);
        attribute.setDescription("Character strength");
        attribute.setPrefix("");
        attribute.setStory(story);
        attribute.setUser(user);

        return attribute;
    }

    @Nested
    class Create {

        @Test
        @DisplayName("Should create an attribute when a valid DTO is provided")
        void shouldCreateAttributeWhenValidDTOIsProvided() {
            AttributeDTO attributeDTO = getValidAttributeDTO();
            Attribute attribute = getValidAttribute();
            Users user = attribute.getUser();

            try (MockedStatic<SecurityUtils> securityUtils =
                         mockStatic(SecurityUtils.class)) {

                securityUtils.when(SecurityUtils::getCurrentUserId)
                        .thenReturn(USER_ID);

                when(attributeMapper.toEntity(any(AttributeDTO.class)))
                        .thenReturn(attribute);
                when(userRepository.getReferenceById(USER_ID))
                        .thenReturn(user);
                when(attributeRepository.save(attribute))
                        .thenReturn(attribute);

                attributeService.create(attributeDTO);

                ArgumentCaptor<AttributeDTO> dtoCaptor =
                        ArgumentCaptor.forClass(AttributeDTO.class);

                verify(attributeMapper).toEntity(dtoCaptor.capture());
                verify(userRepository).getReferenceById(USER_ID);
                verify(attributeRepository).save(attribute);

                assertEquals(attributeDTO.name(), dtoCaptor.getValue().name());
                assertEquals(attributeDTO.description(), dtoCaptor.getValue().description());
                assertEquals(USER_ID, attribute.getUser().getId());
            }
        }

        @Test
        @DisplayName("Should remove unsafe HTML from the description")
        void shouldSanitizeAttributeDescription() {
            AttributeDTO attributeDTO = getValidAttributeDTO()
                    .toBuilder()
                    .description("<p>Safe description</p><script>alert('xss')</script>")
                    .build();

            Attribute attribute = getValidAttribute();

            try (MockedStatic<SecurityUtils> securityUtils =
                         mockStatic(SecurityUtils.class)) {

                securityUtils.when(SecurityUtils::getCurrentUserId)
                        .thenReturn(USER_ID);

                when(attributeMapper.toEntity(any(AttributeDTO.class)))
                        .thenReturn(attribute);
                when(userRepository.getReferenceById(USER_ID))
                        .thenReturn(attribute.getUser());
                when(attributeRepository.save(attribute))
                        .thenReturn(attribute);

                attributeService.create(attributeDTO);

                ArgumentCaptor<AttributeDTO> dtoCaptor =
                        ArgumentCaptor.forClass(AttributeDTO.class);

                verify(attributeMapper).toEntity(dtoCaptor.capture());

                String sanitizedDescription =
                        dtoCaptor.getValue().description();

                assertEquals("<p>Safe description</p>", sanitizedDescription);
            }
        }

        @Test
        @DisplayName("Should throw an exception when the DTO is null")
        void shouldThrowExceptionWhenDTOIsNull() {
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> attributeService.create(null)
            );

            assertEquals("AttributeDTO cannot be null", exception.getMessage());
            verify(attributeMapper, never()).toEntity(any(AttributeDTO.class));
            verify(attributeRepository, never()).save(any(Attribute.class));
        }
    }

    @Nested
    class GetById {

        @Test
        @DisplayName("Should return an attribute when the ID exists for the current user")
        void shouldReturnAttributeWhenIdExists() {
            Attribute attribute = getValidAttribute();
            AttributeDTO expectedDTO = getValidAttributeDTO();

            try (MockedStatic<SecurityUtils> securityUtils =
                         mockStatic(SecurityUtils.class)) {

                securityUtils.when(SecurityUtils::getCurrentUserId)
                        .thenReturn(USER_ID);

                when(attributeRepository.findByIdAndUserId(ATTRIBUTE_ID, USER_ID))
                        .thenReturn(Optional.of(attribute));
                when(attributeMapper.toDTO(attribute))
                        .thenReturn(expectedDTO);

                AttributeDTO result = attributeService.getById(ATTRIBUTE_ID);

                assertEquals(expectedDTO, result);
                verify(attributeRepository)
                        .findByIdAndUserId(ATTRIBUTE_ID, USER_ID);
                verify(attributeMapper).toDTO(attribute);
            }
        }

        @Test
        @DisplayName("Should throw an exception when the ID is null")
        void shouldThrowExceptionWhenIdIsNull() {
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> attributeService.getById(null)
            );

            assertEquals("AttributeId cannot be null", exception.getMessage());
            verify(attributeRepository, never())
                    .findByIdAndUserId(any(UUID.class), any(UUID.class));
        }

        @Test
        @DisplayName("Should throw an exception when the attribute does not exist")
        void shouldThrowExceptionWhenAttributeDoesNotExist() {
            try (MockedStatic<SecurityUtils> securityUtils =
                         mockStatic(SecurityUtils.class)) {

                securityUtils.when(SecurityUtils::getCurrentUserId)
                        .thenReturn(USER_ID);

                when(attributeRepository.findByIdAndUserId(ATTRIBUTE_ID, USER_ID))
                        .thenReturn(Optional.empty());

                IllegalArgumentException exception = assertThrows(
                        IllegalArgumentException.class,
                        () -> attributeService.getById(ATTRIBUTE_ID)
                );

                assertEquals(
                        "Attribute with ID " + ATTRIBUTE_ID
                                + " does not exist for the current user",
                        exception.getMessage()
                );

                verify(attributeMapper, never()).toDTO(any(Attribute.class));
            }
        }
    }

    @Nested
    class GetAllMinimalAttributesByStoryId {

        @Test
        @DisplayName("Should return minimal attributes belonging to the story")
        void shouldReturnMinimalAttributesByStoryId() {
            List<MinimalAttributeSelectDTO> expectedAttributes = List.of(
                    new MinimalAttributeSelectDTO(ATTRIBUTE_ID, "Strength")
            );

            try (MockedStatic<SecurityUtils> securityUtils =
                         mockStatic(SecurityUtils.class)) {

                securityUtils.when(SecurityUtils::getCurrentUserId)
                        .thenReturn(USER_ID);

                when(attributeRepository
                        .findAllMinimalAttributesByStoryIdAndUsersId(STORY_ID, USER_ID))
                        .thenReturn(expectedAttributes);

                List<MinimalAttributeSelectDTO> result =
                        attributeService.getAllMinimalAttributesByStoryId(STORY_ID);

                assertEquals(expectedAttributes, result);
                verify(attributeRepository)
                        .findAllMinimalAttributesByStoryIdAndUsersId(STORY_ID, USER_ID);
            }
        }
    }

    @Nested
    class SearchByStoryId {

        @Test
        @DisplayName("Should search attributes using the correct parameters")
        void shouldSearchAttributesByStoryId() {
            AttributeByStoryIdSearchDTO searchDTO =
                    AttributeByStoryIdSearchDTO.builder()
                            .storyId(STORY_ID)
                            .searchTerm("Strength")
                            .pageNumber(1)
                            .limit(10)
                            .build();

            PageableResultDTO<List<AttributeDTO>> expectedResult =
                    new PageableResultDTO<>(
                            List.of(getValidAttributeDTO()),
                            1L,
                            1,
                            10
                    );

            try (MockedStatic<SecurityUtils> securityUtils =
                         mockStatic(SecurityUtils.class)) {

                securityUtils.when(SecurityUtils::getCurrentUserId)
                        .thenReturn(USER_ID);

                when(attributeRepository.findAttributesByStoryIdAndUserId(
                        STORY_ID,
                        "Strength",
                        1,
                        10,
                        USER_ID
                )).thenReturn(expectedResult);

                PageableResultDTO<List<AttributeDTO>> result =
                        attributeService.searchByStoryId(searchDTO);

                assertEquals(expectedResult, result);
                verify(attributeRepository).findAttributesByStoryIdAndUserId(
                        STORY_ID,
                        "Strength",
                        1,
                        10,
                        USER_ID
                );
            }
        }
    }

    @Nested
    class Update {

        @Test
        @DisplayName("Should update an existing attribute")
        void shouldUpdateExistingAttribute() {
            AttributeDTO attributeDTO = getValidAttributeDTO();
            Attribute existingAttribute = getValidAttribute();
            Users user = existingAttribute.getUser();

            try (MockedStatic<SecurityUtils> securityUtils =
                         mockStatic(SecurityUtils.class)) {

                securityUtils.when(SecurityUtils::getCurrentUserId)
                        .thenReturn(USER_ID);

                when(attributeRepository.findByIdAndUserId(ATTRIBUTE_ID, USER_ID))
                        .thenReturn(Optional.of(existingAttribute));
                when(attributeMapper.toEntity(attributeDTO))
                        .thenReturn(existingAttribute);
                when(userRepository.getReferenceById(USER_ID))
                        .thenReturn(user);
                when(attributeRepository.save(existingAttribute))
                        .thenReturn(existingAttribute);

                attributeService.update(ATTRIBUTE_ID, attributeDTO);

                verify(attributeRepository)
                        .findByIdAndUserId(ATTRIBUTE_ID, USER_ID);
                verify(attributeMapper).toEntity(attributeDTO);
                verify(userRepository).getReferenceById(USER_ID);
                verify(attributeRepository).save(existingAttribute);
            }
        }

        @Test
        @DisplayName("Should throw an exception when updating with a null ID")
        void shouldThrowExceptionWhenUpdatingWithNullId() {
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> attributeService.update(null, getValidAttributeDTO())
            );

            assertEquals("AttributeId cannot be null", exception.getMessage());
            verify(attributeRepository, never()).save(any(Attribute.class));
        }

        @Test
        @DisplayName("Should throw an exception when updating a nonexistent attribute")
        void shouldThrowExceptionWhenUpdatingNonexistentAttribute() {
            try (MockedStatic<SecurityUtils> securityUtils =
                         mockStatic(SecurityUtils.class)) {

                securityUtils.when(SecurityUtils::getCurrentUserId)
                        .thenReturn(USER_ID);

                when(attributeRepository.findByIdAndUserId(ATTRIBUTE_ID, USER_ID))
                        .thenReturn(Optional.empty());

                IllegalArgumentException exception = assertThrows(
                        IllegalArgumentException.class,
                        () -> attributeService.update(
                                ATTRIBUTE_ID,
                                getValidAttributeDTO()
                        )
                );

                assertEquals(
                        "Attribute with ID " + ATTRIBUTE_ID
                                + " does not exist for the current user",
                        exception.getMessage()
                );

                verify(attributeRepository, never())
                        .save(any(Attribute.class));
            }
        }
    }

    @Nested
    class Delete {

        @Test
        @DisplayName("Should delete an existing attribute")
        void shouldDeleteExistingAttribute() {
            Attribute attribute = getValidAttribute();

            try (MockedStatic<SecurityUtils> securityUtils =
                         mockStatic(SecurityUtils.class)) {

                securityUtils.when(SecurityUtils::getCurrentUserId)
                        .thenReturn(USER_ID);

                when(attributeRepository.findByIdAndUserId(ATTRIBUTE_ID, USER_ID))
                        .thenReturn(Optional.of(attribute));

                attributeService.delete(ATTRIBUTE_ID);

                verify(attributeRepository)
                        .findByIdAndUserId(ATTRIBUTE_ID, USER_ID);
                verify(attributeRepository).deleteById(ATTRIBUTE_ID);
            }
        }

        @Test
        @DisplayName("Should throw an exception when deleting a nonexistent attribute")
        void shouldThrowExceptionWhenDeletingNonexistentAttribute() {
            try (MockedStatic<SecurityUtils> securityUtils =
                         mockStatic(SecurityUtils.class)) {

                securityUtils.when(SecurityUtils::getCurrentUserId)
                        .thenReturn(USER_ID);

                when(attributeRepository.findByIdAndUserId(ATTRIBUTE_ID, USER_ID))
                        .thenReturn(Optional.empty());

                IllegalArgumentException exception = assertThrows(
                        IllegalArgumentException.class,
                        () -> attributeService.delete(ATTRIBUTE_ID)
                );

                assertEquals(
                        "Attribute with ID " + ATTRIBUTE_ID
                                + " does not exist for the current user",
                        exception.getMessage()
                );

                verify(attributeRepository, never())
                        .deleteById(any(UUID.class));
            }
        }

        @Test
        @DisplayName("Should throw an exception when deleting with a null ID")
        void shouldThrowExceptionWhenDeletingWithNullId() {
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> attributeService.delete(null)
            );

            assertEquals("AttributeId cannot be null", exception.getMessage());
            verify(attributeRepository, never())
                    .deleteById(any(UUID.class));
        }
    }
}