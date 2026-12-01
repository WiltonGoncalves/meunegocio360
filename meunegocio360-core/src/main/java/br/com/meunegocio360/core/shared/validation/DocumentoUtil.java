package br.com.meunegocio360.core.shared.validation;

public final class DocumentoUtil {

  private DocumentoUtil() {}

  public static String normalizarMascara(String documento) {
    return documento == null ? null : documento.trim().replaceAll("[./-]", "");
  }

  public static boolean cpfValido(String cpf) {
    if (cpf == null || !cpf.matches("\\d{11}") || sequenciaRepetida(cpf)) {
      return false;
    }
    int primeiroDigito = calcularDigito(cpf, 9, 10);
    int segundoDigito = calcularDigito(cpf, 10, 11);
    return cpf.charAt(9) - '0' == primeiroDigito && cpf.charAt(10) - '0' == segundoDigito;
  }

  public static boolean cnpjValido(String cnpj) {
    if (cnpj == null || !cnpj.matches("\\d{14}") || sequenciaRepetida(cnpj)) {
      return false;
    }
    int primeiroDigito = calcularDigitoCnpj(cnpj, 12);
    int segundoDigito = calcularDigitoCnpj(cnpj, 13);
    return cnpj.charAt(12) - '0' == primeiroDigito && cnpj.charAt(13) - '0' == segundoDigito;
  }

  private static int calcularDigito(String documento, int tamanho, int pesoInicial) {
    int soma = 0;
    for (int indice = 0; indice < tamanho; indice++) {
      soma += (documento.charAt(indice) - '0') * (pesoInicial - indice);
    }
    int resto = soma % 11;
    return resto < 2 ? 0 : 11 - resto;
  }

  private static int calcularDigitoCnpj(String cnpj, int tamanho) {
    int soma = 0;
    for (int indice = 0; indice < tamanho; indice++) {
      int peso = (tamanho - indice - 1) % 8 + 2;
      soma += (cnpj.charAt(indice) - '0') * peso;
    }
    int resto = soma % 11;
    return resto < 2 ? 0 : 11 - resto;
  }

  private static boolean sequenciaRepetida(String documento) {
    return documento.chars().allMatch(digito -> digito == documento.charAt(0));
  }
}
