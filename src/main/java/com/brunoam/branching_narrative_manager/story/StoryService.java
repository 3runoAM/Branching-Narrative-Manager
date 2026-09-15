package com.brunoam.branching_narrative_manager.story;

import com.brunoam.branching_narrative_manager.item.ItemFacade;
import com.brunoam.branching_narrative_manager.shared.dto.PageableResultDTO;
import com.brunoam.branching_narrative_manager.story.dto.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.jsoup.safety.Safelist;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
class StoryService {

    private final StoryRepository storyRepository;

    private final ItemFacade itemFacade;

    private final StoryMapper storyMapper;

    public void createStory(CreateStoryDTO storyDTO) {
        Optional.ofNullable(storyDTO)
            .map(story -> {
                story.toBuilder().plot(cleanPlot(story.plot())).build();
                var storyEntity = storyMapper.toEntity(story);
                existsByIdAndTitle(null, storyEntity);
                storyRepository.save(storyEntity);
                return storyEntity;
            }).orElseThrow(() -> new IllegalArgumentException("Invalid story data"));
    }

    public PageableResultDTO<List<MinimalStoryDTO>> search(String searchTerm, Integer pageNumber, Integer limit) {
        return storyRepository.searchStories(searchTerm, pageNumber, limit);
    }

    public StoryDashboardDTO getStory(UUID storyId) {
        return Optional.ofNullable(storyId).map(id -> {
            Story story = storyRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Story not found with id: " + id));
            Integer paragraphCount = storyRepository.countParagraphsFromStoryById(id).intValue();
            Integer orphanChoicesCount = storyRepository.countOrphanChoicesByStoryId(id).intValue();
            Integer itemCount = itemFacade.countItemsByStory(id);
            return storyMapper.toStoryDashboardDTO(story, paragraphCount, orphanChoicesCount, itemCount);
        }).orElseThrow(() -> new IllegalArgumentException("Story ID cannot be null"));
    }

    public MinimalStoryDTO getMinimalStory(UUID storyId) {
        return Optional.ofNullable(storyId).map(id -> {
            Story story = storyRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Story not found with id: " + id));
            return storyMapper.toMinimalStoryDTO(story);
        }).orElseThrow(() -> new IllegalArgumentException("Story ID cannot be null"));
    }

    public void updateStory(UpdateStoryDTO updateStoryDTO) {
        Optional.ofNullable(updateStoryDTO)
            .map(story -> story.toBuilder().plot(cleanPlot(story.plot())).build())
            .map(storyMapper::toEntity)
            .map(story -> {
                existsByIdAndTitle(story.getId(), story);
                var storySaved = storyRepository.save(story);
                log.info("Story updated with id: " + storySaved.getId());
                return story;
            }).orElseThrow(() -> new IllegalArgumentException("Invalid story data"));
    }

    public void deleteStory(UUID storyId) {
        Optional.ofNullable(storyId).map(id -> {
            storyRepository.deleteById(id);
            log.info("Story deleted with id: " + id);
            return id;
        }).orElseThrow(() -> new IllegalArgumentException("Story ID cannot be null"));
    }

    private void existsByIdAndTitle(UUID storyId, Story story) {
        storyRepository.findByTitle(story.getTitle())
            .ifPresent(existingStory -> {
                if (!Objects.equals(existingStory.getId(), storyId)) {
                    throw new IllegalArgumentException("A story with this title already exists");
                }
            });
    }

    private String cleanPlot(String plot) {
        return Jsoup.clean(plot, Safelist.basic());
    }
}
