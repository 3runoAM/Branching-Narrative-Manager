package com.brunoam.text_game_engine.validation.annotations;

import com.brunoam.text_game_engine.paragraph.Type;
import com.brunoam.text_game_engine.paragraph.dto.ParagraphDTO;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class ValidChoicesValidator implements ConstraintValidator<ValidChoices, ParagraphDTO> {
    @Override
    public boolean isValid(ParagraphDTO dto, ConstraintValidatorContext context) {
        if (dto == null) return true;

        if (dto.choices().stream().anyMatch(choice -> choice.destinationNumber().equals(dto.number()))) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("Paragraph number " + dto.number() + " has at least one choice that point to itself")
                    .addConstraintViolation();
            return false;
        }

        if (dto.type() == Type.NO_RETURN && !dto.choices().isEmpty()) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("Paragraph number " + dto.number() + " of type NO_RETURN has choices, but is not supposed to")
                    .addConstraintViolation();
            return false;
        }

        if (!dto.type().equals(Type.NO_RETURN) && dto.choices().isEmpty()) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("Paragraph number " + dto.number() + " of type " + dto.type() + " should have at least one choice")
                    .addConstraintViolation();
            return false;
        }

        return true;
    }
}
