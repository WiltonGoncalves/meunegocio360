package br.com.meunegocio360.core.venda.api;

import br.com.meunegocio360.core.venda.domain.TipoItemVenda;
import java.util.UUID;

public record ItemVendaResponse(
    UUID id,
    UUID itemCatalogoId,
    String codigo,
    String nome,
    TipoItemVenda tipo,
    String unidade,
    String quantidade,
    String precoUnitario,
    String total) {}
