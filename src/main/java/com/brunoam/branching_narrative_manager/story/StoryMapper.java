package com.brunoam.branching_narrative_manager.story;


import com.brunoam.branching_narrative_manager.story.dto.CreateStoryDTO;
import com.brunoam.branching_narrative_manager.story.dto.MinimalStoryDTO;
import com.brunoam.branching_narrative_manager.paragraph.ChoiceMapper;
import com.brunoam.branching_narrative_manager.story.dto.StoryDashboardDTO;
import com.brunoam.branching_narrative_manager.story.dto.UpdateStoryDTO;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface StoryMapper {

    Story toEntity(CreateStoryDTO storyDTO);

    Story toEntity(UpdateStoryDTO storyDTO);

    MinimalStoryDTO toMinimalStoryDTO(Story story);

    StoryDashboardDTO toStoryDashboardDTO(Story story, Integer paragraphCount, Integer orphanChoicesCount, Integer itemCount, Integer attributeCount, Integer enemyCount);

}
