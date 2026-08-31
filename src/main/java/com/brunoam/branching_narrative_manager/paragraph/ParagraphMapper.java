package com.brunoam.branching_narrative_manager.paragraph;


import com.brunoam.branching_narrative_manager.paragraph.dto.ParagraphDTO;
import com.brunoam.branching_narrative_manager.story.Story;
import org.mapstruct.*;

import java.util.UUID;

@Mapper(componentModel = "spring", uses = {ChoiceMapper.class})
interface ParagraphMapper {
    ParagraphDTO toDTO(Paragraph paragraph);

    @Mapping(target = "story", source = "storyId", qualifiedByName = "storyIdToStory")
    Paragraph toEntity(ParagraphDTO paragraphDTO);

    @Named("storyIdToStory")
    default Story storyIdToStory(UUID storyId) {
        Story story = new Story();
        story.setId(storyId);
        return story;
    }

    @AfterMapping
    default void linkChoicesToParagraph(@MappingTarget Paragraph paragraph) {
        if (paragraph.getChoices() != null) {
            paragraph.getChoices().forEach(choice -> choice.setParagraph(paragraph));
        }
    }
}
