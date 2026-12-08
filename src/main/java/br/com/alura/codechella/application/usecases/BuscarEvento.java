package br.com.alura.codechella.application.usecases;


import br.com.alura.codechella.application.gateways.RepositorioDeEvento;
import br.com.alura.codechella.domain.evento.Evento;
import java.util.Optional;
import java.util.UUID;


public class BuscarEvento {
    private final RepositorioDeEvento repositorio;
    public BuscarEvento(RepositorioDeEvento repositorio){
        this.repositorio = repositorio;
    }

    public Optional<Evento> buscarPorUuid(UUID uuid){
        return this.repositorio.buscarPorUuid(uuid);
    }
}
