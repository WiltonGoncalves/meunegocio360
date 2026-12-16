package br.com.meunegocio360.core.shared.numbering.infra.persistence;

import br.com.meunegocio360.core.shared.numbering.domain.ContadorNumeracaoRepositorio;
import jakarta.persistence.EntityManager;
import java.util.UUID;
import org.springframework.stereotype.Repository;

@Repository
public class ContadorNumeracaoRepositorioJpa implements ContadorNumeracaoRepositorio {

  private static final String PROXIMO_NUMERO_SQL =
      "INSERT INTO contador_numeracao (empresa_id, tipo, ultimo_numero) "
          + "VALUES (:empresaId, :tipo, 1) "
          + "ON CONFLICT (empresa_id, tipo) DO UPDATE "
          + "SET ultimo_numero = contador_numeracao.ultimo_numero + 1 "
          + "RETURNING ultimo_numero";

  private final EntityManager entityManager;

  public ContadorNumeracaoRepositorioJpa(EntityManager entityManager) {
    this.entityManager = entityManager;
  }

  @Override
  public int proximoNumero(UUID empresaId, String tipo) {
    Number numero =
        (Number)
            entityManager
                .createNativeQuery(PROXIMO_NUMERO_SQL)
                .setParameter("empresaId", empresaId)
                .setParameter("tipo", tipo)
                .getSingleResult();
    return numero.intValue();
  }
}
