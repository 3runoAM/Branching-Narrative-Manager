package com.brunoam.branching_narrative_manager.item;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ItemRequirementRepository extends JpaRepository<ItemRequirement, UUID> {
}
