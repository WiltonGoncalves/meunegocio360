package br.com.meunegocio360.core.cliente.application;

import br.com.meunegocio360.core.cliente.domain.TipoPessoa;

public record DadosCliente(
    TipoPessoa tipoPessoa, String nome, String documento, String email, String telefone) {}
