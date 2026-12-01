package br.com.meunegocio360.core.cliente.api;

import br.com.meunegocio360.core.shared.validation.DocumentoUtil;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class DocumentoClienteValidoValidator
    implements ConstraintValidator<DocumentoClienteValido, ClienteDadosRequest> {

  @Override
  public boolean isValid(ClienteDadosRequest request, ConstraintValidatorContext context) {
    if (request == null || request.tipoPessoa() == null || request.documento() == null) {
      return true;
    }
    boolean valido =
        switch (request.tipoPessoa()) {
          case FISICA -> DocumentoUtil.cpfValido(request.documento());
          case JURIDICA -> DocumentoUtil.cnpjValido(request.documento());
        };
    if (!valido) {
      context.disableDefaultConstraintViolation();
      context
          .buildConstraintViolationWithTemplate(context.getDefaultConstraintMessageTemplate())
          .addPropertyNode("documento")
          .addConstraintViolation();
    }
    return valido;
  }
}
