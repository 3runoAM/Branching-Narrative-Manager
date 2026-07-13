package com.brunoam.text_game_engine.validation.annotations;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = ValidChoicesValidator.class)
@Target({ ElementType.TYPE })
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidChoices {
    String message() default "Invalid choices";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
