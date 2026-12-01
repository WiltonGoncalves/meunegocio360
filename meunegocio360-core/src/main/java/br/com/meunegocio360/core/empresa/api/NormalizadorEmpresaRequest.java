package br.com.meunegocio360.core.empresa.api;

final class NormalizadorEmpresaRequest {

  private NormalizadorEmpresaRequest() {}

  static String opcional(String valor) {
    if (valor == null || valor.isBlank()) {
      return null;
    }
    return valor.trim();
  }

  static String obrigatorio(String valor) {
    return valor == null ? null : valor.trim();
  }
}
