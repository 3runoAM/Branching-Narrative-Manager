package com.brunoam.branching_narrative_manager.validation.annotations;

import com.brunoam.branching_narrative_manager.paragraph.Type;
import com.brunoam.branching_narrative_manager.paragraph.dto.ChoiceDTO;
import com.brunoam.branching_narrative_manager.paragraph.dto.ParagraphDTO;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.concurrent.atomic.AtomicBoolean;

public class ValidChoicesValidator implements ConstraintValidator<ValidChoices, ParagraphDTO> {
    @Override
    public boolean isValid(ParagraphDTO dto, ConstraintValidatorContext context) {
        if (dto == null) return true;

        AtomicBoolean isValid = new AtomicBoolean(true);
        context.disableDefaultConstraintViolation();

        dto.choices().stream()
                .filter(choice -> choice.destinationNumber().equals(dto.paragraphNumber())).findFirst()
                .ifPresent(choice -> {
                    context.buildConstraintViolationWithTemplate("Paragraph entitled %s has a choice that point to itself:\nChoice{\n\tdestinationName:%s;\n\tdescription:%s\n}".formatted(dto.paragraphNumber(), choice.destinationNumber(), choice.description()))
                            .addPropertyNode("choices")
                            .addConstraintViolation();
                    isValid.set(false);
                });

        dto.choices().stream()
                .map(ChoiceDTO::destinationNumber)
                .reduce((first, second) -> {
                            if (first.equals(second)) {
                                context.buildConstraintViolationWithTemplate("Paragraph entitled %s has choices that point to the same destination:\nChoice1{\n\tdestinationName:%s;\n}\nChoice2{\n\tdestinationName:%s;\n}".formatted(dto.paragraphNumber(), first, second))
                                        .addPropertyNode("choices")
                                        .addConstraintViolation();
                                isValid.set(false);
                            }
                            return second;
                        }
                );

        if (dto.type() == Type.NO_RETURN && !dto.choices().isEmpty()) {
            context.buildConstraintViolationWithTemplate("Paragraph of type NO_RETURN shouldn't have choices")
                    .addPropertyNode("choices")
                    .addConstraintViolation();

            isValid.set(false);
        }

        if (!dto.type().equals(Type.NO_RETURN) && dto.choices().isEmpty()) {
            context.buildConstraintViolationWithTemplate("Paragraph of type " + dto.type() + " should have at least one choice")
                    .addPropertyNode("choices")
                    .addConstraintViolation();
            isValid.set(false);
        }


        if (dto.type().equals(Type.BATTLE)) {
            if (dto.enemiesIds() == null || dto.enemiesIds().isEmpty()) {
                context.buildConstraintViolationWithTemplate("Paragraph of type BATTLE should have at least one enemy")
                        .addPropertyNode("enemiesIds")
                        .addConstraintViolation();
                isValid.set(false);
            }
        }

        return isValid.get();
    }
}
