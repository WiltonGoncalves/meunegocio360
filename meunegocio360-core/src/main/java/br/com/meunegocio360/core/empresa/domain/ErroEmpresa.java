package br.com.meunegocio360.core.empresa.domain;

public class ErroEmpresa extends RuntimeException {

  private final int status;
  private final String code;
  private final String title;

  private ErroEmpresa(int status, String code, String title, String detail) {
    super(detail);
    this.status = status;
    this.code = code;
    this.title = title;
  }

  public int getStatus() {
    return status;
  }

  public String getCode() {
    return code;
  }

  public String getTitle() {
    return title;
  }

  public static ErroEmpresa naoRegistrada() {
    return new ErroEmpresa(
        404,
        "COMPANY_NOT_REGISTERED",
        "Empresa não cadastrada",
        "Nenhuma empresa ativa foi cadastrada.");
  }

  public static ErroEmpresa cnpjDuplicado() {
    return new ErroEmpresa(
        409,
        "COMPANY_CNPJ_DUPLICATE",
        "CNPJ já cadastrado",
        "Já existe uma empresa com este CNPJ.");
  }

  public static ErroEmpresa empresaJaAtiva() {
    return new ErroEmpresa(
        409,
        "COMPANY_ALREADY_ACTIVE",
        "Já existe empresa ativa",
        "Inative a empresa atual antes de ativar outra.");
  }

  public static ErroEmpresa versaoConflito() {
    return new ErroEmpresa(
        409,
        "VERSION_CONFLICT",
        "Conflito de versão",
        "A empresa foi alterada por outra operação. Consulte os dados atuais e tente novamente.");
  }

  public static ErroEmpresa naoEncontrada() {
    return new ErroEmpresa(
        404,
        "COMPANY_NOT_FOUND",
        "Empresa não encontrada",
        "A empresa solicitada não foi encontrada.");
  }

  public static ErroEmpresa empresaNaoAtiva() {
    return new ErroEmpresa(
        422,
        "COMPANY_NOT_ACTIVE",
        "Empresa não ativa",
        "Cadastre ou reative uma empresa antes de criar dados de negócio.");
  }
}
