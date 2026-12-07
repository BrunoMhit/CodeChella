package br.com.alura.codechella.application.gateways;

import br.com.alura.codechella.domain.evento.Evento;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RepositorioDeEvento {
    Evento cadastrarEvento(Evento evento);
    List<Evento> listarTodos();

    Optional<Evento> buscarPorUuid(UUID uuid);
}
