package com.brunoam.branching_narrative_manager.attribute;

import com.brunoam.branching_narrative_manager.attribute.dto.MinimalAttributeSelectDTO;
import com.brunoam.branching_narrative_manager.item.dto.MinimalSelectItemDTO;
import com.brunoam.branching_narrative_manager.paragraph.Paragraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

interface AttributeRepository  extends JpaRepository<Attribute, UUID>, AttributeRepositoryCustom {
    @Query("SELECT COUNT(a) > 0 FROM Attribute a WHERE a.story.id = :storyId AND a.user.id = :userId")
    boolean existsByStoryIdAndUserId(UUID storyId, UUID userId);

    Optional<Attribute> findByIdAndUserId(UUID attributeId, UUID userId);

    @Query("SELECT new com.brunoam.branching_narrative_manager.attribute.dto.MinimalAttributeSelectDTO(a.id, a.name) FROM Attribute a WHERE a.story.id = :storyId AND a.user.id = :userId")
    List<MinimalAttributeSelectDTO> findAllMinimalAttributesByStoryIdAndUsersId(UUID storyId, UUID userId);
}
