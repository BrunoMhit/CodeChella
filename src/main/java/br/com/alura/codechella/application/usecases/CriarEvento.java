package br.com.alura.codechella.application.usecases;

import br.com.alura.codechella.application.gateways.RepositorioDeEvento;
import br.com.alura.codechella.domain.evento.Evento;

public class CriarEvento {

    private final RepositorioDeEvento repositorio;

    public CriarEvento(RepositorioDeEvento repositorio){
        this.repositorio = repositorio;
    }

    public Evento cadastrarEvento(Evento evento){
        return repositorio.cadastrarEvento(evento);
    }
}
