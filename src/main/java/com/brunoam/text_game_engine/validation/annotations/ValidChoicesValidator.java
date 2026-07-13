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
            context.buildConstraintViolationWithTemplate("Paragraph with number " + dto.number() + " has choices that point to itself").addConstraintViolation();
            return false;
        }

        if (dto.type() == Type.NO_RETURN && !dto.choices().isEmpty()) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("Paragraph with number " + dto.number() + " has choices but is not supposed to").addConstraintViolation();
            return false;
        }

        return true;
    }
}
