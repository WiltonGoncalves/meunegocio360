package br.com.meunegocio360.core.venda.domain;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record ContaReceberResumo(
    UUID id, int parcela, int totalParcelas, BigDecimal valor, LocalDate vencimento) {}
