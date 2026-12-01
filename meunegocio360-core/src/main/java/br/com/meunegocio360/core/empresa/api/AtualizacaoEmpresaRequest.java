package br.com.meunegocio360.core.empresa.api;

import br.com.meunegocio360.core.empresa.application.DadosEmpresa;
import br.com.meunegocio360.core.shared.validation.CnpjValido;
import br.com.meunegocio360.core.shared.validation.FusoHorarioValido;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record AtualizacaoEmpresaRequest(
    @NotBlank @Size(min = 3, max = 150) String razaoSocial,
    @Size(max = 150) String nomeFantasia,
    @NotBlank @CnpjValido String cnpj,
    @Email @Size(max = 160) String email,
    @Pattern(regexp = "\\d{10,11}") String telefone,
    @FusoHorarioValido @Size(max = 50) String fusoHorario,
    @Pattern(regexp = "BRL") String moeda,
    @PositiveOrZero long versao) {

  public AtualizacaoEmpresaRequest {
    razaoSocial = NormalizadorEmpresaRequest.obrigatorio(razaoSocial);
    nomeFantasia = NormalizadorEmpresaRequest.opcional(nomeFantasia);
    cnpj = NormalizadorEmpresaRequest.obrigatorio(cnpj);
    email = NormalizadorEmpresaRequest.opcional(email);
    telefone = NormalizadorEmpresaRequest.opcional(telefone);
    fusoHorario = NormalizadorEmpresaRequest.opcional(fusoHorario);
    moeda = NormalizadorEmpresaRequest.opcional(moeda);
  }

  public DadosEmpresa paraDadosEmpresa() {
    return new DadosEmpresa(razaoSocial, nomeFantasia, cnpj, email, telefone, fusoHorario, moeda);
  }
}
