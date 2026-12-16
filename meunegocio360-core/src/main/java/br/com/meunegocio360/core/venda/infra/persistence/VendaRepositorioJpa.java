package br.com.meunegocio360.core.venda.infra.persistence;

import br.com.meunegocio360.core.venda.domain.PaginaVendas;
import br.com.meunegocio360.core.venda.domain.StatusVenda;
import br.com.meunegocio360.core.venda.domain.Venda;
import br.com.meunegocio360.core.venda.domain.VendaRepositorio;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

@Repository
public class VendaRepositorioJpa implements VendaRepositorio {

  private final SpringDataVendaRepository vendaRepository;
  private final SpringDataItemVendaRepository itemRepository;

  public VendaRepositorioJpa(
      SpringDataVendaRepository vendaRepository, SpringDataItemVendaRepository itemRepository) {
    this.vendaRepository = vendaRepository;
    this.itemRepository = itemRepository;
  }

  @Override
  public PaginaVendas listar(
      UUID empresaId,
      StatusVenda status,
      UUID clienteId,
      LocalDate de,
      LocalDate ate,
      int page,
      int size,
      String sort,
      boolean descendente) {
    return pagina(
        vendaRepository.listar(
            empresaId,
            statusParaConsulta(status),
            clienteId,
            de,
            ate,
            pageRequest(page, size, sort, descendente)));
  }

  @Override
  public PaginaVendas listarPorNumeroOuClientes(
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
      boolean descendente) {
    return pagina(
        vendaRepository.listarPorNumeroOuClientes(
            empresaId,
            statusParaConsulta(status),
            clienteId,
            de,
            ate,
            numeroBusca,
            clienteIds,
            pageRequest(page, size, sort, descendente)));
  }

  @Override
  public PaginaVendas listarPorNumero(
      UUID empresaId,
      StatusVenda status,
      UUID clienteId,
      LocalDate de,
      LocalDate ate,
      int numeroBusca,
      int page,
      int size,
      String sort,
      boolean descendente) {
    return pagina(
        vendaRepository.listarPorNumero(
            empresaId,
            statusParaConsulta(status),
            clienteId,
            de,
            ate,
            numeroBusca,
            pageRequest(page, size, sort, descendente)));
  }

  @Override
  public Optional<Venda> buscarPorIdEEmpresa(UUID id, UUID empresaId) {
    return vendaRepository.findByIdAndEmpresaId(id, empresaId);
  }

  @Override
  public Venda salvar(Venda venda) {
    return vendaRepository.saveAndFlush(venda);
  }

  @Override
  public void excluir(Venda venda) {
    vendaRepository.delete(venda);
  }

  @Override
  public boolean existePorCliente(UUID clienteId) {
    return vendaRepository.existsByClienteId(clienteId);
  }

  @Override
  public boolean existePorItemCatalogo(UUID itemCatalogoId) {
    return itemRepository.existsByItemCatalogoId(itemCatalogoId);
  }

  private static PaginaVendas pagina(Page<Venda> resultado) {
    return new PaginaVendas(
        resultado.getContent(),
        resultado.getNumber(),
        resultado.getSize(),
        resultado.getTotalElements(),
        resultado.getTotalPages());
  }

  private static PageRequest pageRequest(int page, int size, String sort, boolean descendente) {
    Sort.Direction direction = descendente ? Sort.Direction.DESC : Sort.Direction.ASC;
    return PageRequest.of(page, size, Sort.by(direction, sort));
  }

  private static StatusVenda statusParaConsulta(StatusVenda status) {
    return status == StatusVenda.TODAS ? null : status;
  }
}
