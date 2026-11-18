package com.brunoam.branching_narrative_manager.enemy;

import com.brunoam.branching_narrative_manager.attribute.Attribute;
import com.brunoam.branching_narrative_manager.attribute.AttributeMapper;
import com.brunoam.branching_narrative_manager.enemy.dto.CreateEnemyDTO;
import com.brunoam.branching_narrative_manager.enemy.dto.EnemyDTO;
import com.brunoam.branching_narrative_manager.story.Story;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Mapper(componentModel = "spring", uses = {AttributeMapper.class})
public interface EnemyMapper {

    @Mapping(target = "story", source = "storyId", qualifiedByName = "storyIdToStoryOnEnemy")
    Enemy toEntity(EnemyDTO enemyDTO);

    @Mapping(target = "story", source = "storyId", qualifiedByName = "storyIdToStoryOnEnemy")
    @Mapping(target = "attributes", source = "attributes", qualifiedByName = "attributeIdsToAttributes")
    Enemy toEntity(CreateEnemyDTO enemyDTO);

    @Mapping(target = "storyId", source = "story.id")
    EnemyDTO toDTO(Enemy enemy);

    List<EnemyDTO> toDTOList(List<Enemy> enemies);

    @Named("attributeIdsToAttributes")
    default List<Attribute> attributeIdsToAttributes(List<UUID> ids) {
        if (ids == null) {
            return new ArrayList<>();
        }
        return ids.stream()
                .map(id -> {
                    Attribute attribute = new Attribute();
                    attribute.setId(id);
                    return attribute;
                })
                .toList();
    }

    @Named("storyIdToStoryOnEnemy")
    default Story storyIdToStory(UUID storyId) {
        Story story = new Story();
        story.setId(storyId);
        return story;
    }
}