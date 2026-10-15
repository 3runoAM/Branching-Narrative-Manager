package com.brunoam.branching_narrative_manager.validation.annotations;

import com.brunoam.branching_narrative_manager.paragraph.dto.ChoiceDTO;
import com.brunoam.branching_narrative_manager.paragraph.dto.RequirementDTO;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.concurrent.atomic.AtomicBoolean;

public class ValidRequirementsValidator implements ConstraintValidator<ValidRequirements, ChoiceDTO> {

    @Override
    public boolean isValid(ChoiceDTO choiceDTO, ConstraintValidatorContext context){
        if (choiceDTO == null) return true;

        AtomicBoolean isValid = new AtomicBoolean(true);
        context.disableDefaultConstraintViolation();

        choiceDTO.requirements().stream().reduce((firstReq, secondReq) -> {
            if (firstReq.itemId().equals(secondReq.itemId())) {
                context.buildConstraintViolationWithTemplate("Choice with destination title %s has requirements that are the same:\nRequirement1{\n\ttype:%s;\n\trequirementRef:%s\n}\nRequirement2{\n\ttype:%s;\n\trequirementRef:%s\n}".formatted(choiceDTO.destinationNumber(), firstReq.itemId(), firstReq.quantityNeeded(), secondReq.itemId(), secondReq.quantityNeeded()))
                        .addPropertyNode("requirements")
                        .addConstraintViolation();
                isValid.set(false);
            }
            return secondReq;
        });

        var requirementItemsId = choiceDTO.requirements().stream().map(RequirementDTO::itemId).toList();
        var itemChoiceItemsId = choiceDTO.itemChoices().stream().map(itemChoice -> itemChoice.itemId()).toList();

        requirementItemsId.forEach(itemId -> {
            if (itemChoiceItemsId.contains(itemId)) {
                context.buildConstraintViolationWithTemplate("Choice with destination title %s has an item required that is given in on the same choice".formatted(choiceDTO.destinationNumber(), itemId))
                        .addPropertyNode("requirements")
                        .addConstraintViolation();
                isValid.set(false);
            }
        });

        return isValid.get();
    }
}
