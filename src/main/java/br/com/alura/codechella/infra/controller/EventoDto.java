package br.com.alura.codechella.infra.controller;

import br.com.alura.codechella.domain.evento.Categoria;

import java.time.LocalDateTime;
import java.util.UUID;

public record EventoDto(
        UUID uuid,
        Categoria categoria,
        String descricao,
        LocalDateTime data,
        String cep,
        Integer numero,
        String complemento
) {
}
