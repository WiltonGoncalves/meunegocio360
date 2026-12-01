package br.com.meunegocio360.core.empresa.infra.persistence;

import br.com.meunegocio360.core.empresa.domain.Empresa;
import br.com.meunegocio360.core.empresa.domain.EmpresaRepositorio;
import br.com.meunegocio360.core.empresa.domain.ErroEmpresa;
import java.util.Optional;
import java.util.UUID;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;

@Repository
public class EmpresaRepositorioJpa implements EmpresaRepositorio {

  private final SpringDataEmpresaRepository repository;

  public EmpresaRepositorioJpa(SpringDataEmpresaRepository repository) {
    this.repository = repository;
  }

  @Override
  public Optional<Empresa> buscarAtiva() {
    return repository.findFirstByAtivaTrue();
  }

  @Override
  public Optional<Empresa> buscarPorId(UUID id) {
    return repository.findById(id);
  }

  @Override
  public boolean existeAtiva() {
    return repository.existsByAtivaTrue();
  }

  @Override
  public boolean existePorCnpj(String cnpj) {
    return repository.existsByCnpj(cnpj);
  }

  @Override
  public Empresa salvar(Empresa empresa) {
    try {
      return repository.saveAndFlush(empresa);
    } catch (DataIntegrityViolationException exception) {
      String causa = exception.getMostSpecificCause().getMessage();
      if (causa != null && causa.contains("uk_empresa_cnpj")) {
        throw ErroEmpresa.cnpjDuplicado();
      }
      if (causa != null && causa.contains("uk_empresa_ativa_unica")) {
        throw ErroEmpresa.empresaJaAtiva();
      }
      throw exception;
    }
  }
}
