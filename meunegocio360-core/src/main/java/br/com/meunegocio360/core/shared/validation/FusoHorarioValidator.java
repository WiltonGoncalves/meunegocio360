package br.com.meunegocio360.core.shared.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.time.DateTimeException;
import java.time.ZoneId;

public class FusoHorarioValidator implements ConstraintValidator<FusoHorarioValido, String> {

  @Override
  public boolean isValid(String fusoHorario, ConstraintValidatorContext context) {
    if (fusoHorario == null || fusoHorario.isBlank()) {
      return true;
    }
    try {
      return ZoneId.getAvailableZoneIds().contains(ZoneId.of(fusoHorario).getId());
    } catch (DateTimeException exception) {
      return false;
    }
  }
}
