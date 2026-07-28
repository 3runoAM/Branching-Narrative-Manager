package com.brunoam.text_game_engine.story;


import com.brunoam.text_game_engine.story.dto.CreateStoryDTO;
import com.brunoam.text_game_engine.story.dto.MinimalStoryDTO;
import com.brunoam.text_game_engine.paragraph.ChoiceMapper;
import com.brunoam.text_game_engine.story.dto.StoryDashboardDTO;
import org.mapstruct.Mapper;

@Mapper(componentModel = "Spring", uses = {ChoiceMapper.class})
public interface StoryMapper {

    Story toEntity(CreateStoryDTO storyDTO);

    MinimalStoryDTO toMinimalStoryDTO(Story story);

    StoryDashboardDTO toStoryDashboardDTO(Story story, Integer paragraphCount, Integer orphanChoicesCount);

}
