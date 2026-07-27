package com.brunoam.text_game_engine.story;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface StoryRepository extends JpaRepository<Story, UUID> {
    List<Story> findAllByOrderByTitleAsc();

    Optional<Story> getByIdAndTitle(UUID id, String title);
}
