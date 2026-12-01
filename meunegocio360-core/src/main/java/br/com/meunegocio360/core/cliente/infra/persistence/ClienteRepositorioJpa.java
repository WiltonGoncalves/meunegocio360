package br.com.meunegocio360.core.cliente.infra.persistence;

import br.com.meunegocio360.core.cliente.domain.Cliente;
import br.com.meunegocio360.core.cliente.domain.ClienteRepositorio;
import br.com.meunegocio360.core.cliente.domain.ErroCliente;
import br.com.meunegocio360.core.cliente.domain.SituacaoCliente;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;

@Repository
public class ClienteRepositorioJpa implements ClienteRepositorio {

  private final SpringDataClienteRepository repository;

  public ClienteRepositorioJpa(SpringDataClienteRepository repository) {
    this.repository = repository;
  }

  @Override
  public Page<Cliente> listar(
      UUID empresaId,
      String termoNome,
      String termoDocumento,
      SituacaoCliente situacao,
      Pageable pageable) {
    return repository.findAll(
        especificacao(empresaId, termoNome, termoDocumento, situacao), pageable);
  }

  @Override
  public Optional<Cliente> buscarPorId(UUID empresaId, UUID clienteId) {
    return repository.findByEmpresaIdAndId(empresaId, clienteId);
  }

  @Override
  public Optional<Cliente> buscarPorDocumento(UUID empresaId, String documento) {
    return repository.findByEmpresaIdAndDocumento(empresaId, documento);
  }

  @Override
  public Cliente salvar(Cliente cliente) {
    try {
      return repository.saveAndFlush(cliente);
    } catch (DataIntegrityViolationException exception) {
      String causa = exception.getMostSpecificCause().getMessage();
      if (causa != null && causa.contains("uk_cliente_empresa_documento")) {
        throw ErroCliente.documentoDuplicado();
      }
      throw exception;
    }
  }

  @Override
  public void excluir(Cliente cliente) {
    repository.delete(cliente);
    repository.flush();
  }

  private static Specification<Cliente> especificacao(
      UUID empresaId, String termoNome, String termoDocumento, SituacaoCliente situacao) {
    return (root, query, builder) -> {
      List<Predicate> predicados = new ArrayList<>();
      predicados.add(builder.equal(root.get("empresaId"), empresaId));
      if (situacao != SituacaoCliente.TODOS) {
        predicados.add(builder.equal(root.get("ativo"), situacao == SituacaoCliente.ATIVO));
      }
      if (termoNome != null) {
        String termoEscapado = escaparLike(termoNome.toLowerCase(Locale.ROOT));
        Predicate porNome =
            builder.like(builder.lower(root.get("nome")), "%" + termoEscapado + "%", '!');
        Predicate porDocumento =
            termoDocumento == null || termoDocumento.isBlank()
                ? builder.disjunction()
                : builder.like(root.get("documento"), "%" + termoDocumento + "%");
        predicados.add(builder.or(porNome, porDocumento));
      }
      return builder.and(predicados.toArray(Predicate[]::new));
    };
  }

  private static String escaparLike(String termo) {
    return termo.replace("!", "!!").replace("%", "!%").replace("_", "!_");
  }
}
