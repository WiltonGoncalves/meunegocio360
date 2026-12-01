package br.com.meunegocio360.core.cliente.api;

import br.com.meunegocio360.core.cliente.application.DadosCliente;
import br.com.meunegocio360.core.cliente.domain.TipoPessoa;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

@DocumentoClienteValido
public record AtualizacaoClienteRequest(
    @NotNull TipoPessoa tipoPessoa,
    @NotBlank @Size(min = 2, max = 150) String nome,
    @NotBlank @Size(min = 11, max = 14) String documento,
    @Email @Size(max = 160) String email,
    @Pattern(regexp = "\\d{10,11}") String telefone,
    @NotNull @PositiveOrZero Long versao)
    implements ClienteDadosRequest {

  public AtualizacaoClienteRequest {
    nome = NormalizadorClienteRequest.obrigatorio(nome);
    documento = NormalizadorClienteRequest.documento(documento);
    email = NormalizadorClienteRequest.opcional(email);
    telefone = NormalizadorClienteRequest.opcional(telefone);
  }

  public DadosCliente paraDadosCliente() {
    return new DadosCliente(tipoPessoa, nome, documento, email, telefone);
  }
}
