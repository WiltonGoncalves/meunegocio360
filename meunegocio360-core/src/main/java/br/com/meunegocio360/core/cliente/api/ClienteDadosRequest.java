package br.com.meunegocio360.core.cliente.api;

import br.com.meunegocio360.core.cliente.domain.TipoPessoa;

public interface ClienteDadosRequest {

  TipoPessoa tipoPessoa();

  String documento();
}
