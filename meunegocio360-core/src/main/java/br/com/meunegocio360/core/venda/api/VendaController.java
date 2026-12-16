package br.com.meunegocio360.core.venda.api;

import br.com.meunegocio360.core.shared.error.ProblemResponse;
import br.com.meunegocio360.core.venda.application.VendaService;
import br.com.meunegocio360.core.venda.domain.StatusVenda;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.time.LocalDate;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/v1/vendas")
@Tag(name = "Vendas", description = "Rascunhos, confirmação e cancelamento de vendas.")
@SecurityRequirement(name = "bearerAuth")
public class VendaController {

  private final VendaService vendaService;

  public VendaController(VendaService vendaService) {
    this.vendaService = vendaService;
  }

  @GetMapping
  @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR_COMERCIAL')")
  @Operation(summary = "Listar vendas paginadas com filtros e busca.")
  @ApiResponses({
    @ApiResponse(
        responseCode = "200",
        description = "Página de vendas.",
        content =
            @Content(
                schema = @Schema(implementation = PaginaVendasResponse.class),
                examples =
                    @ExampleObject(
                        value =
                            "{\"content\":[{\"id\":\"0b6c3f4e-8d21-4a77-9c1e-5a2d7e9f1a30\",\"numero\":128,\"status\":\"CONFIRMADA\",\"dataVenda\":\"2026-12-10\",\"total\":\"374.75\",\"itens\":[{\"quantidade\":\"2.500\",\"precoUnitario\":\"89.90\",\"total\":\"224.75\"}]}],\"page\":0,\"size\":20,\"totalElements\":1,\"totalPages\":1}"))),
    @ApiResponse(
        responseCode = "400",
        description = "Filtros, paginação ou ordenação inválidos.",
        content =
            @Content(
                mediaType = "application/problem+json",
                schema = @Schema(implementation = ProblemResponse.class),
                examples =
                    @ExampleObject(value = "{\"code\":\"VALIDATION_ERROR\",\"status\":400}"))),
    @ApiResponse(
        responseCode = "403",
        description = "Perfil sem permissão.",
        content =
            @Content(
                mediaType = "application/problem+json",
                schema = @Schema(implementation = ProblemResponse.class),
                examples = @ExampleObject(value = "{\"code\":\"ACCESS_DENIED\",\"status\":403}"))),
    @ApiResponse(
        responseCode = "422",
        description = "Não há empresa ativa.",
        content =
            @Content(
                mediaType = "application/problem+json",
                schema = @Schema(implementation = ProblemResponse.class),
                examples =
                    @ExampleObject(value = "{\"code\":\"COMPANY_NOT_ACTIVE\",\"status\":422}")))
  })
  public PaginaVendasResponse listar(
      @Parameter(description = "Busca pelo número ou nome do cliente (ignora caixa e acentos).")
          @RequestParam(required = false)
          String q,
      @Parameter(description = "Status a listar; o padrão é TODAS.")
          @RequestParam(defaultValue = "TODAS")
          StatusVenda status,
      @RequestParam(required = false) UUID clienteId,
      @Parameter(description = "Data inicial inclusiva de dataVenda.")
          @RequestParam(required = false)
          LocalDate de,
      @Parameter(description = "Data final inclusiva de dataVenda.") @RequestParam(required = false)
          LocalDate ate,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "20") int size,
      @Parameter(description = "Campo e direção permitidos; padrão dataVenda,desc.")
          @RequestParam(defaultValue = "dataVenda,desc")
          String sort) {
    return vendaService.listar(q, status, clienteId, de, ate, page, size, sort);
  }

  @PostMapping
  @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR_COMERCIAL')")
  @Operation(summary = "Criar um rascunho de venda.")
  @ApiResponses({
    @ApiResponse(
        responseCode = "201",
        description = "Rascunho criado com total calculado pelo servidor.",
        content =
            @Content(
                schema = @Schema(implementation = VendaResponse.class),
                examples =
                    @ExampleObject(
                        value =
                            "{\"id\":\"0b6c3f4e-8d21-4a77-9c1e-5a2d7e9f1a30\",\"numero\":null,\"status\":\"RASCUNHO\",\"itens\":[{\"quantidade\":\"2.500\",\"precoUnitario\":\"89.90\",\"total\":\"224.75\"}],\"total\":\"224.75\",\"versao\":0}"))),
    @ApiResponse(
        responseCode = "400",
        description = "Dados inválidos.",
        content =
            @Content(
                mediaType = "application/problem+json",
                schema = @Schema(implementation = ProblemResponse.class),
                examples =
                    @ExampleObject(value = "{\"code\":\"VALIDATION_ERROR\",\"status\":400}"))),
    @ApiResponse(
        responseCode = "403",
        description = "Perfil sem permissão.",
        content =
            @Content(
                mediaType = "application/problem+json",
                schema = @Schema(implementation = ProblemResponse.class),
                examples = @ExampleObject(value = "{\"code\":\"ACCESS_DENIED\",\"status\":403}"))),
    @ApiResponse(
        responseCode = "422",
        description = "Empresa, cliente ou item inválido.",
        content =
            @Content(
                mediaType = "application/problem+json",
                schema = @Schema(implementation = ProblemResponse.class),
                examples =
                    @ExampleObject(value = "{\"code\":\"CUSTOMER_INVALID\",\"status\":422}")))
  })
  public ResponseEntity<VendaResponse> criar(@Valid @RequestBody VendaRequest request) {
    VendaResponse venda = vendaService.criar(request);
    URI location =
        ServletUriComponentsBuilder.fromCurrentRequestUri()
            .path("/{id}")
            .buildAndExpand(venda.id())
            .toUri();
    return ResponseEntity.created(location).body(venda);
  }

  @GetMapping("/{id}")
  @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR_COMERCIAL')")
  @Operation(summary = "Consultar venda, itens, parcelas resumidas e histórico de auditoria.")
  @ApiResponses({
    @ApiResponse(
        responseCode = "200",
        description = "Venda encontrada.",
        content =
            @Content(
                schema = @Schema(implementation = VendaResponse.class),
                examples =
                    @ExampleObject(
                        value =
                            "{\"id\":\"0b6c3f4e-8d21-4a77-9c1e-5a2d7e9f1a30\",\"numero\":128,\"status\":\"CONFIRMADA\",\"dataVenda\":\"2026-12-10\",\"total\":\"374.75\",\"historico\":[{\"acao\":\"VENDA_CONFIRMADA\",\"usuario\":\"Operador\",\"ocorridoEm\":\"2026-12-10T14:30:00Z\",\"detalhe\":null}],\"versao\":2}"))),
    @ApiResponse(
        responseCode = "403",
        description = "Perfil sem permissão.",
        content =
            @Content(
                mediaType = "application/problem+json",
                schema = @Schema(implementation = ProblemResponse.class))),
    @ApiResponse(
        responseCode = "404",
        description = "Venda não encontrada na empresa ativa.",
        content =
            @Content(
                mediaType = "application/problem+json",
                schema = @Schema(implementation = ProblemResponse.class),
                examples = @ExampleObject(value = "{\"code\":\"SALE_NOT_FOUND\",\"status\":404}")))
  })
  public VendaResponse consultar(@PathVariable UUID id) {
    return vendaService.consultar(id);
  }

  @PutMapping("/{id}")
  @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR_COMERCIAL')")
  @Operation(summary = "Substituir os dados e itens de um rascunho.")
  @ApiResponses({
    @ApiResponse(
        responseCode = "200",
        description = "Rascunho atualizado.",
        content = @Content(schema = @Schema(implementation = VendaResponse.class))),
    @ApiResponse(
        responseCode = "400",
        description = "Dados inválidos.",
        content =
            @Content(
                mediaType = "application/problem+json",
                schema = @Schema(implementation = ProblemResponse.class),
                examples =
                    @ExampleObject(value = "{\"code\":\"VALIDATION_ERROR\",\"status\":400}"))),
    @ApiResponse(
        responseCode = "403",
        description = "Perfil sem permissão.",
        content =
            @Content(
                mediaType = "application/problem+json",
                schema = @Schema(implementation = ProblemResponse.class))),
    @ApiResponse(
        responseCode = "404",
        description = "Venda não encontrada na empresa ativa.",
        content =
            @Content(
                mediaType = "application/problem+json",
                schema = @Schema(implementation = ProblemResponse.class))),
    @ApiResponse(
        responseCode = "409",
        description = "Versão desatualizada.",
        content =
            @Content(
                mediaType = "application/problem+json",
                schema = @Schema(implementation = ProblemResponse.class),
                examples =
                    @ExampleObject(value = "{\"code\":\"VERSION_CONFLICT\",\"status\":409}"))),
    @ApiResponse(
        responseCode = "422",
        description = "Cliente ou item inválido, ou venda fora do status RASCUNHO.",
        content =
            @Content(
                mediaType = "application/problem+json",
                schema = @Schema(implementation = ProblemResponse.class),
                examples =
                    @ExampleObject(value = "{\"code\":\"SALE_INVALID_STATUS\",\"status\":422}")))
  })
  public VendaResponse atualizar(
      @PathVariable UUID id, @Valid @RequestBody AtualizarVendaRequest request) {
    return vendaService.atualizar(id, request);
  }

  @DeleteMapping("/{id}")
  @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR_COMERCIAL')")
  @Operation(summary = "Excluir somente um rascunho.")
  @ApiResponses({
    @ApiResponse(responseCode = "204", description = "Rascunho excluído."),
    @ApiResponse(
        responseCode = "403",
        description = "Perfil sem permissão.",
        content =
            @Content(
                mediaType = "application/problem+json",
                schema = @Schema(implementation = ProblemResponse.class))),
    @ApiResponse(
        responseCode = "404",
        description = "Venda não encontrada na empresa ativa.",
        content =
            @Content(
                mediaType = "application/problem+json",
                schema = @Schema(implementation = ProblemResponse.class))),
    @ApiResponse(
        responseCode = "422",
        description = "Venda fora do status RASCUNHO.",
        content =
            @Content(
                mediaType = "application/problem+json",
                schema = @Schema(implementation = ProblemResponse.class),
                examples =
                    @ExampleObject(value = "{\"code\":\"SALE_INVALID_STATUS\",\"status\":422}")))
  })
  public ResponseEntity<Void> excluir(@PathVariable UUID id) {
    vendaService.excluir(id);
    return ResponseEntity.noContent().build();
  }

  @PostMapping("/{id}/confirmacao")
  @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR_COMERCIAL')")
  @Operation(summary = "Confirmar um rascunho e gerar as contas a receber disponíveis.")
  @ApiResponses({
    @ApiResponse(
        responseCode = "200",
        description = "Venda confirmada.",
        content =
            @Content(
                schema = @Schema(implementation = VendaResponse.class),
                examples =
                    @ExampleObject(
                        value =
                            "{\"numero\":128,\"status\":\"CONFIRMADA\",\"total\":\"300.00\",\"contasReceber\":[{\"parcela\":1,\"totalParcelas\":3,\"valor\":\"100.00\",\"vencimento\":\"2027-01-10\"}]}"))),
    @ApiResponse(
        responseCode = "400",
        description = "Parcelamento ou vencimento inválido.",
        content =
            @Content(
                mediaType = "application/problem+json",
                schema = @Schema(implementation = ProblemResponse.class),
                examples =
                    @ExampleObject(value = "{\"code\":\"VALIDATION_ERROR\",\"status\":400}"))),
    @ApiResponse(
        responseCode = "403",
        description = "Perfil sem permissão.",
        content =
            @Content(
                mediaType = "application/problem+json",
                schema = @Schema(implementation = ProblemResponse.class))),
    @ApiResponse(
        responseCode = "404",
        description = "Venda não encontrada na empresa ativa.",
        content =
            @Content(
                mediaType = "application/problem+json",
                schema = @Schema(implementation = ProblemResponse.class))),
    @ApiResponse(
        responseCode = "409",
        description = "Versão desatualizada.",
        content =
            @Content(
                mediaType = "application/problem+json",
                schema = @Schema(implementation = ProblemResponse.class),
                examples =
                    @ExampleObject(value = "{\"code\":\"VERSION_CONFLICT\",\"status\":409}"))),
    @ApiResponse(
        responseCode = "422",
        description =
            "Venda sem itens, total zerado, cliente/item inválido ou status incompatível.",
        content =
            @Content(
                mediaType = "application/problem+json",
                schema = @Schema(implementation = ProblemResponse.class),
                examples =
                    @ExampleObject(value = "{\"code\":\"SALE_WITHOUT_ITEMS\",\"status\":422}")))
  })
  public VendaResponse confirmar(
      @PathVariable UUID id,
      @Valid @RequestBody ConfirmarVendaRequest request,
      @AuthenticationPrincipal Jwt jwt) {
    return vendaService.confirmar(id, request, UUID.fromString(jwt.getSubject()));
  }

  @PostMapping("/{id}/cancelamento")
  @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR_COMERCIAL')")
  @Operation(summary = "Cancelar venda confirmada sem excluir seu histórico.")
  @ApiResponses({
    @ApiResponse(
        responseCode = "200",
        description = "Venda cancelada.",
        content =
            @Content(
                schema = @Schema(implementation = VendaResponse.class),
                examples =
                    @ExampleObject(
                        value =
                            "{\"numero\":128,\"status\":\"CANCELADA\",\"canceladaEm\":\"2026-12-10T15:00:00Z\",\"motivoCancelamento\":\"Cliente desistiu da compra\"}"))),
    @ApiResponse(
        responseCode = "400",
        description = "Motivo inválido.",
        content =
            @Content(
                mediaType = "application/problem+json",
                schema = @Schema(implementation = ProblemResponse.class),
                examples =
                    @ExampleObject(value = "{\"code\":\"VALIDATION_ERROR\",\"status\":400}"))),
    @ApiResponse(
        responseCode = "403",
        description = "Perfil sem permissão.",
        content =
            @Content(
                mediaType = "application/problem+json",
                schema = @Schema(implementation = ProblemResponse.class))),
    @ApiResponse(
        responseCode = "404",
        description = "Venda não encontrada na empresa ativa.",
        content =
            @Content(
                mediaType = "application/problem+json",
                schema = @Schema(implementation = ProblemResponse.class))),
    @ApiResponse(
        responseCode = "409",
        description = "Versão desatualizada.",
        content =
            @Content(
                mediaType = "application/problem+json",
                schema = @Schema(implementation = ProblemResponse.class),
                examples =
                    @ExampleObject(value = "{\"code\":\"VERSION_CONFLICT\",\"status\":409}"))),
    @ApiResponse(
        responseCode = "422",
        description = "Venda fora do status CONFIRMADA ou com conta paga.",
        content =
            @Content(
                mediaType = "application/problem+json",
                schema = @Schema(implementation = ProblemResponse.class),
                examples =
                    @ExampleObject(
                        value = "{\"code\":\"SALE_HAS_PAID_RECEIVABLES\",\"status\":422}")))
  })
  public VendaResponse cancelar(
      @PathVariable UUID id,
      @Valid @RequestBody CancelarVendaRequest request,
      @AuthenticationPrincipal Jwt jwt) {
    return vendaService.cancelar(id, request, UUID.fromString(jwt.getSubject()));
  }
}
