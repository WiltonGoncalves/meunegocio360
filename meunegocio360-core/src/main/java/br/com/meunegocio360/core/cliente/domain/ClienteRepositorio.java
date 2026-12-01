package br.com.meunegocio360.core.cliente.domain;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ClienteRepositorio {

  Page<Cliente> listar(
      UUID empresaId,
      String termoNome,
      String termoDocumento,
      SituacaoCliente situacao,
      Pageable pageable);

  Optional<Cliente> buscarPorId(UUID empresaId, UUID clienteId);

  Optional<Cliente> buscarPorDocumento(UUID empresaId, String documento);

  Cliente salvar(Cliente cliente);

  void excluir(Cliente cliente);
}
