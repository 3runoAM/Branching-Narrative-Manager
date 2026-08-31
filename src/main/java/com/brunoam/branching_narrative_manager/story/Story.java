
package com.brunoam.branching_narrative_manager.story;


import com.brunoam.branching_narrative_manager.paragraph.Paragraph;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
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

    @Column(unique = true)
    @NotBlank
    private String title;

    @NotBlank
    @Size(max = 10000)
    @Column(columnDefinition = "TEXT", length = 10000)
    private String plot;

    @OneToMany(mappedBy = "story", cascade = CascadeType.REMOVE)
    private List<Paragraph> paragraphs;
}