package br.com.meunegocio360.core.empresa.api;

import br.com.meunegocio360.core.empresa.application.SituacaoEmpresa;
import jakarta.validation.constraints.PositiveOrZero;

public record SituacaoEmpresaRequest(boolean ativa, @PositiveOrZero long versao) {

  public SituacaoEmpresa paraSituacaoEmpresa() {
    return new SituacaoEmpresa(ativa, versao);
  }
}
