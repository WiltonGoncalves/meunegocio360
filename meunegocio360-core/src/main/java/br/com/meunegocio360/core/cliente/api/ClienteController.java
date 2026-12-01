package br.com.meunegocio360.core.cliente.api;

import br.com.meunegocio360.core.cliente.application.ClienteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/v1/clientes")
@Tag(name = "Clientes", description = "Cadastro e consulta de clientes da empresa ativa.")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR_COMERCIAL')")
public class ClienteController {

  private final ClienteService clienteService;

  public ClienteController(ClienteService clienteService) {
    this.clienteService = clienteService;
  }

  @GetMapping
  @Operation(summary = "Listar clientes com busca, filtro e paginação.")
  @ApiResponses({
    @ApiResponse(
        responseCode = "200",
        description = "Página de clientes.",
        content =
            @Content(
                mediaType = "application/json",
                examples =
                    @ExampleObject(
                        value =
                            "{\"content\":[{\"id\":\"6c1f0a52-3b7e-4f0e-9a3e-2f7a1d5b8c90\",\"tipoPessoa\":\"FISICA\",\"nome\":\"Maria da Silva\",\"documento\":\"52998224725\",\"email\":\"maria@exemplo.com.br\",\"telefone\":\"11987654321\",\"ativo\":true,\"criadoEm\":\"2026-11-18T14:30:00Z\",\"atualizadoEm\":\"2026-11-18T14:30:00Z\",\"versao\":0}],\"page\":0,\"size\":20,\"totalElements\":1,\"totalPages\":1}"))),
    @ApiResponse(
        responseCode = "400",
        description = "Parâmetros inválidos.",
        content =
            @Content(
                mediaType = "application/problem+json",
                examples =
                    @ExampleObject(value = "{\"code\":\"VALIDATION_ERROR\",\"status\":400}"))),
    @ApiResponse(
        responseCode = "403",
        description = "Perfil sem permissão.",
        content =
            @Content(
                mediaType = "application/problem+json",
                examples = @ExampleObject(value = "{\"code\":\"ACCESS_DENIED\",\"status\":403}"))),
    @ApiResponse(
        responseCode = "422",
        description = "Não há empresa ativa.",
        content =
            @Content(
                mediaType = "application/problem+json",
                examples =
                    @ExampleObject(value = "{\"code\":\"COMPANY_NOT_ACTIVE\",\"status\":422}")))
  })
  public ClientesPageResponse listar(
      @RequestParam(required = false) String q,
      @RequestParam(defaultValue = "ATIVO") String situacao,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "20") int size,
      @RequestParam(defaultValue = "nome") String sort) {
    Page<ClienteResponse> clientes =
        clienteService.listar(q, situacao, page, size, sort).map(ClienteResponse::de);
    return ClientesPageResponse.de(clientes);
  }

  @GetMapping("/{id}")
  @Operation(summary = "Consultar cliente da empresa ativa.")
  @ApiResponses({
    @ApiResponse(
        responseCode = "200",
        description = "Cliente encontrado.",
        content =
            @Content(
                mediaType = "application/json",
                examples =
                    @ExampleObject(
                        value =
                            "{\"id\":\"6c1f0a52-3b7e-4f0e-9a3e-2f7a1d5b8c90\",\"tipoPessoa\":\"FISICA\",\"nome\":\"Maria da Silva\",\"documento\":\"52998224725\",\"email\":\"maria@exemplo.com.br\",\"telefone\":\"11987654321\",\"ativo\":true,\"criadoEm\":\"2026-11-18T14:30:00Z\",\"atualizadoEm\":\"2026-11-18T14:30:00Z\",\"versao\":0}"))),
    @ApiResponse(
        responseCode = "404",
        description = "Cliente não encontrado nesta empresa.",
        content =
            @Content(
                mediaType = "application/problem+json",
                examples =
                    @ExampleObject(value = "{\"code\":\"CUSTOMER_NOT_FOUND\",\"status\":404}"))),
    @ApiResponse(responseCode = "403", description = "Perfil sem permissão.")
  })
  public ClienteResponse buscar(@PathVariable UUID id) {
    return ClienteResponse.de(clienteService.buscar(id));
  }

  @PostMapping
  @Operation(summary = "Cadastrar cliente pessoa física ou jurídica.")
  @ApiResponses({
    @ApiResponse(
        responseCode = "201",
        description = "Cliente cadastrado.",
        content =
            @Content(
                mediaType = "application/json",
                examples =
                    @ExampleObject(
                        value =
                            "{\"id\":\"6c1f0a52-3b7e-4f0e-9a3e-2f7a1d5b8c90\",\"tipoPessoa\":\"FISICA\",\"nome\":\"Maria da Silva\",\"documento\":\"52998224725\",\"email\":\"maria@exemplo.com.br\",\"telefone\":\"11987654321\",\"ativo\":true,\"criadoEm\":\"2026-11-18T14:30:00Z\",\"atualizadoEm\":\"2026-11-18T14:30:00Z\",\"versao\":0}"))),
    @ApiResponse(
        responseCode = "400",
        description = "Campos inválidos.",
        content =
            @Content(
                mediaType = "application/problem+json",
                examples =
                    @ExampleObject(value = "{\"code\":\"VALIDATION_ERROR\",\"status\":400}"))),
    @ApiResponse(
        responseCode = "409",
        description = "Documento já cadastrado na empresa.",
        content =
            @Content(
                mediaType = "application/problem+json",
                examples =
                    @ExampleObject(
                        value = "{\"code\":\"CUSTOMER_DOCUMENT_DUPLICATE\",\"status\":409}"))),
    @ApiResponse(responseCode = "403", description = "Perfil sem permissão."),
    @ApiResponse(responseCode = "422", description = "Não há empresa ativa.")
  })
  public ResponseEntity<ClienteResponse> cadastrar(
      @Valid @RequestBody CadastroClienteRequest request) {
    ClienteResponse cliente =
        ClienteResponse.de(clienteService.cadastrar(request.paraDadosCliente()));
    URI location =
        ServletUriComponentsBuilder.fromCurrentContextPath()
            .path("/api/v1/clientes/{id}")
            .buildAndExpand(cliente.id())
            .toUri();
    return ResponseEntity.created(location).body(cliente);
  }

  @PutMapping("/{id}")
  @Operation(summary = "Atualizar dados do cliente com controle de versão.")
  @ApiResponses({
    @ApiResponse(
        responseCode = "200",
        description = "Cliente atualizado.",
        content =
            @Content(
                mediaType = "application/json",
                examples =
                    @ExampleObject(
                        value =
                            "{\"id\":\"6c1f0a52-3b7e-4f0e-9a3e-2f7a1d5b8c90\",\"tipoPessoa\":\"FISICA\",\"nome\":\"Maria da Silva\",\"documento\":\"52998224725\",\"email\":\"maria@exemplo.com.br\",\"telefone\":\"11987654321\",\"ativo\":true,\"criadoEm\":\"2026-11-18T14:30:00Z\",\"atualizadoEm\":\"2026-11-18T14:30:00Z\",\"versao\":1}"))),
    @ApiResponse(responseCode = "400", description = "Campos inválidos."),
    @ApiResponse(responseCode = "404", description = "Cliente não encontrado."),
    @ApiResponse(
        responseCode = "409",
        description = "Documento duplicado ou versão desatualizada."),
    @ApiResponse(responseCode = "403", description = "Perfil sem permissão.")
  })
  public ClienteResponse atualizar(
      @PathVariable UUID id, @Valid @RequestBody AtualizacaoClienteRequest request) {
    return ClienteResponse.de(
        clienteService.atualizar(id, request.paraDadosCliente(), request.versao()));
  }

  @PatchMapping("/{id}/situacao")
  @Operation(summary = "Inativar ou reativar cliente sem removê-lo.")
  @ApiResponses({
    @ApiResponse(
        responseCode = "200",
        description = "Situação atualizada.",
        content =
            @Content(
                mediaType = "application/json",
                examples =
                    @ExampleObject(
                        value =
                            "{\"id\":\"6c1f0a52-3b7e-4f0e-9a3e-2f7a1d5b8c90\",\"tipoPessoa\":\"FISICA\",\"nome\":\"Maria da Silva\",\"documento\":\"52998224725\",\"email\":\"maria@exemplo.com.br\",\"telefone\":\"11987654321\",\"ativo\":false,\"criadoEm\":\"2026-11-18T14:30:00Z\",\"atualizadoEm\":\"2026-11-18T14:45:00Z\",\"versao\":1}"))),
    @ApiResponse(responseCode = "404", description = "Cliente não encontrado."),
    @ApiResponse(responseCode = "409", description = "Versão desatualizada."),
    @ApiResponse(responseCode = "403", description = "Perfil sem permissão.")
  })
  public ClienteResponse alterarSituacao(
      @PathVariable UUID id, @Valid @RequestBody SituacaoClienteRequest request) {
    return ClienteResponse.de(
        clienteService.alterarSituacao(id, request.ativo(), request.versao()));
  }

  @DeleteMapping("/{id}")
  @Operation(summary = "Excluir cliente somente quando não houver vínculos.")
  @ApiResponses({
    @ApiResponse(responseCode = "204", description = "Cliente excluído."),
    @ApiResponse(
        responseCode = "422",
        description = "Cliente possui vendas ou ordens de serviço vinculadas.",
        content =
            @Content(
                mediaType = "application/problem+json",
                examples =
                    @ExampleObject(value = "{\"code\":\"CUSTOMER_HAS_HISTORY\",\"status\":422}"))),
    @ApiResponse(responseCode = "404", description = "Cliente não encontrado."),
    @ApiResponse(responseCode = "403", description = "Perfil sem permissão.")
  })
  public ResponseEntity<Void> excluir(@PathVariable UUID id) {
    clienteService.excluir(id);
    return ResponseEntity.noContent().build();
  }
}
