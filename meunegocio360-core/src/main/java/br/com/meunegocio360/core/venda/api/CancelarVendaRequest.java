package br.com.meunegocio360.core.venda.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record CancelarVendaRequest(
    @NotNull(message = "é obrigatória") @PositiveOrZero(message = "deve ser maior ou igual a zero")
        Long versao,
    @NotBlank(message = "é obrigatório")
        @Size(min = 5, max = 300, message = "deve conter de 5 a 300 caracteres")
        String motivo) {}
