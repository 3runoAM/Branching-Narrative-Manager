package com.brunoam.branching_narrative_manager.validation.annotations;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = RequirementTargetValidator.class)
@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidRequirementTarget {
    String message() default "Exactly one target is required: itemId or attributeId";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}