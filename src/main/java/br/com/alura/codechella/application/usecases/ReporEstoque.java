package br.com.alura.codechella.application.usecases;

import br.com.alura.codechella.application.gateways.RepositorioDeEvento;
import br.com.alura.codechella.domain.evento.Evento;
import br.com.alura.codechella.domain.ingresso.Definicao;
import br.com.alura.codechella.domain.ingresso.Setor;
import java.util.Optional;
import java.util.UUID;

public class ReporEstoque {

    private final RepositorioDeEvento repositorio;

    public ReporEstoque(RepositorioDeEvento repositorio) {
        this.repositorio = repositorio;
    }

    public Optional<Evento> reporEstoque(
            UUID uuid, Setor setor, Definicao definicao, int quantidade) {

        return repositorio.reporEstoque(
                uuid, setor, definicao, quantidade);
    }
}
