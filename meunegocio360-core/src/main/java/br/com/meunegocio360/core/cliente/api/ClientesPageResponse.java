package br.com.meunegocio360.core.cliente.api;

import java.util.List;
import org.springframework.data.domain.Page;

public record ClientesPageResponse(
    List<ClienteResponse> content, int page, int size, long totalElements, int totalPages) {

  public static ClientesPageResponse de(Page<ClienteResponse> clientes) {
    return new ClientesPageResponse(
        clientes.getContent(),
        clientes.getNumber(),
        clientes.getSize(),
        clientes.getTotalElements(),
        clientes.getTotalPages());
  }
}
