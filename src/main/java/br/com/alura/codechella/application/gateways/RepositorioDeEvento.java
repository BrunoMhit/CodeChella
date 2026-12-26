package br.com.alura.codechella.application.gateways;

import br.com.alura.codechella.domain.evento.Evento;
import java.util.List;
import br.com.alura.codechella.domain.ingresso.Setor;
import br.com.alura.codechella.domain.ingresso.Definicao;
import java.util.Optional;
import java.util.UUID;
import br.com.alura.codechella.domain.ingresso.TipoIngresso;

public interface RepositorioDeEvento {
    Evento cadastrarEvento(Evento evento);
    List<Evento> listarTodos();

    Optional<Evento> buscarPorUuid(UUID uuid);
    Optional<Evento> reduzirEstoque(
            UUID uuid, Setor setor, Definicao definicao, int quantidade);
    Optional<Evento> reporEstoque(
            UUID uuid, Setor setor, Definicao definicao, int quantidade);
    Optional<Evento> cadastrarTipoIngresso(
            UUID uuid, TipoIngresso tipoIngresso);
}
