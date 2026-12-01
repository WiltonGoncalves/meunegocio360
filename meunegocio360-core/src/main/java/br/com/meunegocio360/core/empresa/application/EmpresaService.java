package br.com.meunegocio360.core.empresa.application;

import br.com.meunegocio360.core.empresa.domain.Empresa;
import br.com.meunegocio360.core.empresa.domain.EmpresaRepositorio;
import br.com.meunegocio360.core.empresa.domain.ErroEmpresa;
import java.time.Clock;
import java.util.Locale;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EmpresaService {

  private static final String FUSO_PADRAO = "America/Sao_Paulo";
  private static final String MOEDA_PADRAO = "BRL";

  private final EmpresaRepositorio empresaRepositorio;
  private final Clock clock;

  public EmpresaService(EmpresaRepositorio empresaRepositorio, Clock clock) {
    this.empresaRepositorio = empresaRepositorio;
    this.clock = clock;
  }

  @Transactional(readOnly = true)
  public Empresa buscarAtiva() {
    return empresaRepositorio.buscarAtiva().orElseThrow(ErroEmpresa::naoRegistrada);
  }

  @Transactional
  public Empresa cadastrar(DadosEmpresa dados) {
    if (empresaRepositorio.existeAtiva()) {
      throw ErroEmpresa.empresaJaAtiva();
    }
    if (empresaRepositorio.existePorCnpj(dados.cnpj())) {
      throw ErroEmpresa.cnpjDuplicado();
    }
    return empresaRepositorio.salvar(novaEmpresa(dados));
  }

  @Transactional
  public Empresa atualizar(UUID id, DadosEmpresa dados, long versao) {
    Empresa empresa = empresaRepositorio.buscarPorId(id).orElseThrow(ErroEmpresa::naoEncontrada);
    validarVersao(empresa, versao);
    if (!empresa.getCnpj().equals(dados.cnpj()) && empresaRepositorio.existePorCnpj(dados.cnpj())) {
      throw ErroEmpresa.cnpjDuplicado();
    }
    Empresa normalizada = novaEmpresa(dados);
    empresa.atualizar(
        normalizada.getRazaoSocial(),
        normalizada.getNomeFantasia(),
        normalizada.getCnpj(),
        normalizada.getEmail(),
        normalizada.getTelefone(),
        normalizada.getFusoHorario(),
        normalizada.getMoeda(),
        clock.instant());
    return empresaRepositorio.salvar(empresa);
  }

  @Transactional
  public Empresa alterarSituacao(UUID id, SituacaoEmpresa situacao) {
    Empresa empresa = empresaRepositorio.buscarPorId(id).orElseThrow(ErroEmpresa::naoEncontrada);
    validarVersao(empresa, situacao.versao());
    if (situacao.ativa() && !empresa.isAtiva() && empresaRepositorio.existeAtiva()) {
      throw ErroEmpresa.empresaJaAtiva();
    }
    if (empresa.isAtiva() != situacao.ativa()) {
      empresa.alterarSituacao(situacao.ativa(), clock.instant());
    }
    return empresaRepositorio.salvar(empresa);
  }

  private Empresa novaEmpresa(DadosEmpresa dados) {
    return new Empresa(
        dados.razaoSocial().trim(),
        normalizarOpcional(dados.nomeFantasia()),
        dados.cnpj(),
        normalizarOpcional(dados.email()),
        normalizarOpcional(dados.telefone()),
        dados.fusoHorario() == null || dados.fusoHorario().isBlank()
            ? FUSO_PADRAO
            : dados.fusoHorario().trim(),
        dados.moeda() == null || dados.moeda().isBlank() ? MOEDA_PADRAO : dados.moeda().trim(),
        clock.instant());
  }

  private static String normalizarOpcional(String valor) {
    if (valor == null || valor.isBlank()) {
      return null;
    }
    String normalizado = valor.trim();
    return normalizado.contains("@") ? normalizado.toLowerCase(Locale.ROOT) : normalizado;
  }

  private static void validarVersao(Empresa empresa, long versao) {
    if (empresa.getVersao() != versao) {
      throw ErroEmpresa.versaoConflito();
    }
  }
}
