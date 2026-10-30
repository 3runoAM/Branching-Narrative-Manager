package com.brunoam.branching_narrative_manager.attribute;

import com.brunoam.branching_narrative_manager.attribute.dto.AttributeDTO;
import com.brunoam.branching_narrative_manager.story.Story;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class AttributeMapperTest {

    private final AttributeMapper attributeMapper =
            Mappers.getMapper(AttributeMapper.class);

    private static final UUID ATTRIBUTE_ID =
            UUID.fromString("52bfe6cf-5fe9-44d9-b048-ae76f9ec4ade");

    private static final UUID STORY_ID =
            UUID.fromString("0ed0367f-8fd2-4163-a9aa-d8597f47f113");

    private AttributeDTO getValidAttributeDTO() {
        return AttributeDTO.builder()
                .attributeId(ATTRIBUTE_ID)
                .name("Strength")
                .maxValue(100L)
                .description("Character strength attribute")
                .prefix("")
                .storyId(STORY_ID)
                .build();
    }

    private Attribute getValidAttribute() {
        Story story = new Story();
        story.setId(STORY_ID);
        story.setTitle("Test Story");
        story.setPlot("Test story plot");

        Attribute attribute = new Attribute();
        attribute.setId(ATTRIBUTE_ID);
        attribute.setName("Strength");
        attribute.setMaxValue(100L);
        attribute.setDescription("Character strength attribute");
        attribute.setPrefix("");
        attribute.setStory(story);

        return attribute;
    }

    @Nested
    class ToEntity {

        @Test
        @DisplayName("Should map AttributeDTO to Attribute maintaining all fields")
        void shouldMapAttributeDTOToAttribute() {
            AttributeDTO attributeDTO = getValidAttributeDTO();

            Attribute attribute = attributeMapper.toEntity(attributeDTO);

            assertEquals(attributeDTO.attributeId(), attribute.getId());
            assertEquals(attributeDTO.name(), attribute.getName());
            assertEquals(attributeDTO.maxValue(), attribute.getMaxValue());
            assertEquals(attributeDTO.description(), attribute.getDescription());
            assertEquals(attributeDTO.prefix(), attribute.getPrefix());
            assertEquals(attributeDTO.storyId(), attribute.getStory().getId());
        }

        @Test
        @DisplayName("Should create a Story containing the DTO story ID")
        void shouldMapStoryIdToStory() {
            Attribute attribute =
                    attributeMapper.toEntity(getValidAttributeDTO());

            assertEquals(STORY_ID, attribute.getStory().getId());
        }

        @Test
        @DisplayName("Should return null when mapping a null AttributeDTO")
        void shouldReturnNullWhenAttributeDTOIsNull() {
            Attribute attribute = attributeMapper.toEntity((AttributeDTO) null);

            assertNull(attribute);
        }

        @Test
        @DisplayName("Should create an Attribute with a null Story ID when the DTO story ID is null")
        void shouldMapNullStoryId() {
            AttributeDTO attributeDTO = getValidAttributeDTO()
                    .toBuilder()
                    .storyId(null)
                    .build();

            Attribute attribute = attributeMapper.toEntity(attributeDTO);

            assertNull(attribute.getStory().getId());
        }
    }

    @Nested
    class ToDTO {

        @Test
        @DisplayName("Should map Attribute to AttributeDTO maintaining all fields")
        void shouldMapAttributeToAttributeDTO() {
            Attribute attribute = getValidAttribute();

            AttributeDTO attributeDTO = attributeMapper.toDTO(attribute);

            assertEquals(attribute.getId(), attributeDTO.attributeId());
            assertEquals(attribute.getName(), attributeDTO.name());
            assertEquals(attribute.getMaxValue(), attributeDTO.maxValue());
            assertEquals(attribute.getDescription(), attributeDTO.description());
            assertEquals(attribute.getPrefix(), attributeDTO.prefix());
            assertEquals(attribute.getStory().getId(), attributeDTO.storyId());
        }

        @Test
        @DisplayName("Should return null when mapping a null Attribute")
        void shouldReturnNullWhenAttributeIsNull() {
            AttributeDTO attributeDTO = attributeMapper.toDTO(null);

            assertNull(attributeDTO);
        }

        @Test
        @DisplayName("Should return null story ID when Attribute has no Story")
        void shouldReturnNullStoryIdWhenStoryIsNull() {
            Attribute attribute = getValidAttribute();
            attribute.setStory(null);

            AttributeDTO attributeDTO = attributeMapper.toDTO(attribute);

            assertNull(attributeDTO.storyId());
        }

        @Test
        @DisplayName("Should return null story ID when Story has no ID")
        void shouldReturnNullStoryIdWhenStoryIdIsNull() {
            Attribute attribute = getValidAttribute();
            attribute.getStory().setId(null);

            AttributeDTO attributeDTO = attributeMapper.toDTO(attribute);

            assertNull(attributeDTO.storyId());
        }
    }

    @Nested
    class StoryIdToStory {

        @Test
        @DisplayName("Should create a Story with the provided ID")
        void shouldCreateStoryWithProvidedId() {
            Story story = attributeMapper.storyIdToStory(STORY_ID);

            assertEquals(STORY_ID, story.getId());
        }

        @Test
        @DisplayName("Should create a Story with a null ID when the provided ID is null")
        void shouldCreateStoryWithNullId() {
            Story story = attributeMapper.storyIdToStory(null);

            assertNull(story.getId());
        }
    }
}