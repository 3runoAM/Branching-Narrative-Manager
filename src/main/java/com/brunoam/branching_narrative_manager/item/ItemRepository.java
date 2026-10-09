package com.brunoam.branching_narrative_manager.item;

import com.brunoam.branching_narrative_manager.item.dto.MinimalSelectItemDTO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ItemRepository extends JpaRepository<Item, UUID>, ItemRepositoryCustom {
    Integer countItemsByStoryIdAndUsersId(UUID storyId, UUID userId);

    Optional<Item> findItemByIdAndUsersId(UUID id, UUID userId);

    @Query("SELECT new com.brunoam.branching_narrative_manager.item.dto.MinimalSelectItemDTO(i.id, i.name) FROM Item i WHERE i.story.id = :storyId AND i.users.id = :userId")
    List<MinimalSelectItemDTO> findAllMinimalItemsByStoryIdAndUsersId(UUID storyId, UUID userId);

    @Query("SELECT COUNT(s) > 0 FROM Story s WHERE s.id = :storyId AND s.users.id = :userId")
    boolean existsStoryByIdAndUserId(UUID storyId, UUID userId);
}
