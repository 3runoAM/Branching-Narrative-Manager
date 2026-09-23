package com.brunoam.branching_narrative_manager.item;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.UUID;

@Entity
@Data
public class ItemRequirement {
    @Id
    @EqualsAndHashCode.Include
    @GeneratedValue(strategy = GenerationType.AUTO)
    UUID id;

    @NotNull
    @ManyToOne(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private Item item;

    @NotNull
    private Long quantityNeeded;

    @Enumerated(EnumType.STRING)
    private OperationChoiceRequirement operationChoiceRequirement;
}
