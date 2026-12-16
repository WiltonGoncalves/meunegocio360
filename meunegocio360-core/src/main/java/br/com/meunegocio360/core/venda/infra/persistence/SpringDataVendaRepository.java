package br.com.meunegocio360.core.venda.infra.persistence;

import br.com.meunegocio360.core.venda.domain.StatusVenda;
import br.com.meunegocio360.core.venda.domain.Venda;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SpringDataVendaRepository extends JpaRepository<Venda, UUID> {

  @Query(
      value =
          "select v from Venda v where v.empresaId = :empresaId "
              + "and (:status is null or v.status = :status) "
              + "and (:clienteId is null or v.clienteId = :clienteId) "
              + "and v.dataVenda >= :de and v.dataVenda <= :ate",
      countQuery =
          "select count(v) from Venda v where v.empresaId = :empresaId "
              + "and (:status is null or v.status = :status) "
              + "and (:clienteId is null or v.clienteId = :clienteId) "
              + "and v.dataVenda >= :de and v.dataVenda <= :ate")
  Page<Venda> listar(
      @Param("empresaId") UUID empresaId,
      @Param("status") StatusVenda status,
      @Param("clienteId") UUID clienteId,
      @Param("de") LocalDate de,
      @Param("ate") LocalDate ate,
      Pageable pageable);

  @Query(
      value =
          "select v from Venda v where v.empresaId = :empresaId "
              + "and (:status is null or v.status = :status) "
              + "and (:clienteId is null or v.clienteId = :clienteId) "
              + "and v.dataVenda >= :de and v.dataVenda <= :ate "
              + "and (v.numero = :numeroBusca or v.clienteId in :clienteIds)",
      countQuery =
          "select count(v) from Venda v where v.empresaId = :empresaId "
              + "and (:status is null or v.status = :status) "
              + "and (:clienteId is null or v.clienteId = :clienteId) "
              + "and v.dataVenda >= :de and v.dataVenda <= :ate "
              + "and (v.numero = :numeroBusca or v.clienteId in :clienteIds)")
  Page<Venda> listarPorNumeroOuClientes(
      @Param("empresaId") UUID empresaId,
      @Param("status") StatusVenda status,
      @Param("clienteId") UUID clienteId,
      @Param("de") LocalDate de,
      @Param("ate") LocalDate ate,
      @Param("numeroBusca") Integer numeroBusca,
      @Param("clienteIds") List<UUID> clienteIds,
      Pageable pageable);

  @Query(
      value =
          "select v from Venda v where v.empresaId = :empresaId "
              + "and (:status is null or v.status = :status) "
              + "and (:clienteId is null or v.clienteId = :clienteId) "
              + "and v.dataVenda >= :de and v.dataVenda <= :ate "
              + "and v.numero = :numeroBusca",
      countQuery =
          "select count(v) from Venda v where v.empresaId = :empresaId "
              + "and (:status is null or v.status = :status) "
              + "and (:clienteId is null or v.clienteId = :clienteId) "
              + "and v.dataVenda >= :de and v.dataVenda <= :ate "
              + "and v.numero = :numeroBusca")
  Page<Venda> listarPorNumero(
      @Param("empresaId") UUID empresaId,
      @Param("status") StatusVenda status,
      @Param("clienteId") UUID clienteId,
      @Param("de") LocalDate de,
      @Param("ate") LocalDate ate,
      @Param("numeroBusca") int numeroBusca,
      Pageable pageable);

  Optional<Venda> findByIdAndEmpresaId(UUID id, UUID empresaId);

  boolean existsByClienteId(UUID clienteId);
}
