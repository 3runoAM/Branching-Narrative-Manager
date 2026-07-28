package com.brunoam.text_game_engine.story;


import com.brunoam.text_game_engine.paragraph.Paragraph;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Story {
    @Id
    @EqualsAndHashCode.Include
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @NotBlank
    private String title;

    @NotBlank
    private String plot;

    @OneToMany(cascade = CascadeType.ALL)
    @JoinColumn(name = "story_id")
    private List<Paragraph> paragraphs;
}