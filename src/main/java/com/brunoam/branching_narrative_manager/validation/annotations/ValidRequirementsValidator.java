package com.brunoam.branching_narrative_manager.validation.annotations;


import com.brunoam.branching_narrative_manager.paragraph.dto.ChoiceDTO;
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
            if (firstReq.item().id().equals(secondReq.item().id())) {
                context.buildConstraintViolationWithTemplate("Choice with destination title %s has requirements that are the same:\nRequirement1{\n\ttype:%s;\n\trequirementRef:%s\n}\nRequirement2{\n\ttype:%s;\n\trequirementRef:%s\n}".formatted(choiceDTO.destinationNumber(), firstReq.item().name(), firstReq.quantityNeeded(), secondReq.item().name(), secondReq.quantityNeeded()))
                        .addPropertyNode("requirements")
                        .addConstraintViolation();
                isValid.set(false);
            }
            return secondReq;
        });

        return isValid.get();
    }
}
