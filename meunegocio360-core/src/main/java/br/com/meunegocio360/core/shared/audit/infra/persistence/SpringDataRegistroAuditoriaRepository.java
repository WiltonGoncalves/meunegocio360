package br.com.meunegocio360.core.shared.audit.infra.persistence;

import br.com.meunegocio360.core.shared.audit.domain.RegistroAuditoria;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataRegistroAuditoriaRepository
    extends JpaRepository<RegistroAuditoria, UUID> {

  List<RegistroAuditoria> findAllByEmpresaIdAndEntidadeAndEntidadeIdOrderByOcorridoEmAsc(
      UUID empresaId, String entidade, UUID entidadeId);
}
