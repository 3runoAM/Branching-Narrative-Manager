package com.brunoam.text_game_engine.validation.annotations;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = ValidRequirementsValidator.class)
@Target({ ElementType.TYPE })
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidRequirements {
    String message() default "Invalid requirements";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
