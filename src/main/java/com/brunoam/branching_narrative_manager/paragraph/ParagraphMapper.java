package com.brunoam.branching_narrative_manager.paragraph;


import com.brunoam.branching_narrative_manager.enemy.EnemyMapper;
import com.brunoam.branching_narrative_manager.item.ItemMapper;
import com.brunoam.branching_narrative_manager.paragraph.dto.FullParagraphDTO;
import com.brunoam.branching_narrative_manager.paragraph.dto.ParagraphDTO;
import com.brunoam.branching_narrative_manager.story.Story;
import org.mapstruct.*;

import java.util.UUID;

@Mapper(componentModel = "spring", uses = {ChoiceMapper.class, RequirementMapper.class, ItemMapper.class, EnemyMapper.class})
interface ParagraphMapper {
    @Mapping(target = "storyId", source = "story.id")
    ParagraphDTO toDTO(Paragraph paragraph);

    @Mapping(target = "story", source = "storyId", qualifiedByName = "storyIdToStoryOnParagraph")
    Paragraph toEntity(ParagraphDTO paragraphDTO);

    @Mapping(target = "id", source = "paragraphId")
    @Mapping(target = "story", source = "paragraphDTO.storyId", qualifiedByName = "storyIdToStoryOnParagraph")
    Paragraph toEntity(UUID paragraphId, ParagraphDTO paragraphDTO);

    @Mapping(target = "storyId", source = "story.id")
    FullParagraphDTO toFullParagraphDTO(Paragraph paragraph);

    @Named("storyIdToStoryOnParagraph")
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
