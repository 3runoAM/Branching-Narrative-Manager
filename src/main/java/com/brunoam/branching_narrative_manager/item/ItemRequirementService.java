package com.brunoam.branching_narrative_manager.item;


import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class ItemRequirementService {
    private final ItemRequirementRepository itemRequirementRepository;
}
