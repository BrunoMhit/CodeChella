package br.com.alura.codechella.infra.gateways;

import br.com.alura.codechella.application.gateways.RepositorioDeEvento;
import br.com.alura.codechella.domain.evento.Evento;
import br.com.alura.codechella.infra.evento.EventoRepository;
import org.springframework.transaction.annotation.Transactional;
import br.com.alura.codechella.infra.evento.EventoEntity;
import java.util.Optional;
import java.util.UUID;

import java.util.List;
import java.util.stream.Collectors;

public class RepositorioDeEventoJpa implements RepositorioDeEvento {
    private final EventoRepository repositorio;
    private final EventoEntityMapper mapper;

    public RepositorioDeEventoJpa(EventoRepository repositorio, EventoEntityMapper mapper) {
        this.repositorio = repositorio;
        this.mapper = mapper;
    }


    @Override
    public Evento cadastrarEvento(Evento evento) {
        if (!evento.getTipoIngressos().isEmpty()) {
            throw new IllegalArgumentException(
                    "O início do cadastro do evento não deve ter os tipos de ingresso."
            );
        }

        EventoEntity entity = mapper.toEntity(evento);
        EventoEntity salvo = repositorio.save(entity);

        return mapper.toDomain(salvo);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Evento> listarTodos() {
        return repositorio.findAll().stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Evento> buscarPorUuid(UUID uuid) {
        return repositorio.findByUuid(uuid).map(mapper::toDomain);
    }
}
