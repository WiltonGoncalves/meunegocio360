package br.com.meunegocio360.core.cliente.application;

import br.com.meunegocio360.core.cliente.domain.Cliente;
import br.com.meunegocio360.core.cliente.domain.ClienteRepositorio;
import br.com.meunegocio360.core.cliente.domain.ErroCliente;
import br.com.meunegocio360.core.cliente.domain.SituacaoCliente;
import br.com.meunegocio360.core.cliente.domain.VerificadorVinculoCliente;
import br.com.meunegocio360.core.empresa.application.EmpresaAtiva;
import java.time.Clock;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ClienteService {

  private static final int TAMANHO_MAXIMO = 100;
  private static final List<String> CAMPOS_ORDENAVEIS = List.of("nome", "criadoEm");

  private final ClienteRepositorio clienteRepositorio;
  private final EmpresaAtiva empresaAtiva;
  private final List<VerificadorVinculoCliente> verificadoresVinculo;
  private final Clock clock;

  public ClienteService(
      ClienteRepositorio clienteRepositorio,
      EmpresaAtiva empresaAtiva,
      List<VerificadorVinculoCliente> verificadoresVinculo,
      Clock clock) {
    this.clienteRepositorio = clienteRepositorio;
    this.empresaAtiva = empresaAtiva;
    this.verificadoresVinculo = verificadoresVinculo;
    this.clock = clock;
  }

  @Transactional(readOnly = true)
  public Page<Cliente> listar(String q, String situacao, int page, int size, String sort) {
    UUID empresaId = empresaAtiva.obterId();
    validarPaginacao(page, size, sort);
    SituacaoCliente filtro = interpretarSituacao(situacao);
    String termo = q == null || q.isBlank() ? null : q.trim();
    if (termo != null && termo.length() > 150) {
      throw ErroCliente.parametroInvalido("q", "deve conter no máximo 150 caracteres");
    }
    String termoDocumento = termo == null ? null : termo.replaceAll("\\D", "");
    Pageable pageable =
        PageRequest.of(
            page, size, Sort.by(Sort.Direction.ASC, sort).and(Sort.by(Sort.Direction.ASC, "id")));
    return clienteRepositorio.listar(empresaId, termo, termoDocumento, filtro, pageable);
  }

  @Transactional(readOnly = true)
  public Cliente buscar(UUID id) {
    return clienteRepositorio
        .buscarPorId(empresaAtiva.obterId(), id)
        .orElseThrow(ErroCliente::clienteNaoEncontrado);
  }

  @Transactional
  public Cliente cadastrar(DadosCliente dados) {
    UUID empresaId = empresaAtiva.obterId();
    if (clienteRepositorio.buscarPorDocumento(empresaId, dados.documento()).isPresent()) {
      throw ErroCliente.documentoDuplicado();
    }
    return clienteRepositorio.salvar(
        new Cliente(
            empresaId,
            dados.tipoPessoa(),
            dados.nome(),
            dados.documento(),
            dados.email(),
            dados.telefone(),
            clock.instant()));
  }

  @Transactional
  public Cliente atualizar(UUID id, DadosCliente dados, long versao) {
    Cliente cliente = buscarDaEmpresa(id);
    validarVersao(cliente, versao);
    if (!cliente.getDocumento().equals(dados.documento())
        && clienteRepositorio
            .buscarPorDocumento(cliente.getEmpresaId(), dados.documento())
            .isPresent()) {
      throw ErroCliente.documentoDuplicado();
    }
    cliente.atualizar(
        dados.tipoPessoa(),
        dados.nome(),
        dados.documento(),
        dados.email(),
        dados.telefone(),
        clock.instant());
    return clienteRepositorio.salvar(cliente);
  }

  @Transactional
  public Cliente alterarSituacao(UUID id, boolean ativo, long versao) {
    Cliente cliente = buscarDaEmpresa(id);
    validarVersao(cliente, versao);
    if (cliente.isAtivo() != ativo) {
      cliente.alterarSituacao(ativo, clock.instant());
    }
    return clienteRepositorio.salvar(cliente);
  }

  @Transactional
  public void excluir(UUID id) {
    Cliente cliente = buscarDaEmpresa(id);
    if (verificadoresVinculo.stream().anyMatch(verificador -> verificador.possuiVinculo(id))) {
      throw ErroCliente.clienteComHistorico();
    }
    clienteRepositorio.excluir(cliente);
  }

  private Cliente buscarDaEmpresa(UUID id) {
    return clienteRepositorio
        .buscarPorId(empresaAtiva.obterId(), id)
        .orElseThrow(ErroCliente::clienteNaoEncontrado);
  }

  private static SituacaoCliente interpretarSituacao(String situacao) {
    if (situacao == null) {
      throw ErroCliente.parametroInvalido("situacao", "deve ser ATIVO, INATIVO ou TODOS");
    }
    try {
      return SituacaoCliente.valueOf(situacao.trim().toUpperCase(Locale.ROOT));
    } catch (IllegalArgumentException exception) {
      throw ErroCliente.parametroInvalido("situacao", "deve ser ATIVO, INATIVO ou TODOS");
    }
  }

  private static void validarPaginacao(int page, int size, String sort) {
    if (page < 0) {
      throw ErroCliente.parametroInvalido("page", "deve ser maior ou igual a 0");
    }
    if (size < 1 || size > TAMANHO_MAXIMO) {
      throw ErroCliente.parametroInvalido("size", "deve estar entre 1 e " + TAMANHO_MAXIMO);
    }
    if (sort == null || !CAMPOS_ORDENAVEIS.contains(sort)) {
      throw ErroCliente.parametroInvalido("sort", "deve ser nome ou criadoEm");
    }
  }

  private static void validarVersao(Cliente cliente, long versao) {
    if (cliente.getVersao() != versao) {
      throw ErroCliente.versaoConflito();
    }
  }
}
