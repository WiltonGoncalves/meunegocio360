package br.com.meunegocio360.core.venda.domain;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface ContasReceberDaVenda {

  List<ContaReceberResumo> gerar(DadosVendaParaReceber venda, List<ParcelaVenda> parcelas);

  List<ContaReceberResumo> resumir(UUID empresaId, UUID vendaId);

  boolean possuiContaPaga(UUID empresaId, UUID vendaId);

  List<ContaReceberResumo> cancelarEmAberto(UUID empresaId, UUID vendaId, Instant ocorridoEm);
}
