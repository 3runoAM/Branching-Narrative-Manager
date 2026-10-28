package com.brunoam.branching_narrative_manager.validation.validators;

import com.brunoam.branching_narrative_manager.paragraph.RequirementType;
import com.brunoam.branching_narrative_manager.paragraph.dto.RequirementDTO;
import com.brunoam.branching_narrative_manager.validation.annotations.ValidRequirementTarget;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class RequirementTargetValidator implements ConstraintValidator<ValidRequirementTarget, RequirementDTO> {

    @Override
    public boolean isValid(RequirementDTO value, ConstraintValidatorContext context) {
        if (value == null || value.type() == null) {
            return true;
        }

        boolean hasItemId = value.itemId() != null;
        boolean hasAttributeId = value.attributeId() != null;

        if (value.type() == RequirementType.HAS_ITEM) {
            return hasItemId && !hasAttributeId;
        }

        if (value.type() == RequirementType.HAS_ATTRIBUTE) {
            return !hasItemId && hasAttributeId;
        }

        return false;
    }
}