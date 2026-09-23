package com.brunoam.branching_narrative_manager.item;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
public class ItemRequirementFacade {
    private final ItemRequirementService itemRequirementService;

}
