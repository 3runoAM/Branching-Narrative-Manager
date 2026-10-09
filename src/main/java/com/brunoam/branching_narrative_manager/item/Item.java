package com.brunoam.branching_narrative_manager.item;

import com.brunoam.branching_narrative_manager.story.Story;
import com.brunoam.branching_narrative_manager.user.Users;
import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.UUID;

@Entity
@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Table(
    uniqueConstraints = {
        @UniqueConstraint(
                name = "unique_item_per_story",
                columnNames = {"story_id", "name"}
        )
    }
)
public class Item {
    @Id
    @EqualsAndHashCode.Include
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @NotBlank
    @Size(max = 80)
    private String name;

    @Size(max = 200)
    private String description;

    @Size(max = 10)
    private String prefix;

    @NotNull
    @Max(2)
    private Integer decimalPlaces;

    @Size(max = 10)
    private String tagGroup;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "story_id", nullable = false, updatable = false)
    private Story story;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, updatable = false)
    private Users users;
}
