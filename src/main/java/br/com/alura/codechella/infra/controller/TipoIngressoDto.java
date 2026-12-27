package br.com.alura.codechella.infra.controller;

import br.com.alura.codechella.domain.ingresso.Setor;
import br.com.alura.codechella.domain.ingresso.Definicao;

import java.util.UUID;
public record TipoIngressoDto(
        UUID eventoUuid,
        Setor setor,
        Definicao definicao,
        Double valor,
        int totalDisponivel
) {
}