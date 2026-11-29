package br.com.alura.codechella.application.usecases;

import br.com.alura.codechella.application.gateways.RepositorioDeEvento;
import br.com.alura.codechella.domain.evento.Evento;

import java.util.List;

public class ListarEventos {
    private final RepositorioDeEvento repositorio;

    public ListarEventos(RepositorioDeEvento repositorio){
        this.repositorio = repositorio;
    }

    public List<Evento> obterTodosEventos(){
        return this.repositorio.listarTodos();
    }
}
