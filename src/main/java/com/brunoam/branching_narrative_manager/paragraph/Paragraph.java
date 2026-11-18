package com.brunoam.branching_narrative_manager.paragraph;

import com.brunoam.branching_narrative_manager.enemy.Enemy;
import com.brunoam.branching_narrative_manager.story.Story;
import com.brunoam.branching_narrative_manager.user.Users;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.annotation.Nullable;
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

    @ManyToMany(fetch = FetchType.LAZY)
    @Size(max = 2)
    private List<Enemy> enemies;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "story_id", nullable = false, updatable = false)
    private Story story;

    @NotNull
    @Enumerated(EnumType.STRING)
    private Type type;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, updatable = false)
    private Users users;
}
