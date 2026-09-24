package com.brunoam.branching_narrative_manager.item;

import com.brunoam.branching_narrative_manager.item.dto.MinimalSelectItemDTO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ItemRepository extends JpaRepository<Item, UUID>, ItemRepositoryCustom {
    Integer countItemsByStoryId(UUID storyId);

    Item findItemById(UUID id);

    @Query("SELECT new com.brunoam.branching_narrative_manager.item.dto.MinimalSelectItemDTO(i.id, i.name) FROM Item i WHERE i.story.id = :storyId")
    List<MinimalSelectItemDTO> findAllMinimalItemsByStoryId(UUID storyId);
}
