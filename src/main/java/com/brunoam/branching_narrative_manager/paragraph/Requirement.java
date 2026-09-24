package com.brunoam.branching_narrative_manager.paragraph;

import com.brunoam.branching_narrative_manager.item.Item;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Requirement {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @NotNull
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "item_id", nullable = false)
    private Item item;

    @NotNull
    private Long quantityNeeded;

    @Enumerated(EnumType.STRING)
    private OperationChoiceRequirement operationChoiceRequirement;
}
