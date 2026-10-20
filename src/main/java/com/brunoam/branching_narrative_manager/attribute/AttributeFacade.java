package com.brunoam.branching_narrative_manager.attribute;

import com.brunoam.branching_narrative_manager.attribute.dto.AttributeDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class AttributeFacade {
    private final AttributeService attributeService;

    public void createAttribute(AttributeDTO attributeDTO) {
        attributeService.create(attributeDTO);
    }

    public AttributeDTO getAttributeById(UUID attributeId) {
        return attributeService.getById(attributeId);
    }

    public void deleteAttribute(UUID attributeId) {
        attributeService.delete(attributeId);
    }
}
