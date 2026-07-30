package com.brunoam.branching_narrative_manager.paragraph;


import com.brunoam.branching_narrative_manager.paragraph.dto.ParagraphDTO;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = {ChoiceMapper.class})
interface ParagraphMapper {
    ParagraphDTO toDTO(Paragraph paragraph);

    Paragraph toEntity(ParagraphDTO paragraphDTO);
}
