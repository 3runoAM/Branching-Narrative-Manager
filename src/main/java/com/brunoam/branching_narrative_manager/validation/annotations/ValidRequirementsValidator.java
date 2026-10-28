package com.brunoam.branching_narrative_manager.validation.annotations;

import com.brunoam.branching_narrative_manager.paragraph.RequirementType;
import com.brunoam.branching_narrative_manager.paragraph.dto.ChoiceDTO;
import com.brunoam.branching_narrative_manager.paragraph.dto.RequirementDTO;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;

public class ValidRequirementsValidator implements ConstraintValidator<ValidRequirements, ChoiceDTO> {

    @Override
    public boolean isValid(ChoiceDTO choiceDTO, ConstraintValidatorContext context) {
        if (choiceDTO == null) return true;

        List<RequirementDTO> requirements = Optional.ofNullable(choiceDTO.requirements()).orElse(List.of());
        List<UUID> itemChoiceItemIds = Optional.ofNullable(choiceDTO.itemChoices())
                .orElse(List.of())
                .stream()
                .map(itemChoice -> itemChoice.itemId())
                .filter(Objects::nonNull)
                .toList();

        AtomicBoolean valid = new AtomicBoolean(true);
        context.disableDefaultConstraintViolation();

        Set<String> seen = new HashSet<>();
        for (RequirementDTO req : requirements) {
            String key = buildRequirementKey(req);
            if (!seen.add(key)) {
                context.buildConstraintViolationWithTemplate(
                                "Choice with destination %s has duplicated requirement: type=%s, itemId=%s, attributeId=%s"
                                        .formatted(
                                                choiceDTO.destinationNumber(),
                                                req.requirementType(),
                                                req.itemId(),
                                                req.attributeId()
                                        )
                        )
                        .addPropertyNode("requirements")
                        .addConstraintViolation();
                valid.set(false);
            }
        }

        requirements.stream()
                .filter(req -> req.requirementType() == RequirementType.HAS_ITEM)
                .map(RequirementDTO::itemId)
                .filter(Objects::nonNull)
                .forEach(itemId -> {
                    if (itemChoiceItemIds.contains(itemId)) {
                        context.buildConstraintViolationWithTemplate(
                                        "Choice with destination %s has an item required and given in the same choice: itemId=%s"
                                                .formatted(choiceDTO.destinationNumber(), itemId)
                                )
                                .addPropertyNode("requirements")
                                .addConstraintViolation();
                        valid.set(false);
                    }
                });

        return valid.get();
    }

    private String buildRequirementKey(RequirementDTO req) {
        UUID targetId = req.requirementType() == RequirementType.HAS_ITEM ? req.itemId() : req.attributeId();
        return req.requirementType() + ":" + targetId;
    }
}