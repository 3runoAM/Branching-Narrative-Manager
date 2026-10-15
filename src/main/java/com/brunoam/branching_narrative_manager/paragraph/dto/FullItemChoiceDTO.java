package com.brunoam.branching_narrative_manager.paragraph.dto;

import com.brunoam.branching_narrative_manager.item.dto.ItemDTO;

public record FullItemChoiceDTO(
        ItemDTO item,
        Long quantityGiven
) {
}
