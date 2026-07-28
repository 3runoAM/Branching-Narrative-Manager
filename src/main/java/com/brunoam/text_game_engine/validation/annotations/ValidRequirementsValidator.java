package com.brunoam.text_game_engine.validation.annotations;


import com.brunoam.text_game_engine.paragraph.dto.ChoiceDTO;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.net.PortUnreachableException;
import java.util.concurrent.atomic.AtomicBoolean;

public class ValidRequirementsValidator implements ConstraintValidator<ValidRequirements, ChoiceDTO> {

    @Override
    public boolean isValid(ChoiceDTO choiceDTO, ConstraintValidatorContext context){
        if (choiceDTO == null) return true;

        AtomicBoolean isValid = new AtomicBoolean(true);
        context.disableDefaultConstraintViolation();

        choiceDTO.requirements().stream().reduce((firstReq, secondReq) -> {
            if (firstReq.requirementRef().equals(secondReq.requirementRef())) {
                context.buildConstraintViolationWithTemplate("Choice with destination title %s has requirements that are the same:\nRequirement1{\n\ttype:%s;\n\trequirementRef:%s\n}\nRequirement2{\n\ttype:%s;\n\trequirementRef:%s\n}".formatted(choiceDTO.destinationNumber(), firstReq.type(), firstReq.requirementRef(), secondReq.type(), secondReq.requirementRef()))
                        .addPropertyNode("requirements")
                        .addConstraintViolation();
                isValid.set(false);
            }
            return secondReq;
        });

        return isValid.get();
    }
}
