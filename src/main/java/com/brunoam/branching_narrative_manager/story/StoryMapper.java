package com.brunoam.branching_narrative_manager.story;


import com.brunoam.branching_narrative_manager.story.dto.CreateStoryDTO;
import com.brunoam.branching_narrative_manager.story.dto.MinimalStoryDTO;
import com.brunoam.branching_narrative_manager.paragraph.ChoiceMapper;
import com.brunoam.branching_narrative_manager.story.dto.StoryDashboardDTO;
import org.mapstruct.Mapper;

@Mapper(componentModel = "Spring", uses = {ChoiceMapper.class})
public interface StoryMapper {

    Story toEntity(CreateStoryDTO storyDTO);

    MinimalStoryDTO toMinimalStoryDTO(Story story);

    StoryDashboardDTO toStoryDashboardDTO(Story story, Integer paragraphCount, Integer orphanChoicesCount);

}
