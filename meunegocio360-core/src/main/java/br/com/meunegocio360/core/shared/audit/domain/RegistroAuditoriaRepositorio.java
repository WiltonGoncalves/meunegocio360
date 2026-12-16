package br.com.meunegocio360.core.shared.audit.domain;

import java.util.List;
import java.util.UUID;

public interface RegistroAuditoriaRepositorio {

  RegistroAuditoria salvar(RegistroAuditoria registro);

  List<RegistroAuditoria> buscarPorEntidade(UUID empresaId, String entidade, UUID entidadeId);
}
