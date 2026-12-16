package br.com.meunegocio360.core.venda.domain;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface VendaRepositorio {

  PaginaVendas listar(
      UUID empresaId,
      StatusVenda status,
      UUID clienteId,
      LocalDate de,
      LocalDate ate,
      int page,
      int size,
      String sort,
      boolean descendente);

  PaginaVendas listarPorNumeroOuClientes(
      UUID empresaId,
      StatusVenda status,
      UUID clienteId,
      LocalDate de,
      LocalDate ate,
      Integer numeroBusca,
      List<UUID> clienteIds,
      int page,
      int size,
      String sort,
      boolean descendente);

  PaginaVendas listarPorNumero(
      UUID empresaId,
      StatusVenda status,
      UUID clienteId,
      LocalDate de,
      LocalDate ate,
      int numeroBusca,
      int page,
      int size,
      String sort,
      boolean descendente);

  Optional<Venda> buscarPorIdEEmpresa(UUID id, UUID empresaId);

  Venda salvar(Venda venda);

  void excluir(Venda venda);

  boolean existePorCliente(UUID clienteId);

  boolean existePorItemCatalogo(UUID itemCatalogoId);
}
