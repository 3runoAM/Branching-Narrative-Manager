package com.brunoam.branching_narrative_manager.paragraph;

import com.brunoam.branching_narrative_manager.item.ItemMapper;
import com.brunoam.branching_narrative_manager.paragraph.dto.ItemChoiceDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {ItemMapper.class})
interface ItemChoiceMapper {
    @Mapping(target = "item.id", source = "itemId")
    ItemChoice toEntity(ItemChoiceDTO dto);

    @Mapping(target = "itemId", source = "item.id")
    ItemChoiceDTO toDTO(ItemChoice entity);
}
