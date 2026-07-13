package com.brunoam.text_game_engine.paragraph.controller;

import com.brunoam.text_game_engine.paragraph.dto.ParagraphDTO;
import com.brunoam.text_game_engine.paragraph.ParagraphFacade;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/storycreation")
@RequiredArgsConstructor
public class StoryCreationController {

    private final ParagraphFacade paragraphFacade;

    @PostMapping("/paragraph")
    public ResponseEntity<String> createParagraph(@Valid @RequestBody ParagraphDTO paragraphDTO) {
        paragraphFacade.createParagraph(paragraphDTO);

        return ResponseEntity.ok().build();
    }
}
