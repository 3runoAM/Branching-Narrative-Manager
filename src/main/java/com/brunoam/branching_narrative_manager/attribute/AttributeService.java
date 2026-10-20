package com.brunoam.branching_narrative_manager.attribute;

import com.brunoam.branching_narrative_manager.attribute.dto.AttributeDTO;
import com.brunoam.branching_narrative_manager.security.SecurityUtils;
import com.brunoam.branching_narrative_manager.user.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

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
                var userId = SecurityUtils.getCurrentUserId();
                if (attributeRepository.existsByStoryIdAndUserId(attributeDTO.storyId(), userId)) {
                    throw new IllegalArgumentException("Attribute with story ID " + attributeDTO.storyId() + " already exists for the current user");
                }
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

    public void delete(UUID attributeId) {
        Optional.ofNullable(attributeId)
            .map(id -> {
                var userId = SecurityUtils.getCurrentUserId();
                if (attributeRepository.existsByStoryIdAndUserId(id, userId)) {
                    throw new IllegalArgumentException("Attribute with ID " + id + " does not exist for the current user");
                }
                attributeRepository.deleteById(id);
                return id;
            })
            .orElseThrow(() -> new IllegalArgumentException("AttributeId cannot be null"));
    }
}
