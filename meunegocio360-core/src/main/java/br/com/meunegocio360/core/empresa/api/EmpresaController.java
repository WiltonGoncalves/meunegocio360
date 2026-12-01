package br.com.meunegocio360.core.empresa.api;

import br.com.meunegocio360.core.empresa.application.EmpresaService;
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
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/v1/empresa")
@Tag(name = "Empresa", description = "Cadastro e manutenção da empresa ativa.")
@SecurityRequirement(name = "bearerAuth")
public class EmpresaController {

  private final EmpresaService empresaService;

  public EmpresaController(EmpresaService empresaService) {
    this.empresaService = empresaService;
  }

  @GetMapping
  @Operation(summary = "Consultar a empresa ativa.")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "Empresa ativa."),
    @ApiResponse(
        responseCode = "404",
        description = "Nenhuma empresa ativa cadastrada.",
        content =
            @Content(
                mediaType = "application/problem+json",
                examples =
                    @ExampleObject(value = "{\"code\":\"COMPANY_NOT_REGISTERED\",\"status\":404}")))
  })
  public EmpresaResponse buscarAtiva() {
    return EmpresaResponse.de(empresaService.buscarAtiva());
  }

  @PostMapping
  @PreAuthorize("hasRole('ADMIN')")
  @Operation(summary = "Cadastrar a empresa, ativada por padrão.")
  @ApiResponses({
    @ApiResponse(responseCode = "201", description = "Empresa cadastrada."),
    @ApiResponse(
        responseCode = "400",
        description = "Campos inválidos.",
        content =
            @Content(
                mediaType = "application/problem+json",
                examples =
                    @ExampleObject(value = "{\"code\":\"VALIDATION_ERROR\",\"status\":400}"))),
    @ApiResponse(
        responseCode = "403",
        description = "Somente ADMIN pode cadastrar empresa.",
        content =
            @Content(
                mediaType = "application/problem+json",
                examples = @ExampleObject(value = "{\"code\":\"ACCESS_DENIED\",\"status\":403}"))),
    @ApiResponse(
        responseCode = "409",
        description = "CNPJ duplicado ou já existe empresa ativa.",
        content =
            @Content(
                mediaType = "application/problem+json",
                examples =
                    @ExampleObject(value = "{\"code\":\"COMPANY_ALREADY_ACTIVE\",\"status\":409}")))
  })
  public ResponseEntity<EmpresaResponse> cadastrar(
      @Valid @RequestBody CadastroEmpresaRequest request) {
    EmpresaResponse empresa =
        EmpresaResponse.de(empresaService.cadastrar(request.paraDadosEmpresa()));
    URI location =
        ServletUriComponentsBuilder.fromCurrentContextPath()
            .path("/api/v1/empresa")
            .build()
            .toUri();
    return ResponseEntity.created(location).body(empresa);
  }

  @PutMapping("/{id}")
  @PreAuthorize("hasRole('ADMIN')")
  @Operation(summary = "Editar os dados da empresa com controle otimista de versão.")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "Empresa atualizada."),
    @ApiResponse(
        responseCode = "403",
        description = "Somente ADMIN pode editar empresa.",
        content =
            @Content(
                mediaType = "application/problem+json",
                examples = @ExampleObject(value = "{\"code\":\"ACCESS_DENIED\",\"status\":403}"))),
    @ApiResponse(
        responseCode = "409",
        description = "CNPJ duplicado ou versão desatualizada.",
        content =
            @Content(
                mediaType = "application/problem+json",
                examples =
                    @ExampleObject(value = "{\"code\":\"VERSION_CONFLICT\",\"status\":409}")))
  })
  public EmpresaResponse atualizar(
      @PathVariable UUID id, @Valid @RequestBody AtualizacaoEmpresaRequest request) {
    return EmpresaResponse.de(
        empresaService.atualizar(id, request.paraDadosEmpresa(), request.versao()));
  }

  @PatchMapping("/{id}/situacao")
  @PreAuthorize("hasRole('ADMIN')")
  @Operation(summary = "Inativar ou reativar a empresa sem excluí-la.")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "Situação da empresa atualizada."),
    @ApiResponse(
        responseCode = "403",
        description = "Somente ADMIN pode alterar a situação.",
        content =
            @Content(
                mediaType = "application/problem+json",
                examples = @ExampleObject(value = "{\"code\":\"ACCESS_DENIED\",\"status\":403}"))),
    @ApiResponse(
        responseCode = "409",
        description = "Já existe outra empresa ativa ou a versão está desatualizada.",
        content =
            @Content(
                mediaType = "application/problem+json",
                examples =
                    @ExampleObject(value = "{\"code\":\"COMPANY_ALREADY_ACTIVE\",\"status\":409}")))
  })
  public EmpresaResponse alterarSituacao(
      @PathVariable UUID id, @Valid @RequestBody SituacaoEmpresaRequest request) {
    return EmpresaResponse.de(empresaService.alterarSituacao(id, request.paraSituacaoEmpresa()));
  }
}
