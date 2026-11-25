package com.brunoam.branching_narrative_manager.attribute;

import com.brunoam.branching_narrative_manager.attribute.dto.AttributeByStoryIdSearchDTO;
import com.brunoam.branching_narrative_manager.attribute.dto.AttributeDTO;
import com.brunoam.branching_narrative_manager.attribute.dto.MinimalAttributeSelectDTO;
import com.brunoam.branching_narrative_manager.attribute.dto.ParagraphsByAttributeIdSearchDTO;
import com.brunoam.branching_narrative_manager.paragraph.dto.MinimalParagraphDTO;
import com.brunoam.branching_narrative_manager.security.SecurityUtils;
import com.brunoam.branching_narrative_manager.shared.dto.PageableResultDTO;
import com.brunoam.branching_narrative_manager.user.UserRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.jsoup.safety.Safelist;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AttributeService {

    private final AttributeRepository attributeRepository;

    private final UserRepository userRepository;

    private final AttributeMapper attributeMapper;

    public void create(AttributeDTO attributeDTO) {
        Optional.ofNullable(attributeDTO)
            .map(dto -> {
                dto = dto.toBuilder()
                        .description(cleanDescription(dto.description()))
                        .build();
                var userId = SecurityUtils.getCurrentUserId();
                var attributeEntity = attributeMapper.toEntity(dto);
                attributeEntity.setUser(userRepository.getReferenceById(userId));
                return attributeEntity;
            }).map(attributeRepository::save)
            .orElseThrow(() -> new IllegalArgumentException("AttributeDTO cannot be null"));
    }

    public AttributeDTO getById(UUID attributeId) {
        return Optional.ofNullable(attributeId)
            .map(id -> {
                var userId = SecurityUtils.getCurrentUserId();
                return attributeRepository.findByIdAndUserId(id, userId)
                        .map(attributeMapper::toDTO)
                        .orElseThrow(() -> new IllegalArgumentException("Attribute with ID " + id + " does not exist for the current user"));
            })
            .orElseThrow(() -> new IllegalArgumentException("AttributeId cannot be null"));
    }

    public List<MinimalAttributeSelectDTO> getAllMinimalAttributesByStoryId(UUID storyId) {
        var userId = SecurityUtils.getCurrentUserId();
        return attributeRepository.findAllMinimalAttributesByStoryIdAndUsersId(storyId, userId);
    }

    public PageableResultDTO<List<AttributeDTO>> searchByStoryId(AttributeByStoryIdSearchDTO searchDTO) {
        var current_user = SecurityUtils.getCurrentUserId();
        return attributeRepository.findAttributesByStoryIdAndUserId(searchDTO.storyId(), searchDTO.searchTerm(), searchDTO.pageNumber(), searchDTO.limit(), current_user);
    }

    public void update(UUID attributeId, @Valid AttributeDTO attributeDTO) {
        Optional.ofNullable(attributeId)
            .map(id -> {
                var userId = SecurityUtils.getCurrentUserId();
                attributeRepository.findByIdAndUserId(id, userId)
                        .orElseThrow(() -> new IllegalArgumentException("Attribute with ID " + id + " does not exist for the current user"));
                var attributeEntity = attributeMapper.toEntity(attributeDTO);
                attributeEntity.setUser(userRepository.getReferenceById(userId));
                return attributeEntity;
            }).map(attributeRepository::save)
            .orElseThrow(() -> new IllegalArgumentException("AttributeId cannot be null"));
    }

    public void delete(UUID attributeId) {
        Optional.ofNullable(attributeId)
            .map(id -> {
                var userId = SecurityUtils.getCurrentUserId();
                attributeRepository.findByIdAndUserId(id, userId)
                        .orElseThrow(() -> new IllegalArgumentException("Attribute with ID " + id + " does not exist for the current user"));

                attributeRepository.deleteById(id);
                return id;
            })
            .orElseThrow(() -> new IllegalArgumentException("AttributeId cannot be null"));
    }

    private String cleanDescription(String description) {
        return Jsoup.clean(description, Safelist.basic());
    }

    public PageableResultDTO<List<MinimalParagraphDTO>> findParagraphsByAttributeId(ParagraphsByAttributeIdSearchDTO searchDTO) {
        var current_user = SecurityUtils.getCurrentUserId();
        return attributeRepository.findParagraphsByAttributeIdAndUserId(searchDTO.attributeId(), searchDTO.searchTerm(), searchDTO.pageNumber(), searchDTO.limit(), current_user);
    }
}
