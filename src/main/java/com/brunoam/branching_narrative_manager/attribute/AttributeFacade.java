package com.brunoam.branching_narrative_manager.attribute;

import com.brunoam.branching_narrative_manager.attribute.dto.AttributeByStoryIdSearchDTO;
import com.brunoam.branching_narrative_manager.attribute.dto.AttributeDTO;
import com.brunoam.branching_narrative_manager.attribute.dto.MinimalAttributeSelectDTO;
import com.brunoam.branching_narrative_manager.attribute.dto.ParagraphsByAttributeIdSearchDTO;
import com.brunoam.branching_narrative_manager.paragraph.dto.MinimalParagraphDTO;
import com.brunoam.branching_narrative_manager.shared.dto.PageableResultDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class AttributeFacade {
    private final AttributeService attributeService;

    public void createAttribute(AttributeDTO attributeDTO) {
        attributeService.create(attributeDTO);
    }

    public PageableResultDTO<List<AttributeDTO>> searchAttributes(AttributeByStoryIdSearchDTO searchDTO) {
        return attributeService.searchByStoryId(searchDTO);
    }

    public List<MinimalAttributeSelectDTO> getAllMinimalAttributesByStoryId(UUID storyId) {
        return attributeService.getAllMinimalAttributesByStoryId(storyId);
    }

    public AttributeDTO getAttributeById(UUID attributeId) {
        return attributeService.getById(attributeId);
    }

    public void updateAttribute(UUID attributeId, @Valid AttributeDTO attributeDTO) {
        attributeService.update(attributeId, attributeDTO);
    }

    public void deleteAttribute(UUID attributeId) {
        attributeService.delete(attributeId);
    }

    public PageableResultDTO<List<MinimalParagraphDTO>> findParagraphsByAttributeId(ParagraphsByAttributeIdSearchDTO searchDTO) {
        return attributeService.findParagraphsByAttributeId(searchDTO);
    }
}
