package com.brunoam.text_game_engine.controller;

import com.brunoam.text_game_engine.dtos.Choice;
import com.brunoam.text_game_engine.dtos.Paragraph;
import org.apache.coyote.Response;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;

@RestController
@RequestMapping("/story")
public class StoryController {

    @GetMapping
    public ResponseEntity<Paragraph> story() {
        Paragraph response = Paragraph.builder()
                .node("1")
                .text("You are in a dark room. There is a door to the north and a window to the south.")
                .choices(Arrays.asList(
                        Choice.builder().node("2").description("Go north").build(),
                        Choice.builder().node("3").description("Go south").build()
                ))
                .build();

        return ResponseEntity.ok(response);
    }
}
