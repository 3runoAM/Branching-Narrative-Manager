package com.brunoam.branching_narrative_manager.paragraph;

import com.brunoam.branching_narrative_manager.story.Story;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(
        name = "paragraph",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "unique_paragraph_per_story",
                        columnNames = {"story_id", "paragraph_number"}
                )
        }
)
public class Paragraph {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @NotNull
    @Column(nullable = false)
    private Integer paragraphNumber;

    @NotBlank
    @Column(columnDefinition = "TEXT", length = 2000)
    private String description;

    @NotNull
    @Size(max = 4)
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY, mappedBy = "paragraph")
    private List<Choice> choices;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "story_id", nullable = false)
    private Story story;

    @NotNull
    @Enumerated(EnumType.STRING)
    private Type type;
}
