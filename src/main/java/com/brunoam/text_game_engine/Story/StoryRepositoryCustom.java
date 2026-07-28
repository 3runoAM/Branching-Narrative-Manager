package com.brunoam.text_game_engine.story;

import com.brunoam.text_game_engine.compartilhado.dto.PageableResultDTO;
import com.brunoam.text_game_engine.story.dto.MinimalStoryDTO;

import java.util.List;

interface StoryRepositoryCustom {
    PageableResultDTO<List<MinimalStoryDTO>> searchStories(String busca, Integer pagina, Integer limite);
}
