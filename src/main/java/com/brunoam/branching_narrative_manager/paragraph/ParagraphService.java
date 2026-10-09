package com.brunoam.branching_narrative_manager.paragraph;

import com.brunoam.branching_narrative_manager.paragraph.dto.*;
import com.brunoam.branching_narrative_manager.security.SecurityUtils;
import com.brunoam.branching_narrative_manager.shared.dto.PageableResultDTO;
import com.brunoam.branching_narrative_manager.user.UserRepository;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.jsoup.safety.Safelist;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
class ParagraphService {
    private final ParagraphRepository paragraphRepository;

    private final ParagraphMapper paragraphMapper;

    private final UserRepository userRepository;

    @Transactional
    public void createParagraph(ParagraphDTO paragraphDTO) {
        Optional.ofNullable(paragraphDTO)
                .map(dto -> {
                    validateAlreadyExistentParagraph(null, paragraphDTO);
                    return dto;
                })
                .map(dto -> {
                    dto = dto.toBuilder().description(cleanDescription(dto.description())).build();
                    return dto;
                })
                .map(dto -> {
                    var paragraphEntity = paragraphMapper.toEntity(dto);
                    var userId = SecurityUtils.getCurrentUserId();
                    if (!paragraphRepository.existsStoryByIdAndUserId(paragraphDTO.storyId(), userId)) {
                        throw new IllegalArgumentException("Story with ID " + paragraphDTO.storyId() + " does not exist");
                    }

                    paragraphEntity.setUsers(userRepository.getReferenceById(userId));
                    return paragraphEntity;
                })
                .map(paragraphRepository::save)
                .orElseThrow(() -> new IllegalArgumentException("ParagraphDTO cannot be null"));
    }

    public void updateParagraph(UUID paragraphId, ParagraphDTO paragraphDTO) {
        Optional.ofNullable(paragraphId)
                .map(id -> {
                    var userId = SecurityUtils.getCurrentUserId();
                    paragraphRepository.findByIdAndUsersId(id, userId)
                            .orElseThrow(() -> new IllegalArgumentException("Paragraph with ID " + id + " does not exist for the current user"));

                    var paragraphDTO1 = paragraphDTO.toBuilder().description(cleanDescription(paragraphDTO.description())).build();
                    validateAlreadyExistentParagraph(paragraphId, paragraphDTO1);
                    Paragraph updatedParagraph = paragraphMapper.toEntity(paragraphId, paragraphDTO1);
                    return paragraphRepository.save(updatedParagraph);
                })
                .orElseThrow(() -> new IllegalArgumentException("Paragraph ID cannot be null"));
    }

    public ParagraphDTO getParagraphById(UUID paragraphId) {
        var userId = SecurityUtils.getCurrentUserId();
        return paragraphRepository.findByIdAndUsersId(paragraphId, userId)
                .map(paragraphMapper::toDTO)
                .orElseThrow(() -> new IllegalArgumentException("Paragraph with ID " + paragraphId + " does not exist"));
    }

    public FullParagraphDTO getFullParagraphById(UUID paragraphId) {
        var userId = SecurityUtils.getCurrentUserId();
        return paragraphRepository.findByIdAndUsersId(paragraphId, userId)
                .map(paragraphMapper::toFullParagraphDTO)
                .orElseThrow(() -> new IllegalArgumentException("Paragraph with ID " + paragraphId + " does not exist"));
    }

    public PageableResultDTO<List<MinimalParagraphDTO>> searchParagraphsByStory(ParagraphByStoryIdSearchDTO searchDTO) {
        var userId = SecurityUtils.getCurrentUserId();
        return paragraphRepository.searchParagraphsByStory(searchDTO.storyId(), searchDTO.searchTerm(), searchDTO.pageNumber(), searchDTO.limit(), userId);
    }

    public PageableResultDTO<List<Integer>> orphanChoicesByStory(OrphanChoicesByStorySearchDTO searchDTO) {
        var userId = SecurityUtils.getCurrentUserId();
        return paragraphRepository.searchOrphanChoicesByStory(searchDTO.storyId(), searchDTO.searchNumber(), searchDTO.pageNumber(), searchDTO.limit(), userId);
    }

    public void deleteParagraph(@Valid UUID paragraphId) {
        var userId = SecurityUtils.getCurrentUserId();
        paragraphRepository.findByIdAndUsersId(paragraphId, userId)
                .orElseThrow(() -> new IllegalArgumentException("Paragraph with ID " + paragraphId + " does not exist for the current user"));

        Optional.ofNullable(paragraphId)
                .map(id -> {
                    paragraphRepository.deleteById(id);
                    return id;
                })
                .orElseThrow(() -> new IllegalArgumentException("Paragraph ID cannot be null"));
    }

    private void validateAlreadyExistentParagraph(UUID paragraphId, ParagraphDTO paragraphDTO) {
        var current_user = SecurityUtils.getCurrentUserId();
        paragraphRepository.findByParagraphNumberAndStoryIdAndUsersId(paragraphDTO.paragraphNumber(), paragraphDTO.storyId(), current_user)
            .ifPresent(paragraph -> {
                    if (!Objects.equals(paragraphId, paragraph.getId())) {
                        throw new IllegalArgumentException("Paragraph with number " + paragraphDTO.paragraphNumber() + " already exists in the story with ID " + paragraphDTO.storyId());
                    }
                }
            );
    }

    private String cleanDescription(String description) {
        return Jsoup.clean(description, Safelist.basic());
    }
}
