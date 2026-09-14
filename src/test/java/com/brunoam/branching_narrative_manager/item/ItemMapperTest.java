package com.brunoam.branching_narrative_manager.item;

import com.brunoam.branching_narrative_manager.item.dto.ItemDTO;
import com.brunoam.branching_narrative_manager.story.Story;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public class ItemMapperTest {

    private final ItemMapper itemMapper = Mappers.getMapper(ItemMapper.class);

    private ItemDTO getValidItemDTO() {
        return ItemDTO.builder()
                .name("Golden Key")
                .description("A really shiny key, made of pure gold")
                .prefix("")
                .decimalPlaces(0)
                .tagGroup("key")
                .storyId(UUID.fromString("2c689f48-711f-49f8-bc24-f6a5490c3879"))
                .build();
    }

    private Item getValidItem() {
        var item = new Item();
        item.setId(UUID.fromString("0ed0367f-8fd2-4163-a9aa-d8597f47f113"));
        item.setName("Golden Key");
        item.setDescription("A really shiny key, made of pure gold");
        item.setPrefix("");
        item.setDecimalPlaces(0);
        item.setTagGroup("key");

        Story story = new Story();
        story.setId(UUID.fromString("2c689f48-711f-49f8-bc24-f6a5490c3879"));
        story.setTitle("Test Story");
        story.setPlot("This is a test plot for the story");

        item.setStory(story);

        return item;
    }

    @Nested
    class toEntity {
        @Test
        @DisplayName("Should map ItemDTO to Item maintaining the same information")
        void shouldMapItemDTOToItemMaintainingTheSameInformation() {
            ItemDTO itemDTO = getValidItemDTO();

            Item item = itemMapper.toEntity(itemDTO);

            assertEquals(itemDTO.name(), item.getName());
            assertEquals(itemDTO.description(), item.getDescription());
            assertEquals(itemDTO.prefix(), item.getPrefix());
            assertEquals(itemDTO.decimalPlaces(), item.getDecimalPlaces());
            assertEquals(itemDTO.tagGroup(), item.getTagGroup());
            assertEquals(itemDTO.storyId(), item.getStory().getId());
        }

        @Test
        @DisplayName("Should map ItemDTO to Item maintaining the same information and setting the id")
        void shouldMapItemDTOToItemMaintainingTheSameInformationAndSettingTheId() {
            ItemDTO itemDTO = getValidItemDTO();
            UUID itemId = UUID.fromString("0ed0367f-8fd2-4163-a9aa-d8597f47f113");

            Item item = itemMapper.toEntity(itemId, itemDTO);

            assertEquals(itemId, item.getId());
            assertEquals(itemDTO.name(), item.getName());
            assertEquals(itemDTO.description(), item.getDescription());
            assertEquals(itemDTO.prefix(), item.getPrefix());
            assertEquals(itemDTO.decimalPlaces(), item.getDecimalPlaces());
            assertEquals(itemDTO.tagGroup(), item.getTagGroup());
            assertEquals(itemDTO.storyId(), item.getStory().getId());
        }

        @Test
        @DisplayName("Should return null when mapping a null ItemDTO to Item")
        void shouldReturnNullWhenMappingANullItemToItemDTO() {
            Item item = itemMapper.toEntity((ItemDTO) null);

            assertNull(item);
        }

        @Test
        @DisplayName("Should return null when mapping a null ItemDTO and null UUID to Item")
        void shouldReturnNullWhenMappingANullItemDTOAndNullUUIDToItem() {
            Item item = itemMapper.toEntity(null, null);

            assertNull(item);
        }
    }

    @Nested
    class toDTO {
        @Test
        @DisplayName("Should map Item to ItemDTO maintaining the same information")
        void shouldMapItemToItemDTOMaintainingTheSameInformation() {
            Item item = getValidItem();

            ItemDTO itemDTO = itemMapper.toDTO(item);

            assertEquals(item.getName(), itemDTO.name());
            assertEquals(item.getDescription(), itemDTO.description());
            assertEquals(item.getPrefix(), itemDTO.prefix());
            assertEquals(item.getDecimalPlaces(), itemDTO.decimalPlaces());
            assertEquals(item.getTagGroup(), itemDTO.tagGroup());
            assertEquals(item.getStory().getId(), itemDTO.storyId());
        }

        @Test
        @DisplayName("Should return null when mapping a null Item to ItemDTO")
        void shouldReturnNullWhenMappingANullItemToItemDTO() {
            ItemDTO itemDTO = itemMapper.toDTO(null);

            assertNull(itemDTO);
        }

        @Test
        @DisplayName("Should return id null when mapping a null story to ItemDTO")
        void shouldReturnIdNullWhenMappingANullStoryToItemDTO() {
            Item item = getValidItem();
            item.setStory(null);
            ItemDTO itemDTO = itemMapper.toDTO(item);

            assertNull(itemDTO.storyId());
        }

        @Test
        @DisplayName("Should return id null when mapping a story with null id to ItemDTO")
        void shouldReturnIdNullWhenMappingAStoryWithNullIdToItemDTO() {
            Item item = getValidItem();
            item.getStory().setId(null);
            ItemDTO itemDTO = itemMapper.toDTO(item);

            assertNull(itemDTO.storyId());
        }
    }
}
