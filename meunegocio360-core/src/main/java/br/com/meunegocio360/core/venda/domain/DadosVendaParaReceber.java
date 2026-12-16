package br.com.meunegocio360.core.venda.domain;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record DadosVendaParaReceber(
    UUID empresaId,
    UUID vendaId,
    int numero,
    UUID clienteId,
    LocalDate dataVenda,
    BigDecimal total) {}
