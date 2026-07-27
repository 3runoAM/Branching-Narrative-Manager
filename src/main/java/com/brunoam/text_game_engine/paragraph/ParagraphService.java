package com.brunoam.text_game_engine.paragraph;

import com.brunoam.text_game_engine.paragraph.dto.ParagraphDTO;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
class ParagraphService {
    private final ParagraphRepository paragraphRepository;

    private final ParagraphMapper paragraphMapper;

    @Transactional
    public void createParagraph(ParagraphDTO paragraphDTO) {
        log.info("Creating paragraph with name: {}", paragraphDTO.title());

        validateAlreadyExistentParagraph(paragraphDTO);

        Paragraph paragraph = paragraphMapper.toEntity(paragraphDTO);
        paragraphRepository.save(paragraph);

        log.info("Paragraph with name: {} created successfully.", paragraphDTO.title());
    }

    private void validateAlreadyExistentParagraph(ParagraphDTO paragraphDTO) {
        if (paragraphRepository.existsByTitle(paragraphDTO.title())) {
            throw new IllegalArgumentException("Paragraph with name " + paragraphDTO.title() + " already exists");
        }
    }
}
