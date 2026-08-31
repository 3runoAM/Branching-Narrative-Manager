package com.brunoam.branching_narrative_manager.paragraph;

import com.brunoam.branching_narrative_manager.paragraph.dto.*;
import com.brunoam.branching_narrative_manager.shared.dto.PageableResultDTO;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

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
                    validateAlreadyExistentParagraph(paragraphDTO);
                    return dto;
                })
                .map(paragraphMapper::toEntity)
                .map(paragraphRepository::save)
                .orElseThrow(() -> new IllegalArgumentException("ParagraphDTO cannot be null"));
    }

    public PageableResultDTO<List<MinimalParagraphDTO>> searchParagraphsByStory(ParagraphByStoryIdSearchDTO searchDTO) {
        return paragraphRepository.searchParagraphsByStory(searchDTO.storyId(), searchDTO.searchTerm(), searchDTO.pageNumber(), searchDTO.limit());
    }

    public PageableResultDTO<List<Integer>> orphanChoicesByStory(OrphanChoicesByStorySearchDTO searchDTO) {
        return paragraphRepository.searchOrphanChoicesByStory(searchDTO.storyId(), searchDTO.pageNumber(), searchDTO.limit());
    }

    private void validateAlreadyExistentParagraph(ParagraphDTO paragraphDTO) {
        if (paragraphRepository.existsByParagraphNumber(paragraphDTO.paragraphNumber())) {
            throw new IllegalArgumentException("Paragraph with number " + paragraphDTO.paragraphNumber() + " already exists");
        }
    }
}
