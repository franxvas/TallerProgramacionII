package com.ferreteria.ferreteria.validaciones;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;

public class DocumentoIdentidadValidator implements ConstraintValidator<DocumentoIdentidad, String> {

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.trim().isEmpty()) return false;
        String digits = value.trim();
        return digits.matches("\\d{8}") || digits.matches("\\d{11}");
    }
}
