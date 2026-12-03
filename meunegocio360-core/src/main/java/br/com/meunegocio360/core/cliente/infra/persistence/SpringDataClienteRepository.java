package br.com.meunegocio360.core.cliente.infra.persistence;

import br.com.meunegocio360.core.cliente.domain.Cliente;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SpringDataClienteRepository extends JpaRepository<Cliente, UUID> {

  @Query(
      value =
          "select c from Cliente c where c.empresaId = :empresaId "
              + "and (:ativo is null or c.ativo = :ativo) "
              + "and (cast(:busca as String) is null or cast(function('unaccent', lower(c.nome)) "
              + "as String) like cast(function('unaccent', lower(concat('%', cast(:busca as String), '%'))) "
              + "as String) "
              + "or (cast(:buscaDocumento as String) is not null and c.documento "
              + "like concat('%', cast(:buscaDocumento as String), '%')))",
      countQuery =
          "select count(c) from Cliente c where c.empresaId = :empresaId "
              + "and (:ativo is null or c.ativo = :ativo) "
              + "and (cast(:busca as String) is null or cast(function('unaccent', lower(c.nome)) "
              + "as String) like cast(function('unaccent', lower(concat('%', cast(:busca as String), '%'))) "
              + "as String) "
              + "or (cast(:buscaDocumento as String) is not null and c.documento "
              + "like concat('%', cast(:buscaDocumento as String), '%')))")
  Page<Cliente> listar(
      @Param("empresaId") UUID empresaId,
      @Param("ativo") Boolean ativo,
      @Param("busca") String busca,
      @Param("buscaDocumento") String buscaDocumento,
      Pageable pageable);

  Optional<Cliente> findByIdAndEmpresaId(UUID id, UUID empresaId);

  Optional<Cliente> findByDocumentoAndEmpresaId(String documento, UUID empresaId);

  Optional<Cliente> findByDocumentoAndEmpresaIdAndIdNot(String documento, UUID empresaId, UUID id);
}
