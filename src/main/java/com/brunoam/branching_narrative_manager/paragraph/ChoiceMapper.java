package com.brunoam.branching_narrative_manager.paragraph;

import com.brunoam.branching_narrative_manager.paragraph.dto.ChoiceDTO;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = {RequirementMapper.class, ItemChoiceMapper.class})
public interface ChoiceMapper {
    ChoiceDTO toDTO(Choice choice);

    Choice toEntity(ChoiceDTO choiceDTO);
}
