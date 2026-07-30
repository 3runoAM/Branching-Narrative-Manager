package com.brunoam.branching_narrative_manager.paragraph.controller;

import com.brunoam.branching_narrative_manager.paragraph.dto.ParagraphDTO;
import com.brunoam.branching_narrative_manager.paragraph.ParagraphFacade;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/paragraph")
@RequiredArgsConstructor
public class ParagraphController {

    private final ParagraphFacade paragraphFacade;

    @PostMapping
    public ResponseEntity<String> createParagraph(@Valid @RequestBody ParagraphDTO paragraphDTO) {
        paragraphFacade.createParagraph(paragraphDTO);

        return ResponseEntity.ok().build();
    }
}
