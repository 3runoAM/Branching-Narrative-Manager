package com.brunoam.text_game_engine.paragraph;


import com.brunoam.text_game_engine.paragraph.dto.ParagraphDTO;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = {ChoiceMapper.class})
interface ParagraphMapper {
    ParagraphDTO toDTO(Paragraph paragraph);

    Paragraph toEntity(ParagraphDTO paragraphDTO);
}
