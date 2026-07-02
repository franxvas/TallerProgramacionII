package com.ferreteria.ferreteria.validaciones;

import static java.lang.annotation.ElementType.FIELD;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import javax.validation.Constraint;
import javax.validation.Payload;

@Target(FIELD)
@Retention(RUNTIME)
@Constraint(validatedBy = RucValidator.class)
public @interface Ruc {

    String message() default "El RUC debe tener 11 digitos";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
