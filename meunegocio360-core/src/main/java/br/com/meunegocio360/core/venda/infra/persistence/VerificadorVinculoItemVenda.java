package br.com.meunegocio360.core.venda.infra.persistence;

import br.com.meunegocio360.core.catalogo.domain.VerificadorVinculoItem;
import br.com.meunegocio360.core.venda.domain.VendaRepositorio;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class VerificadorVinculoItemVenda implements VerificadorVinculoItem {

  private final VendaRepositorio vendaRepositorio;

  public VerificadorVinculoItemVenda(VendaRepositorio vendaRepositorio) {
    this.vendaRepositorio = vendaRepositorio;
  }

  @Override
  public boolean possuiVinculo(UUID itemId) {
    return vendaRepositorio.existePorItemCatalogo(itemId);
  }
}
