package br.com.meunegocio360.core.cliente.api;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Constraint(validatedBy = DocumentoClienteValidoValidator.class)
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface DocumentoClienteValido {

  String message() default "deve corresponder ao tipoPessoa e ter dígitos verificadores válidos";

  Class<?>[] groups() default {};

  Class<? extends Payload>[] payload() default {};
}
