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
        log.info("Creating paragraph with number: {}", paragraphDTO.number());

        if (paragraphRepository.existsByNumber(Integer.parseInt(paragraphDTO.number()))) {
            throw new IllegalArgumentException("Paragraph with number " + paragraphDTO.number() + " already exists");
        }

        Paragraph paragraph = paragraphMapper.toEntity(paragraphDTO);
        paragraphRepository.save(paragraph);

        log.info("Paragraph with number: {} created successfully.", paragraphDTO.number());
    }
}
