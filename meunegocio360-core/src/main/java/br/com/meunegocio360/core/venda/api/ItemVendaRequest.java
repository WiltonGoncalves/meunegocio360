package br.com.meunegocio360.core.venda.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.util.UUID;

public record ItemVendaRequest(
    @NotNull(message = "é obrigatório") UUID itemCatalogoId,
    @NotBlank(message = "é obrigatório")
        @Pattern(
            regexp = "\\d+(\\.\\d{1,3})?",
            message = "deve ser um decimal positivo com até 3 casas")
        String quantidade,
    @Pattern(
            regexp = "\\d+(\\.\\d{1,2})?",
            message = "deve ser um decimal não negativo com até 2 casas")
        String precoUnitario) {

  public ItemVendaRequest {
    quantidade = trim(quantidade);
    precoUnitario = trim(precoUnitario);
  }

  private static String trim(String value) {
    return value == null ? null : value.trim();
  }
}
