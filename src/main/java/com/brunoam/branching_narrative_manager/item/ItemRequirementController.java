package com.brunoam.branching_narrative_manager.item;

import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;

@RequestMapping("/item-requirements")
@AllArgsConstructor
public class ItemRequirementController {

    private final ItemRequirementFacade itemRequirementFacade;
}
