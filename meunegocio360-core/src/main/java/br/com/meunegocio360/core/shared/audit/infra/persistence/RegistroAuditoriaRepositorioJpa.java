package br.com.meunegocio360.core.shared.audit.infra.persistence;

import br.com.meunegocio360.core.shared.audit.domain.RegistroAuditoria;
import br.com.meunegocio360.core.shared.audit.domain.RegistroAuditoriaRepositorio;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Repository;

@Repository
public class RegistroAuditoriaRepositorioJpa implements RegistroAuditoriaRepositorio {

  private final SpringDataRegistroAuditoriaRepository repository;

  public RegistroAuditoriaRepositorioJpa(SpringDataRegistroAuditoriaRepository repository) {
    this.repository = repository;
  }

  @Override
  public RegistroAuditoria salvar(RegistroAuditoria registro) {
    return repository.saveAndFlush(registro);
  }

  @Override
  public List<RegistroAuditoria> buscarPorEntidade(
      UUID empresaId, String entidade, UUID entidadeId) {
    return repository.findAllByEmpresaIdAndEntidadeAndEntidadeIdOrderByOcorridoEmAsc(
        empresaId, entidade, entidadeId);
  }
}
