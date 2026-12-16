package br.com.meunegocio360.core.venda.application;

import br.com.meunegocio360.core.auth.application.AuthService;
import br.com.meunegocio360.core.auth.application.AuthService.UsuarioResumo;
import br.com.meunegocio360.core.catalogo.api.ItemCatalogoResponse;
import br.com.meunegocio360.core.catalogo.application.ItemCatalogoService;
import br.com.meunegocio360.core.cliente.api.ClienteResponse;
import br.com.meunegocio360.core.cliente.application.ClienteService;
import br.com.meunegocio360.core.cliente.domain.SituacaoCliente;
import br.com.meunegocio360.core.empresa.api.EmpresaResponse;
import br.com.meunegocio360.core.empresa.application.EmpresaAtiva;
import br.com.meunegocio360.core.empresa.application.EmpresaService;
import br.com.meunegocio360.core.shared.audit.domain.RegistroAuditoria;
import br.com.meunegocio360.core.shared.audit.domain.RegistroAuditoriaRepositorio;
import br.com.meunegocio360.core.shared.error.ErroDeNegocio;
import br.com.meunegocio360.core.shared.error.ProblemResponse;
import br.com.meunegocio360.core.shared.numbering.domain.ContadorNumeracaoRepositorio;
import br.com.meunegocio360.core.venda.api.AtualizarVendaRequest;
import br.com.meunegocio360.core.venda.api.CancelarVendaRequest;
import br.com.meunegocio360.core.venda.api.ClienteVendaResponse;
import br.com.meunegocio360.core.venda.api.ConfirmarVendaRequest;
import br.com.meunegocio360.core.venda.api.ContaReceberVendaResponse;
import br.com.meunegocio360.core.venda.api.HistoricoVendaResponse;
import br.com.meunegocio360.core.venda.api.ItemVendaRequest;
import br.com.meunegocio360.core.venda.api.ItemVendaResponse;
import br.com.meunegocio360.core.venda.api.PaginaVendasResponse;
import br.com.meunegocio360.core.venda.api.UsuarioVendaResponse;
import br.com.meunegocio360.core.venda.api.VendaRequest;
import br.com.meunegocio360.core.venda.api.VendaResponse;
import br.com.meunegocio360.core.venda.domain.ContaReceberResumo;
import br.com.meunegocio360.core.venda.domain.ContasReceberDaVenda;
import br.com.meunegocio360.core.venda.domain.DadosVendaParaReceber;
import br.com.meunegocio360.core.venda.domain.ItemVenda;
import br.com.meunegocio360.core.venda.domain.PaginaVendas;
import br.com.meunegocio360.core.venda.domain.ParcelaVenda;
import br.com.meunegocio360.core.venda.domain.StatusVenda;
import br.com.meunegocio360.core.venda.domain.TipoItemVenda;
import br.com.meunegocio360.core.venda.domain.Venda;
import br.com.meunegocio360.core.venda.domain.VendaRepositorio;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.Normalizer;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class VendaService {

  private static final String ENTIDADE_AUDITORIA = "VENDA";
  private static final BigDecimal QUANTIDADE_MAXIMA = new BigDecimal("999999.999");
  private static final BigDecimal VALOR_MAXIMO = new BigDecimal("9999999999.99");
  private static final BigDecimal ZERO_MOEDA = new BigDecimal("0.00");

  private final VendaRepositorio vendaRepositorio;
  private final EmpresaAtiva empresaAtiva;
  private final EmpresaService empresaService;
  private final ClienteService clienteService;
  private final ItemCatalogoService itemCatalogoService;
  private final AuthService authService;
  private final ContadorNumeracaoRepositorio contadorNumeracaoRepositorio;
  private final RegistroAuditoriaRepositorio registroAuditoriaRepositorio;
  private final List<ContasReceberDaVenda> contasReceberDaVenda;
  private final Clock clock;

  public VendaService(
      VendaRepositorio vendaRepositorio,
      EmpresaAtiva empresaAtiva,
      EmpresaService empresaService,
      ClienteService clienteService,
      ItemCatalogoService itemCatalogoService,
      AuthService authService,
      ContadorNumeracaoRepositorio contadorNumeracaoRepositorio,
      RegistroAuditoriaRepositorio registroAuditoriaRepositorio,
      List<ContasReceberDaVenda> contasReceberDaVenda,
      Clock clock) {
    this.vendaRepositorio = vendaRepositorio;
    this.empresaAtiva = empresaAtiva;
    this.empresaService = empresaService;
    this.clienteService = clienteService;
    this.itemCatalogoService = itemCatalogoService;
    this.authService = authService;
    this.contadorNumeracaoRepositorio = contadorNumeracaoRepositorio;
    this.registroAuditoriaRepositorio = registroAuditoriaRepositorio;
    this.contasReceberDaVenda = contasReceberDaVenda;
    this.clock = clock;
  }

  @Transactional
  public VendaResponse criar(VendaRequest request) {
    UUID empresaId = empresaAtiva.obterId();
    validarClienteAtivo(request.clienteId());
    LocalDate dataVenda = request.dataVenda() == null ? hojeNaEmpresa() : request.dataVenda();
    Instant agora = clock.instant();
    Venda venda =
        new Venda(
            empresaId, request.clienteId(), dataVenda, trimOuNulo(request.observacao()), agora);
    ItensCalculados itens = criarItens(venda, empresaId, request.itens(), agora);
    venda.atualizarRascunho(
        request.clienteId(),
        dataVenda,
        trimOuNulo(request.observacao()),
        itens.itens(),
        itens.total(),
        agora);
    return resposta(salvar(venda), empresaId);
  }

  @Transactional(readOnly = true)
  public VendaResponse consultar(UUID id) {
    UUID empresaId = empresaAtiva.obterId();
    return resposta(buscarPorId(id, empresaId), empresaId);
  }

  @Transactional(readOnly = true)
  public PaginaVendasResponse listar(
      String q,
      StatusVenda status,
      UUID clienteId,
      LocalDate de,
      LocalDate ate,
      int page,
      int size,
      String sort) {
    UUID empresaId = empresaAtiva.obterId();
    Ordenacao ordenacao = validarListagem(page, size, sort, de, ate);
    LocalDate dataDe = de == null ? LocalDate.of(1, 1, 1) : de;
    LocalDate dataAte = ate == null ? LocalDate.of(9999, 12, 31) : ate;
    String busca = normalizarBusca(q);
    PaginaVendas resultado;
    if (busca == null) {
      resultado =
          vendaRepositorio.listar(
              empresaId,
              status,
              clienteId,
              dataDe,
              dataAte,
              page,
              size,
              ordenacao.campo(),
              ordenacao.descendente());
    } else {
      Integer numero = numeroBusca(busca);
      List<UUID> clientes = clientesPorNome(busca);
      if (clientes.isEmpty() && numero == null) {
        resultado = new PaginaVendas(List.of(), page, size, 0, 0);
      } else if (clientes.isEmpty()) {
        resultado =
            vendaRepositorio.listarPorNumero(
                empresaId,
                status,
                clienteId,
                dataDe,
                dataAte,
                numero,
                page,
                size,
                ordenacao.campo(),
                ordenacao.descendente());
      } else {
        resultado =
            vendaRepositorio.listarPorNumeroOuClientes(
                empresaId,
                status,
                clienteId,
                dataDe,
                dataAte,
                numero,
                clientes,
                page,
                size,
                ordenacao.campo(),
                ordenacao.descendente());
      }
    }

    return new PaginaVendasResponse(
        resultado.content().stream().map(venda -> resposta(venda, empresaId)).toList(),
        resultado.page(),
        resultado.size(),
        resultado.totalElements(),
        resultado.totalPages());
  }

  @Transactional
  public VendaResponse atualizar(UUID id, AtualizarVendaRequest request) {
    UUID empresaId = empresaAtiva.obterId();
    Venda venda = buscarPorId(id, empresaId);
    validarVersao(venda, request.versao());
    validarRascunho(venda);
    validarClienteAtivo(request.clienteId());
    LocalDate dataVenda = request.dataVenda() == null ? hojeNaEmpresa() : request.dataVenda();
    Instant agora = clock.instant();
    ItensCalculados itens = criarItens(venda, empresaId, request.itens(), agora);
    venda.atualizarRascunho(
        request.clienteId(),
        dataVenda,
        trimOuNulo(request.observacao()),
        itens.itens(),
        itens.total(),
        agora);
    return resposta(salvar(venda), empresaId);
  }

  @Transactional
  public void excluir(UUID id) {
    Venda venda = buscarPorId(id, empresaAtiva.obterId());
    validarRascunho(venda);
    vendaRepositorio.excluir(venda);
  }

  @Transactional
  public VendaResponse confirmar(UUID id, ConfirmarVendaRequest request, UUID usuarioId) {
    UUID empresaId = empresaAtiva.obterId();
    Venda venda = buscarPorId(id, empresaId);
    validarVersao(venda, request.versao());
    validarRascunho(venda);
    if (venda.getItens().isEmpty()) {
      throw erro(
          422,
          "SALE_WITHOUT_ITEMS",
          "Venda sem itens",
          "Inclua ao menos um item antes de confirmar a venda.");
    }
    if (venda.getTotal().compareTo(BigDecimal.ZERO) <= 0) {
      throw erro(
          422,
          "SALE_TOTAL_ZERO",
          "Total da venda zerado",
          "A venda precisa ter total maior que zero para ser confirmada.");
    }
    validarClienteAtivo(venda.getClienteId());
    validarItensAtivos(venda.getItens());

    int parcelas = request.parcelas() == null ? 1 : request.parcelas();
    if (parcelas < 1 || parcelas > 12) {
      throw erro(400, "VALIDATION_ERROR", "Dados inválidos", "parcelas deve estar entre 1 e 12.");
    }
    LocalDate primeiroVencimento =
        request.primeiroVencimento() == null ? venda.getDataVenda() : request.primeiroVencimento();
    if (primeiroVencimento.isBefore(venda.getDataVenda())) {
      throw erro(
          400,
          "VALIDATION_ERROR",
          "Dados inválidos",
          "primeiroVencimento não pode ser anterior a dataVenda.");
    }

    Instant agora = clock.instant();
    int numero = contadorNumeracaoRepositorio.proximoNumero(empresaId, "VENDA");
    venda.confirmar(numero, usuarioId, agora);
    Venda confirmada = salvar(venda);
    registroAuditoriaRepositorio.salvar(
        new RegistroAuditoria(
            empresaId,
            ENTIDADE_AUDITORIA,
            venda.getId(),
            "VENDA_CONFIRMADA",
            usuarioId,
            agora,
            null));

    List<ParcelaVenda> cronograma =
        calcularParcelas(venda.getTotal(), parcelas, primeiroVencimento);
    DadosVendaParaReceber dadosVenda =
        new DadosVendaParaReceber(
            empresaId,
            venda.getId(),
            numero,
            venda.getClienteId(),
            venda.getDataVenda(),
            venda.getTotal());
    List<ContaReceberResumo> contasGeradas = new ArrayList<>();
    for (ContasReceberDaVenda contas : contasReceberDaVenda) {
      contasGeradas.addAll(contas.gerar(dadosVenda, cronograma));
    }
    if (!contasReceberDaVenda.isEmpty() && contasGeradas.isEmpty()) {
      throw new IllegalStateException(
          "A implementação de contas a receber não gerou parcelas para a venda confirmada.");
    }
    return resposta(confirmada, empresaId);
  }

  @Transactional
  public VendaResponse cancelar(UUID id, CancelarVendaRequest request, UUID usuarioId) {
    UUID empresaId = empresaAtiva.obterId();
    Venda venda = buscarPorId(id, empresaId);
    validarVersao(venda, request.versao());
    if (venda.getStatus() != StatusVenda.CONFIRMADA) {
      throw statusInvalido();
    }
    String motivo = request.motivo().trim();
    if (motivo.length() < 5 || motivo.length() > 300) {
      throw erro(
          400,
          "VALIDATION_ERROR",
          "Dados inválidos",
          "motivo deve conter entre 5 e 300 caracteres após remover espaços externos.");
    }
    for (ContasReceberDaVenda contas : contasReceberDaVenda) {
      if (contas.possuiContaPaga(empresaId, venda.getId())) {
        throw erro(
            422,
            "SALE_HAS_PAID_RECEIVABLES",
            "Venda com conta recebida",
            "A venda possui uma conta a receber paga. Estorne a baixa antes de cancelar.");
      }
    }

    Instant agora = clock.instant();
    venda.cancelar(usuarioId, motivo, agora);
    Venda cancelada = salvar(venda);
    registroAuditoriaRepositorio.salvar(
        new RegistroAuditoria(
            empresaId,
            ENTIDADE_AUDITORIA,
            venda.getId(),
            "VENDA_CANCELADA",
            usuarioId,
            agora,
            motivo));
    for (ContasReceberDaVenda contas : contasReceberDaVenda) {
      contas.cancelarEmAberto(empresaId, venda.getId(), agora);
    }
    return resposta(cancelada, empresaId);
  }

  private ItensCalculados criarItens(
      Venda venda, UUID empresaId, List<ItemVendaRequest> requisitados, Instant agora) {
    List<ItemVendaRequest> entradas = requisitados == null ? List.of() : requisitados;
    if (entradas.size() > 100) {
      throw erro(
          400, "VALIDATION_ERROR", "Dados inválidos", "A venda pode conter no máximo 100 itens.");
    }
    List<ItemVenda> itens = new ArrayList<>();
    BigDecimal totalVenda = ZERO_MOEDA;
    Map<UUID, ItemCatalogoResponse> catalogo = new HashMap<>();
    for (int indice = 0; indice < entradas.size(); indice++) {
      ItemVendaRequest entrada = entradas.get(indice);
      int indiceLinha = indice;
      ItemCatalogoResponse itemCatalogo =
          catalogo.computeIfAbsent(
              entrada.itemCatalogoId(), itemId -> buscarItemAtivo(itemId, indiceLinha));
      BigDecimal quantidade = quantidade(entrada.quantidade(), indice);
      BigDecimal precoUnitario =
          entrada.precoUnitario() == null
              ? new BigDecimal(itemCatalogo.preco())
              : precoUnitario(entrada.precoUnitario(), indice);
      BigDecimal totalItem = quantidade.multiply(precoUnitario).setScale(2, RoundingMode.HALF_UP);
      validarLimiteTotal(totalItem, indice);
      totalVenda = totalVenda.add(totalItem);
      validarLimiteTotal(totalVenda, null);
      itens.add(
          new ItemVenda(
              empresaId,
              venda,
              itemCatalogo.id(),
              (short) indice,
              itemCatalogo.codigo(),
              itemCatalogo.nome(),
              TipoItemVenda.valueOf(itemCatalogo.tipo().name()),
              itemCatalogo.unidade(),
              quantidade.setScale(3, RoundingMode.UNNECESSARY),
              precoUnitario.setScale(2, RoundingMode.UNNECESSARY),
              totalItem,
              agora));
    }
    return new ItensCalculados(itens, totalVenda.setScale(2, RoundingMode.UNNECESSARY));
  }

  private ItemCatalogoResponse buscarItemAtivo(UUID id, int indice) {
    ItemCatalogoResponse item;
    try {
      item = itemCatalogoService.consultar(id);
    } catch (ErroDeNegocio erro) {
      if ("ITEM_NOT_FOUND".equals(erro.getCode())) {
        throw itemInvalido(indice);
      }
      throw erro;
    }
    if (!item.ativo()) {
      throw itemInvalido(indice);
    }
    return item;
  }

  private void validarItensAtivos(List<ItemVenda> itens) {
    for (ItemVenda item : itens) {
      buscarItemAtivo(item.getItemCatalogoId(), item.getOrdem());
    }
  }

  private ClienteResponse buscarCliente(UUID id) {
    try {
      return clienteService.consultar(id);
    } catch (ErroDeNegocio erro) {
      if ("CUSTOMER_NOT_FOUND".equals(erro.getCode())) {
        throw clienteInvalido();
      }
      throw erro;
    }
  }

  private void validarClienteAtivo(UUID id) {
    if (!buscarCliente(id).ativo()) {
      throw clienteInvalido();
    }
  }

  private List<UUID> clientesPorNome(String busca) {
    String buscaNormalizada = normalizarBusca(busca);
    List<UUID> ids = new ArrayList<>();
    int pagina = 0;
    int totalPaginas;
    do {
      var clientes = clienteService.listar(null, SituacaoCliente.TODOS, pagina, 100, "nome");
      clientes.content().stream()
          .filter(cliente -> normalizarBusca(cliente.nome()).contains(buscaNormalizada))
          .map(ClienteResponse::id)
          .forEach(ids::add);
      totalPaginas = clientes.totalPages();
      pagina++;
    } while (pagina < totalPaginas);
    return ids;
  }

  private VendaResponse resposta(Venda venda, UUID empresaId) {
    ClienteResponse cliente = buscarCliente(venda.getClienteId());
    Map<UUID, UsuarioResumo> usuarios = new HashMap<>();
    UsuarioVendaResponse confirmadaPor =
        venda.getConfirmadaPor() == null ? null : usuario(venda.getConfirmadaPor(), usuarios);
    UsuarioVendaResponse canceladaPor =
        venda.getCanceladaPor() == null ? null : usuario(venda.getCanceladaPor(), usuarios);
    List<HistoricoVendaResponse> historico =
        registroAuditoriaRepositorio
            .buscarPorEntidade(empresaId, ENTIDADE_AUDITORIA, venda.getId())
            .stream()
            .map(
                registro ->
                    new HistoricoVendaResponse(
                        registro.getAcao(),
                        usuario(registro.getUsuarioId(), usuarios).nome(),
                        registro.getOcorridoEm(),
                        registro.getDetalhe()))
            .toList();
    List<ContaReceberVendaResponse> contas =
        contasReceberDaVenda.stream()
            .flatMap(implementacao -> implementacao.resumir(empresaId, venda.getId()).stream())
            .sorted(Comparator.comparingInt(ContaReceberResumo::parcela))
            .map(VendaService::respostaConta)
            .toList();
    List<ItemVendaResponse> itens =
        venda.getItens().stream().map(VendaService::respostaItem).toList();
    return new VendaResponse(
        venda.getId(),
        venda.getNumero(),
        venda.getStatus(),
        new ClienteVendaResponse(cliente.id(), cliente.nome(), cliente.documento()),
        venda.getDataVenda(),
        venda.getObservacao(),
        itens,
        moeda(venda.getTotal()),
        venda.getConfirmadaEm(),
        confirmadaPor,
        venda.getCanceladaEm(),
        canceladaPor,
        venda.getMotivoCancelamento(),
        contas,
        historico,
        venda.getCriadoEm(),
        venda.getAtualizadoEm(),
        venda.getVersao());
  }

  private UsuarioVendaResponse usuario(UUID id, Map<UUID, UsuarioResumo> cache) {
    UsuarioResumo usuario = cache.computeIfAbsent(id, authService::buscarUsuario);
    return new UsuarioVendaResponse(usuario.id(), usuario.nome());
  }

  private static ItemVendaResponse respostaItem(ItemVenda item) {
    return new ItemVendaResponse(
        item.getId(),
        item.getItemCatalogoId(),
        item.getCodigo(),
        item.getNome(),
        item.getTipo(),
        item.getUnidade(),
        item.getQuantidade().setScale(3, RoundingMode.UNNECESSARY).toPlainString(),
        moeda(item.getPrecoUnitario()),
        moeda(item.getTotal()));
  }

  private static ContaReceberVendaResponse respostaConta(ContaReceberResumo conta) {
    return new ContaReceberVendaResponse(
        conta.id(),
        conta.parcela(),
        conta.totalParcelas(),
        moeda(conta.valor()),
        conta.vencimento());
  }

  private List<ParcelaVenda> calcularParcelas(
      BigDecimal total, int quantidade, LocalDate primeiroVencimento) {
    BigDecimal valorBase = total.divide(BigDecimal.valueOf(quantidade), 2, RoundingMode.DOWN);
    BigDecimal valorDemais =
        valorBase
            .multiply(BigDecimal.valueOf(quantidade - 1L))
            .setScale(2, RoundingMode.UNNECESSARY);
    BigDecimal valorFinal = total.subtract(valorDemais).setScale(2, RoundingMode.UNNECESSARY);
    List<ParcelaVenda> parcelas = new ArrayList<>();
    int diaDoMes = primeiroVencimento.getDayOfMonth();
    YearMonth mesInicial = YearMonth.from(primeiroVencimento);
    for (int indice = 0; indice < quantidade; indice++) {
      YearMonth mes = mesInicial.plusMonths(indice);
      LocalDate vencimento = mes.atDay(Math.min(diaDoMes, mes.lengthOfMonth()));
      BigDecimal valor = indice == quantidade - 1 ? valorFinal : valorBase;
      parcelas.add(new ParcelaVenda(indice + 1, quantidade, valor, vencimento));
    }
    return parcelas;
  }

  private BigDecimal quantidade(String texto, int indice) {
    BigDecimal valor = decimal(texto, "itens[" + indice + "].quantidade");
    if (valor.signum() <= 0 || valor.scale() > 3 || valor.compareTo(QUANTIDADE_MAXIMA) > 0) {
      throw erro(
          400,
          "VALIDATION_ERROR",
          "Dados inválidos",
          "itens["
              + indice
              + "].quantidade deve ser maior que zero, ter até 3 casas e não exceder 999999.999.");
    }
    return valor;
  }

  private BigDecimal precoUnitario(String texto, int indice) {
    BigDecimal valor = decimal(texto, "itens[" + indice + "].precoUnitario");
    if (valor.signum() < 0 || valor.scale() > 2 || valor.compareTo(VALOR_MAXIMO) > 0) {
      throw erro(
          400,
          "VALIDATION_ERROR",
          "Dados inválidos",
          "itens["
              + indice
              + "].precoUnitario deve ser não negativo, ter até 2 casas e não exceder 9999999999.99.");
    }
    return valor;
  }

  private static BigDecimal decimal(String texto, String campo) {
    try {
      return new BigDecimal(texto);
    } catch (NumberFormatException erro) {
      throw erro(
          400,
          "VALIDATION_ERROR",
          "Dados inválidos",
          campo + " deve ser um decimal com ponto como separador.");
    }
  }

  private static void validarLimiteTotal(BigDecimal valor, Integer indice) {
    if (valor.compareTo(VALOR_MAXIMO) > 0) {
      String mensagem =
          indice == null
              ? "O total da venda excede 9999999999.99."
              : "itens[" + indice + "].total excede 9999999999.99.";
      throw erro(422, "SALE_TOTAL_LIMIT_EXCEEDED", "Total da venda excedido", mensagem);
    }
  }

  private LocalDate hojeNaEmpresa() {
    EmpresaResponse empresa = empresaService.consultarAtiva();
    return LocalDate.now(clock.withZone(ZoneId.of(empresa.fusoHorario())));
  }

  private Venda salvar(Venda venda) {
    try {
      return vendaRepositorio.salvar(venda);
    } catch (ObjectOptimisticLockingFailureException conflito) {
      throw versaoDesatualizada();
    }
  }

  private Venda buscarPorId(UUID id, UUID empresaId) {
    return vendaRepositorio
        .buscarPorIdEEmpresa(id, empresaId)
        .orElseThrow(VendaService::vendaNaoEncontrada);
  }

  private static void validarVersao(Venda venda, Long versao) {
    if (versao == null || venda.getVersao() != versao) {
      throw versaoDesatualizada();
    }
  }

  private static void validarRascunho(Venda venda) {
    if (venda.getStatus() != StatusVenda.RASCUNHO) {
      throw statusInvalido();
    }
  }

  private static Ordenacao validarListagem(
      int page, int size, String sort, LocalDate de, LocalDate ate) {
    if (page < 0 || size < 1 || size > 100) {
      throw erro(
          400,
          "VALIDATION_ERROR",
          "Dados inválidos",
          "page deve ser maior ou igual a 0 e size deve estar entre 1 e 100.");
    }
    if (de != null && ate != null && de.isAfter(ate)) {
      throw erro(400, "VALIDATION_ERROR", "Dados inválidos", "de não pode ser posterior a ate.");
    }
    String[] partes = sort == null ? new String[0] : sort.split(",", -1);
    if (partes.length < 1 || partes.length > 2) {
      throw sortInvalido();
    }
    String campo = partes[0].trim();
    if (!List.of("dataVenda", "numero", "total", "criadoEm").contains(campo)) {
      throw sortInvalido();
    }
    boolean descendente = partes.length == 1 || "desc".equalsIgnoreCase(partes[1].trim());
    if (partes.length == 2
        && !"asc".equalsIgnoreCase(partes[1].trim())
        && !"desc".equalsIgnoreCase(partes[1].trim())) {
      throw sortInvalido();
    }
    return new Ordenacao(campo, descendente);
  }

  private static Integer numeroBusca(String busca) {
    if (!busca.matches("\\d+")) {
      return null;
    }
    try {
      return Integer.valueOf(busca);
    } catch (NumberFormatException ignorado) {
      return null;
    }
  }

  private static String normalizarBusca(String valor) {
    if (valor == null || valor.isBlank()) {
      return null;
    }
    return Normalizer.normalize(valor.trim(), Normalizer.Form.NFD)
        .replaceAll("\\p{M}", "")
        .toLowerCase(Locale.ROOT);
  }

  private static String trimOuNulo(String valor) {
    if (valor == null || valor.isBlank()) {
      return null;
    }
    return valor.trim();
  }

  private static String moeda(BigDecimal valor) {
    return valor.setScale(2, RoundingMode.UNNECESSARY).toPlainString();
  }

  private static ErroDeNegocio clienteInvalido() {
    return erro(
        422, "CUSTOMER_INVALID", "Cliente inválido", "Selecione um cliente ativo da empresa.");
  }

  private static ErroDeNegocio itemInvalido(int indice) {
    return new ErroDeNegocio(
        422,
        "ITEM_INVALID",
        "Item inválido",
        "O item da linha " + (indice + 1) + " não existe ou está inativo na empresa.",
        List.of(
            new ProblemResponse.FieldValidationError(
                "itens[" + indice + "].itemCatalogoId", "deve ser um item ativo da empresa")));
  }

  private static ErroDeNegocio vendaNaoEncontrada() {
    return erro(
        404, "SALE_NOT_FOUND", "Venda não encontrada", "A venda não existe na empresa ativa.");
  }

  private static ErroDeNegocio statusInvalido() {
    return erro(
        422,
        "SALE_INVALID_STATUS",
        "Status de venda inválido",
        "A operação não é permitida para o status atual da venda.");
  }

  private static ErroDeNegocio versaoDesatualizada() {
    return erro(
        409,
        "VERSION_CONFLICT",
        "Conflito de versão",
        "A venda foi alterada por outra operação. Consulte os dados atuais e tente novamente.");
  }

  private static ErroDeNegocio sortInvalido() {
    return erro(
        400,
        "VALIDATION_ERROR",
        "Dados inválidos",
        "sort deve usar um campo permitido (dataVenda, numero, total, criadoEm) e direção asc ou desc.");
  }

  private static ErroDeNegocio erro(int status, String code, String title, String detail) {
    return new ErroDeNegocio(status, code, title, detail);
  }

  private record ItensCalculados(List<ItemVenda> itens, BigDecimal total) {}

  private record Ordenacao(String campo, boolean descendente) {}
}
