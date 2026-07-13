package com.brunoam.text_game_engine.paragraph;

import com.brunoam.text_game_engine.paragraph.dto.ParagraphDTO;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
class ParagraphService {
    private final ParagraphRepository paragraphRepository;

    private final ParagraphMapper paragraphMapper;

    @Transactional
    public void createParagraph(ParagraphDTO paragraphDTO) {
        log.info("Creating paragraph with number: {}", paragraphDTO.number());

        validateAlreadyExistentParagraph(paragraphDTO);

        Paragraph paragraph = paragraphMapper.toEntity(paragraphDTO);
        paragraphRepository.save(paragraph);

        log.info("Paragraph with number: {} created successfully.", paragraphDTO.number());
    }

    private void validateAlreadyExistentParagraph(ParagraphDTO paragraphDTO) {
        if (paragraphRepository.existsByNumber(paragraphDTO.number())) {
            throw new IllegalArgumentException("Paragraph with number " + paragraphDTO.number() + " already exists");
        }
    }
}
