package br.com.meunegocio360.core.empresa.application;

public record DadosEmpresa(
    String razaoSocial,
    String nomeFantasia,
    String cnpj,
    String email,
    String telefone,
    String fusoHorario,
    String moeda) {}
