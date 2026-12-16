package br.com.meunegocio360.core.venda.api;

import java.util.UUID;

public record ClienteVendaResponse(UUID id, String nome, String documento) {}
