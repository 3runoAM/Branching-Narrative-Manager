package com.brunoam.branching_narrative_manager.paragraph;


import com.brunoam.branching_narrative_manager.enemy.Enemy;
import com.brunoam.branching_narrative_manager.enemy.EnemyMapper;
import com.brunoam.branching_narrative_manager.enemy.dto.EnemyDTO;
import com.brunoam.branching_narrative_manager.item.ItemMapper;
import com.brunoam.branching_narrative_manager.paragraph.dto.FullParagraphDTO;
import com.brunoam.branching_narrative_manager.paragraph.dto.ParagraphDTO;
import com.brunoam.branching_narrative_manager.story.Story;
import org.mapstruct.*;

import java.util.List;
import java.util.UUID;

@Mapper(componentModel = "spring", uses = {ChoiceMapper.class, RequirementMapper.class, ItemMapper.class, EnemyMapper.class})
public interface ParagraphMapper {
    @Mapping(target = "storyId", source = "story.id")
    @Mapping(target = "enemiesIds", source = "enemies", qualifiedByName = "enemiesToIds")
    ParagraphDTO toDTO(Paragraph paragraph);

    @Mapping(target = "story", source = "storyId", qualifiedByName = "storyIdToStoryOnParagraph")
    @Mapping(target = "enemies", source = "enemiesIds", qualifiedByName = "enemyIdsToEnemies")
    Paragraph toEntity(ParagraphDTO paragraphDTO);

    @Mapping(target = "id", source = "paragraphId")
    @Mapping(target = "story", source = "paragraphDTO.storyId", qualifiedByName = "storyIdToStoryOnParagraph")
    @Mapping(target = "enemies", source = "paragraphDTO.enemiesIds", qualifiedByName = "enemyIdsToEnemies")
    Paragraph toEntity(UUID paragraphId, ParagraphDTO paragraphDTO);

    @Mapping(target = "storyId", source = "story.id")
    @Mapping(target = "enemiesIds", source = "enemies")
    FullParagraphDTO toFullParagraphDTO(Paragraph paragraph);

    @Named("storyIdToStoryOnParagraph")
    default Story storyIdToStory(UUID storyId) {
        Story story = new Story();
        story.setId(storyId);
        return story;
    }

    @Named("enemyIdsToEnemies")
    default List<Enemy> enemyIdsToEnemies(List<UUID> ids) {
        if (ids == null) return null;

        return ids.stream().map(id -> {
            Enemy enemy = new Enemy();
            enemy.setId(id);
            return enemy;
        }).toList();
    }

    @Named("enemiesToIds")
    default List<UUID> enemiesToIds(List<Enemy> enemies) {
        if (enemies == null) return null;
        return enemies.stream().map(Enemy::getId).toList();
    }

    @AfterMapping
    default void linkChoicesToParagraph(@MappingTarget Paragraph paragraph) {
        if (paragraph.getChoices() != null) {
            paragraph.getChoices().forEach(choice -> choice.setParagraph(paragraph));
        }
    }
}
