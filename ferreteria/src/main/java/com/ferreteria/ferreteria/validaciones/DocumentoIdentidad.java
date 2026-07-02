package com.ferreteria.ferreteria.validaciones;

import static java.lang.annotation.ElementType.FIELD;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import javax.validation.Constraint;
import javax.validation.Payload;

@Target(FIELD)
@Retention(RUNTIME)
@Constraint(validatedBy = DocumentoIdentidadValidator.class)
public @interface DocumentoIdentidad {

    String message() default "Debe ingresar un DNI de 8 digitos o RUC de 11 digitos";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
