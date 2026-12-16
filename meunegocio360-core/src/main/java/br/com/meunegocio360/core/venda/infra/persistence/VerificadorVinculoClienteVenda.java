package br.com.meunegocio360.core.venda.infra.persistence;

import br.com.meunegocio360.core.cliente.domain.VerificadorVinculoCliente;
import br.com.meunegocio360.core.venda.domain.VendaRepositorio;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class VerificadorVinculoClienteVenda implements VerificadorVinculoCliente {

  private final VendaRepositorio vendaRepositorio;

  public VerificadorVinculoClienteVenda(VendaRepositorio vendaRepositorio) {
    this.vendaRepositorio = vendaRepositorio;
  }

  @Override
  public boolean possuiVinculo(UUID clienteId) {
    return vendaRepositorio.existePorCliente(clienteId);
  }
}
