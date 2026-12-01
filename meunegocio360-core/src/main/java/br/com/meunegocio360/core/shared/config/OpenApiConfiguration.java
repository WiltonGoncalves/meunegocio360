package br.com.meunegocio360.core.shared.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.examples.Example;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.security.SecurityScheme;
import java.util.Map;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfiguration {

  @Bean
  OpenAPI openApi() {
    return new OpenAPI()
        .components(
            new Components()
                .addSecuritySchemes(
                    "bearerAuth",
                    new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT"))
                .addResponses(
                    "CompanyNotActive",
                    new ApiResponse()
                        .description(
                            "Operação de negócio recusada porque não existe empresa ativa.")
                        .content(
                            new Content()
                                .addMediaType(
                                    "application/problem+json",
                                    new MediaType()
                                        .addExamples(
                                            "COMPANY_NOT_ACTIVE",
                                            new Example()
                                                .value(
                                                    Map.of(
                                                        "status",
                                                        422,
                                                        "code",
                                                        "COMPANY_NOT_ACTIVE",
                                                        "detail",
                                                        "Cadastre ou reative uma empresa antes de criar dados de negócio.")))))))
        .info(
            new Info()
                .title("MeuNegocio360 - Núcleo")
                .version("v1")
                .description("API de identidade, autenticação e cadastro da empresa do Núcleo."));
  }
}
