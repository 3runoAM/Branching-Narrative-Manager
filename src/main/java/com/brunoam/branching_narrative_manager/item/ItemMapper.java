package com.brunoam.branching_narrative_manager.item;

import com.brunoam.branching_narrative_manager.item.dto.ItemDTO;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ItemMapper {

    ItemDTO toDTO(Item item);

    Item toEntity(ItemDTO itemDTO);
}
