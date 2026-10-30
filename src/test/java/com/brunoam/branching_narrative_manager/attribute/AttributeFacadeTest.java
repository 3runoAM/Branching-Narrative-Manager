package com.brunoam.branching_narrative_manager.attribute;

import com.brunoam.branching_narrative_manager.attribute.dto.AttributeByStoryIdSearchDTO;
import com.brunoam.branching_narrative_manager.attribute.dto.AttributeDTO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class AttributeFacadeTest {

    @Mock
    private AttributeService attributeService;

    @InjectMocks
    private AttributeFacade attributeFacade;

    private final UUID storyId =
            UUID.fromString("0ed0367f-8fd2-4163-a9aa-d8597f47f113");

    private final UUID attributeId =
            UUID.fromString("52bfe6cf-5fe9-44d9-b048-ae76f9ec4ade");

    private AttributeDTO getValidAttributeDTO() {
        return AttributeDTO.builder()
                .name("Strength")
                .maxValue(100L)
                .description("Character strength attribute")
                .prefix("")
                .storyId(storyId)
                .build();
    }

    @Test
    @DisplayName("Should call AttributeService when creating an attribute")
    void createAttributeShouldCallServiceMethod() {
        AttributeDTO attributeDTO = getValidAttributeDTO();

        attributeFacade.createAttribute(attributeDTO);

        verify(attributeService, times(1)).create(attributeDTO);
    }

    @Test
    @DisplayName("Should call AttributeService when searching attributes by story")
    void searchAttributesShouldCallServiceMethod() {
        AttributeByStoryIdSearchDTO searchDTO =
                AttributeByStoryIdSearchDTO.builder()
                        .storyId(storyId)
                        .searchTerm("Strength")
                        .pageNumber(1)
                        .limit(10)
                        .build();

        attributeFacade.searchAttributes(searchDTO);

        verify(attributeService, times(1)).searchByStoryId(searchDTO);
    }

    @Test
    @DisplayName("Should call AttributeService when getting minimal attributes by story ID")
    void getAllMinimalAttributesByStoryIdShouldCallServiceMethod() {
        attributeFacade.getAllMinimalAttributesByStoryId(storyId);

        verify(attributeService, times(1))
                .getAllMinimalAttributesByStoryId(storyId);
    }

    @Test
    @DisplayName("Should call AttributeService when getting an attribute by ID")
    void getAttributeByIdShouldCallServiceMethod() {
        attributeFacade.getAttributeById(attributeId);

        verify(attributeService, times(1)).getById(attributeId);
    }

    @Test
    @DisplayName("Should call AttributeService when updating an attribute")
    void updateAttributeShouldCallServiceMethod() {
        AttributeDTO attributeDTO = getValidAttributeDTO();

        attributeFacade.updateAttribute(attributeId, attributeDTO);

        verify(attributeService, times(1))
                .update(attributeId, attributeDTO);
    }

    @Test
    @DisplayName("Should call AttributeService when deleting an attribute")
    void deleteAttributeShouldCallServiceMethod() {
        attributeFacade.deleteAttribute(attributeId);

        verify(attributeService, times(1)).delete(attributeId);
    }
}