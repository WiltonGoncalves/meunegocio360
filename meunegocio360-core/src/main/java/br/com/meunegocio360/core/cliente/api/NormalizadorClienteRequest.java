package br.com.meunegocio360.core.cliente.api;

import br.com.meunegocio360.core.shared.validation.DocumentoUtil;

final class NormalizadorClienteRequest {

  private NormalizadorClienteRequest() {}

  static String obrigatorio(String valor) {
    return valor == null ? null : valor.trim();
  }

  static String documento(String valor) {
    return DocumentoUtil.normalizarMascara(valor);
  }

  static String opcional(String valor) {
    if (valor == null || valor.isBlank()) {
      return null;
    }
    return valor.trim();
  }
}
