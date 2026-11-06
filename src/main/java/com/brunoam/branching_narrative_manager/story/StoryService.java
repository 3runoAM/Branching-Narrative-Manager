package com.brunoam.branching_narrative_manager.story;

import com.brunoam.branching_narrative_manager.item.ItemFacade;
import com.brunoam.branching_narrative_manager.security.SecurityUtils;
import com.brunoam.branching_narrative_manager.shared.dto.PageableResultDTO;
import com.brunoam.branching_narrative_manager.story.dto.*;
import com.brunoam.branching_narrative_manager.user.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.jsoup.safety.Safelist;
import org.springframework.data.crossstore.ChangeSetPersister;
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

    private final StoryMapper storyMapper;

    private final UserRepository userRepository;

    public void createStory(CreateStoryDTO storyDTO) {
        Optional.ofNullable(storyDTO)
                .map(story -> {
                    story = story.toBuilder().plot(cleanPlot(story.plot())).build();
                    var storyEntity = storyMapper.toEntity(story);
                    existsByIdAndTitle(null, storyEntity);
                    var current_user = SecurityUtils.getCurrentUserId();
                    storyEntity.setUsers(userRepository.getReferenceById(current_user));
                    storyRepository.save(storyEntity);
                    return storyEntity;
                }).orElseThrow(() -> new IllegalArgumentException("Invalid story data"));
    }

    public PageableResultDTO<List<MinimalStoryDTO>> search(String searchTerm, Integer pageNumber, Integer limit) {
        var current_user = SecurityUtils.getCurrentUserId();
        return storyRepository.searchStories(searchTerm, pageNumber, limit, current_user);
    }

    public StoryDashboardDTO getStory(UUID storyId) {
        return Optional.ofNullable(storyId).map(id -> {
            Story story = storyRepository.getByIdAndUsersId(id, SecurityUtils.getCurrentUserId())
                    .orElseThrow(() -> new IllegalArgumentException("Story not found with id: " + id));

            Integer paragraphCount = storyRepository.countParagraphsFromStoryByIdAndUsersId(id, SecurityUtils.getCurrentUserId()).intValue();
            Integer orphanChoicesCount = storyRepository.countOrphanChoicesByStoryIdAndUsersId(id, SecurityUtils.getCurrentUserId()).intValue();
            Integer itemCount = storyRepository.countItemsByStoryIdAndUsersId(id, SecurityUtils.getCurrentUserId()).intValue();
            Integer attributeCount = storyRepository.countAttributesByStoryIdAndUsersId(id, SecurityUtils.getCurrentUserId()).intValue();
            Integer enemyCount = storyRepository.countEnemiesByStoryIdAndUsersId(id, SecurityUtils.getCurrentUserId()).intValue();

            return storyMapper.toStoryDashboardDTO(story, paragraphCount, orphanChoicesCount, itemCount, attributeCount, enemyCount);
        }).orElseThrow(() -> new IllegalArgumentException("Story ID cannot be null"));
    }

    public MinimalStoryDTO getMinimalStory(UUID storyId) {
        return Optional.ofNullable(storyId).map(id -> {
            Story story = storyRepository.getByIdAndUsersId(id, SecurityUtils.getCurrentUserId())
                    .orElseThrow(() -> new IllegalArgumentException("Story not found with id: " + id));
            return storyMapper.toMinimalStoryDTO(story);
        }).orElseThrow(() -> new IllegalArgumentException("Story ID cannot be null"));
    }

    public void updateStory(UpdateStoryDTO updateStoryDTO) {
        Optional.ofNullable(updateStoryDTO)
                .map(story -> {
                    story = story.toBuilder().plot(cleanPlot(story.plot())).build();
                    return story;
                })
                .map(storyMapper::toEntity)
                .map(story -> {
                    var userId = SecurityUtils.getCurrentUserId();
                    storyRepository.getByIdAndUsersId(story.getId(), userId)
                            .orElseThrow(() -> new IllegalArgumentException("Story not found with id: " + story.getId()));

                    story.setUsers(userRepository.getReferenceById(userId));
                    existsByIdAndTitle(story.getId(), story);
                    var storySaved = storyRepository.save(story);
                    log.info("Story updated with id: " + storySaved.getId());
                    return story;
                }).orElseThrow(() -> new IllegalArgumentException("Invalid story data"));
    }

    public void deleteStory(UUID storyId) {
        Optional.ofNullable(storyId).map(id -> {
            var userId = SecurityUtils.getCurrentUserId();
            storyRepository.getByIdAndUsersId(storyId, userId)
                    .orElseThrow(() -> new IllegalArgumentException("Story not found with id: " + storyId));

            storyRepository.deleteById(id);
            log.info("Story deleted with id: " + id);
            return id;
        }).orElseThrow(() -> new IllegalArgumentException("Story ID cannot be null"));
    }

    private void existsByIdAndTitle(UUID storyId, Story story) {
        storyRepository.findByTitleAndUsersId(story.getTitle(), SecurityUtils.getCurrentUserId())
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
