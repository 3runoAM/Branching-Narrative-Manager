package com.brunoam.text_game_engine.Story;


import com.brunoam.text_game_engine.Story.DTO.CreateStoryDTO;
import com.brunoam.text_game_engine.Story.DTO.MinimalStoryDTO;
import com.brunoam.text_game_engine.paragraph.ChoiceMapper;
import org.mapstruct.Mapper;

@Mapper(componentModel = "Spring", uses = {ChoiceMapper.class})
public interface StoryMapper {

    Story toEntity(CreateStoryDTO storyDTO);

    MinimalStoryDTO toMinimalStoryDTO(Story story);

}
