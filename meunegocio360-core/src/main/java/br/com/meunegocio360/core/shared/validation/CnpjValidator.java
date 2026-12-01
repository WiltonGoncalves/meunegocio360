package br.com.meunegocio360.core.shared.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class CnpjValidator implements ConstraintValidator<CnpjValido, String> {

  @Override
  public boolean isValid(String cnpj, ConstraintValidatorContext context) {
    if (cnpj == null) {
      return true;
    }
    return DocumentoUtil.cnpjValido(cnpj);
  }
}
