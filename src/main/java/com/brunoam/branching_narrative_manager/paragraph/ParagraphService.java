package com.brunoam.branching_narrative_manager.paragraph;

import com.brunoam.branching_narrative_manager.paragraph.dto.MinimalParagraphDTO;
import com.brunoam.branching_narrative_manager.paragraph.dto.ParagraphByStoryIdSearchDTO;
import com.brunoam.branching_narrative_manager.paragraph.dto.ParagraphDTO;
import com.brunoam.branching_narrative_manager.paragraph.dto.ToWriteParagraphsDTOSSearch;
import com.brunoam.branching_narrative_manager.shared.dto.PageableResultDTO;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
class ParagraphService {
    private final ParagraphRepository paragraphRepository;

    private final ParagraphMapper paragraphMapper;

    @Transactional
    public void createParagraph(ParagraphDTO paragraphDTO) {
        log.info("Creating paragraph with name: {}", paragraphDTO.paragraphNumber());

        validateAlreadyExistentParagraph(paragraphDTO);

        Paragraph paragraph = paragraphMapper.toEntity(paragraphDTO);
        paragraphRepository.save(paragraph);

        log.info("Paragraph with name: {} created successfully.", paragraphDTO.paragraphNumber());
    }

    public PageableResultDTO<List<MinimalParagraphDTO>> searchParagraphsByStory(ParagraphByStoryIdSearchDTO searchDTO) {
        return paragraphRepository.searchParagraphsByStory(searchDTO.storyId(), searchDTO.searchTerm(), searchDTO.pageNumber(), searchDTO.limit());
    }

    public PageableResultDTO<List<Integer>> toWriteParagraphsByStory(ToWriteParagraphsDTOSSearch searchDTO) {
        return paragraphRepository.toWriteParagraphsByStory(searchDTO.storyId(), searchDTO.pageNumber(), searchDTO.limit());
    }

    private void validateAlreadyExistentParagraph(ParagraphDTO paragraphDTO) {
        if (paragraphRepository.existsByParagraphNumber(paragraphDTO.paragraphNumber())) {
            throw new IllegalArgumentException("Paragraph with number " + paragraphDTO.paragraphNumber() + " already exists");
        }
    }

}
