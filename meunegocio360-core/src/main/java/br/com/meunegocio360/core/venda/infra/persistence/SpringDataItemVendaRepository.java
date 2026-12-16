package br.com.meunegocio360.core.venda.infra.persistence;

import br.com.meunegocio360.core.venda.domain.ItemVenda;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataItemVendaRepository extends JpaRepository<ItemVenda, UUID> {

  boolean existsByItemCatalogoId(UUID itemCatalogoId);
}
