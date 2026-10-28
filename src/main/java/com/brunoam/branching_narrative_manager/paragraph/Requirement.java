package com.brunoam.branching_narrative_manager.paragraph;

import com.brunoam.branching_narrative_manager.attribute.Attribute;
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
    @Enumerated(EnumType.STRING)
    private RequirementType requirementType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "item_id")
    private Item item;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "attribute_id")
    private Attribute attribute;

    @NotNull
    private Long quantityNeeded;

    @Enumerated(EnumType.STRING)
    private OperationChoiceRequirement operationChoiceRequirement;
}
