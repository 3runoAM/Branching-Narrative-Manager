package com.brunoam.branching_narrative_manager.item;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ItemRepository extends JpaRepository<Item, UUID>, ItemRepositoryCustom {
    Integer countItemsByStoryId(UUID storyId);

    Item findItemById(UUID id);
}
