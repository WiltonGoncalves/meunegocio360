package br.com.meunegocio360.core.empresa.domain;

import java.util.Optional;
import java.util.UUID;

public interface EmpresaRepositorio {

  Optional<Empresa> buscarAtiva();

  Optional<Empresa> buscarPorId(UUID id);

  boolean existeAtiva();

  boolean existePorCnpj(String cnpj);

  Empresa salvar(Empresa empresa);
}
