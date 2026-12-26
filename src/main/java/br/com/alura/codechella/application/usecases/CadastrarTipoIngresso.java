package br.com.alura.codechella.application.usecases;

import br.com.alura.codechella.application.gateways.RepositorioDeEvento;
import br.com.alura.codechella.domain.evento.Evento;
import br.com.alura.codechella.domain.ingresso.TipoIngresso;

import java.util.Optional;
import java.util.UUID;

public class CadastrarTipoIngresso {

    private final RepositorioDeEvento repositorio;

    public CadastrarTipoIngresso(RepositorioDeEvento repositorio) {
        this.repositorio = repositorio;
    }

    public Optional<Evento> cadastrarTipoIngresso(
            UUID uuid, TipoIngresso tipoIngresso) {
        return repositorio.cadastrarTipoIngresso(uuid, tipoIngresso);
    }
}