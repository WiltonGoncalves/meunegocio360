package br.com.meunegocio360.core.cliente.infra.persistence;

import br.com.meunegocio360.core.cliente.domain.Cliente;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface SpringDataClienteRepository
    extends JpaRepository<Cliente, UUID>, JpaSpecificationExecutor<Cliente> {

  Optional<Cliente> findByEmpresaIdAndId(UUID empresaId, UUID id);

  Optional<Cliente> findByEmpresaIdAndDocumento(UUID empresaId, String documento);
}
