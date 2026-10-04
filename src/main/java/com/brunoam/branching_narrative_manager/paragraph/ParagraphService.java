package com.brunoam.branching_narrative_manager.paragraph;

import com.brunoam.branching_narrative_manager.paragraph.dto.*;
import com.brunoam.branching_narrative_manager.shared.dto.PageableResultDTO;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.jsoup.safety.Safelist;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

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

    @Transactional
    public void createParagraph(ParagraphDTO paragraphDTO) {
        Optional.ofNullable(paragraphDTO)
                .map(dto -> {
                    validateAlreadyExistentParagraph(null, paragraphDTO);
                    return dto;
                })
                .map(dto -> dto.toBuilder().description(cleanDescription(dto.description())).build())
                .map(paragraphMapper::toEntity)
                .map(paragraphRepository::save)
                .orElseThrow(() -> new IllegalArgumentException("ParagraphDTO cannot be null"));
    }

    public void updateParagraph(UUID paragraphId, ParagraphDTO paragraphDTO) {
        Optional.ofNullable(paragraphId)
                .map(id -> {
                    paragraphDTO.toBuilder().description(cleanDescription(paragraphDTO.description())).build();
                    validateAlreadyExistentParagraph(paragraphId, paragraphDTO);
                    Paragraph updatedParagraph = paragraphMapper.toEntity(paragraphId, paragraphDTO);
                    return paragraphRepository.save(updatedParagraph);
                })
                .orElseThrow(() -> new IllegalArgumentException("Paragraph ID cannot be null"));
    }

    public ParagraphDTO getParagraphById(UUID paragraphId) {
        return paragraphRepository.findById(paragraphId)
                .map(paragraphMapper::toDTO)
                .orElseThrow(() -> new IllegalArgumentException("Paragraph with ID " + paragraphId + " does not exist"));
    }

    public FullParagraphDTO getFullParagraphById(UUID paragraphId) {
        return paragraphRepository.findById(paragraphId)
                .map(paragraphMapper::toFullParagraphDTO)
                .orElseThrow(() -> new IllegalArgumentException("Paragraph with ID " + paragraphId + " does not exist"));
    }

    public PageableResultDTO<List<MinimalParagraphDTO>> searchParagraphsByStory(ParagraphByStoryIdSearchDTO searchDTO) {
        return paragraphRepository.searchParagraphsByStory(searchDTO.storyId(), searchDTO.searchTerm(), searchDTO.pageNumber(), searchDTO.limit());
    }

    public PageableResultDTO<List<Integer>> orphanChoicesByStory(OrphanChoicesByStorySearchDTO searchDTO) {
        return paragraphRepository.searchOrphanChoicesByStory(searchDTO.storyId(), searchDTO.searchNumber(), searchDTO.pageNumber(), searchDTO.limit());
    }

    public void deleteParagraph(@Valid UUID paragraphId) {
        Optional.ofNullable(paragraphId)
                .map(id -> {
                    paragraphRepository.deleteById(id);
                    return id;
                })
                .orElseThrow(() -> new IllegalArgumentException("Paragraph ID cannot be null"));
    }

    private void validateAlreadyExistentParagraph(UUID paragraphId, ParagraphDTO paragraphDTO) {
        paragraphRepository.findByParagraphNumberAndStoryId(paragraphDTO.paragraphNumber(), paragraphDTO.storyId())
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
