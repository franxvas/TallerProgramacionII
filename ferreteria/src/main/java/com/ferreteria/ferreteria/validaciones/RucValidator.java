package com.ferreteria.ferreteria.validaciones;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;

public class RucValidator implements ConstraintValidator<Ruc, String> {

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        return value != null && value.trim().matches("\\d{11}");
    }
}
