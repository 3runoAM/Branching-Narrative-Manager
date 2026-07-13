package com.brunoam.text_game_engine.paragraph;

import com.brunoam.text_game_engine.paragraph.dto.ChoiceDTO;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ChoiceMapper {
    ChoiceDTO toDTO(Choice choice);

    Choice toEntity(ChoiceDTO choiceDTO);
}
