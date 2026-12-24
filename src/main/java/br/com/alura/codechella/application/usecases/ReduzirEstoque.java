package br.com.alura.codechella.application.usecases;

import br.com.alura.codechella.application.gateways.RepositorioDeEvento;
import br.com.alura.codechella.domain.evento.Evento;
import br.com.alura.codechella.domain.ingresso.Definicao;
import br.com.alura.codechella.domain.ingresso.Setor;
import java.util.Optional;
import java.util.UUID;

public class ReduzirEstoque {
    private final RepositorioDeEvento repositorio;

    public ReduzirEstoque(RepositorioDeEvento repositorio) {
        this.repositorio = repositorio;
    }

    public Optional<Evento> reduzirEstoque(
            UUID uuid, Setor setor, Definicao definicao, int quantidade) {

        return repositorio.reduzirEstoque(
                uuid, setor, definicao, quantidade);
    }
}
