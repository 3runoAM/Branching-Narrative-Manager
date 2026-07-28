package com.brunoam.text_game_engine.story;

import com.brunoam.text_game_engine.compartilhado.dto.PageableResultDTO;
import com.brunoam.text_game_engine.story.dto.CreateStoryDTO;
import com.brunoam.text_game_engine.story.dto.MinimalStoryDTO;
import com.brunoam.text_game_engine.story.dto.StoryDashboardDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
class StoryService {

    private final StoryRepository storyRepository;

    private final StoryMapper storyMapper;

    public void createStory(CreateStoryDTO storyDTO) {
        log.info("Creating story with name: {}", storyDTO.title());
        Optional.of(storyDTO)
            .map(story -> {
                var storyEntity = storyMapper.toEntity(storyDTO);
                existsByIdAndTitle(null, storyEntity);
                storyRepository.save(storyEntity);
                return storyEntity;
            }).orElseThrow(() -> {
                throw new IllegalArgumentException("Invalid story data");
            });
    }

    public List<MinimalStoryDTO> getStories() {
        log.info("Retrieving all stories from the database");
        return storyRepository.findAllByOrderByTitleAsc().stream()
                .map(storyMapper::toMinimalStoryDTO)
                .toList();
    }

   public StoryDashboardDTO getStory(UUID storyId) {
        return Optional.ofNullable(storyId).map(id -> {
            Story story = storyRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Story not found with id: " + id));
            Integer paragraphCount = storyRepository.countParagraphsFromStoryById(id).intValue();
            Integer orphanChoicesCount = storyRepository.countOrphanChoicesByStoryId(id).intValue();
            return storyMapper.toStoryDashboardDTO(story, paragraphCount, orphanChoicesCount);
        }).orElseThrow(() -> {
            throw new IllegalArgumentException("Story ID cannot be null");
        });
   }

    private void existsByIdAndTitle(UUID storyId, Story story) {
        storyRepository.getByIdAndTitle(storyId, story.getTitle())
            .ifPresent(existingStory -> {
                if (!Objects.equals(existingStory.getId(), storyId)){
                    throw new IllegalArgumentException("A story with this title already exists");
                }
            });
    }

    public PageableResultDTO<List<MinimalStoryDTO>> search(String searchTerm, Integer pageNumber, Integer limit) {
        return storyRepository.searchStories(searchTerm, pageNumber, limit);
    }
}
