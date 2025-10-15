package edu.pe.vallegrande.AuthenticationService.util;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

/**
 * Anotación para validar edad mínima
 */
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = MinimumAgeValidator.class)
@Documented
public @interface MinimumAge {
    
    String message() default "Debe ser mayor de edad (18 años)";
    
    int value() default 18;
    
    Class<?>[] groups() default {};
    
    Class<? extends Payload>[] payload() default {};
}
