package br.com.meunegocio360.core.venda.api;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.time.LocalDate;

public record ConfirmarVendaRequest(
    @NotNull(message = "é obrigatória") @PositiveOrZero(message = "deve ser maior ou igual a zero")
        Long versao,
    @Min(value = 1, message = "deve ser no mínimo 1")
        @Max(value = 12, message = "deve ser no máximo 12")
        Integer parcelas,
    LocalDate primeiroVencimento) {}
