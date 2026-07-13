package com.brunoam.text_game_engine.paragraph;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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
public class Paragraph {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @EqualsAndHashCode.Include
    private UUID id;

    @NotBlank
    @Column(unique = true)
    private String number;

    @NotBlank
    private String description;

    @NotNull
    @OneToMany(cascade = CascadeType.ALL)
    private List<Choice> choices;

    @NotNull
    @Enumerated(EnumType.STRING)
    private Type type;
}
