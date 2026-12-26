package br.com.alura.codechella.infra.gateways;

import br.com.alura.codechella.application.gateways.RepositorioDeEvento;
import br.com.alura.codechella.domain.evento.Evento;
import br.com.alura.codechella.infra.evento.EventoRepository;
import org.springframework.transaction.annotation.Transactional;
import br.com.alura.codechella.infra.evento.EventoEntity;
import java.util.Optional;
import java.util.UUID;
import br.com.alura.codechella.domain.ingresso.Setor;
import br.com.alura.codechella.domain.ingresso.Definicao;
import java.util.List;
import java.util.stream.Collectors;
import br.com.alura.codechella.domain.ingresso.TipoIngresso;
import br.com.alura.codechella.infra.ingresso.TipoIngressoEntity;
import br.com.alura.codechella.infra.ingresso.TipoRepository;

public class RepositorioDeEventoJpa implements RepositorioDeEvento {
    private final EventoRepository repositorio;
    private final EventoEntityMapper mapper;
    private final TipoRepository tipoRepository;

    public RepositorioDeEventoJpa(
            EventoRepository repositorio,
            EventoEntityMapper mapper,
            TipoRepository tipoRepository) {

        this.repositorio = repositorio;
        this.mapper = mapper;
        this.tipoRepository = tipoRepository;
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

    @Override
    @Transactional
    public Optional<Evento> reduzirEstoque(
            UUID uuid, Setor setor, Definicao definicao, int quantidade) {
        return repositorio.buscarPorUuidParaAtualizacao(uuid)
                .map(entity -> {
                    Evento evento = mapper.toDomain(entity);
                    evento.reduzirEstoqueDeIngresso(setor, definicao, quantidade);mapper.atualizarEstoque(evento, entity);
                    return evento;
                });
    }

    @Override
    @Transactional
    public Optional<Evento> reporEstoque(
            UUID uuid, Setor setor, Definicao definicao, int quantidade) {
        return repositorio.buscarPorUuidParaAtualizacao(uuid)
                .map(entity -> {Evento evento = mapper.toDomain(entity);evento.reporEstoqueDeIngresso(setor, definicao, quantidade);
                    mapper.atualizarEstoque(evento, entity);
                    return evento;
                });
    }

    @Override
    @Transactional
    public Optional<Evento> cadastrarTipoIngresso(
            UUID uuid, TipoIngresso tipoIngresso) {

        return repositorio.buscarPorUuidParaAtualizacao(uuid)
                .map(entity -> {

                    Evento evento = mapper.toDomain(entity);

                    evento.incluiNovoTipoDeIngressoAoEvento(tipoIngresso);

                    TipoIngressoEntity tipoEntity =
                            mapper.toTipoIngressoEntity(tipoIngresso);

                    entity.adicionarTipoIngresso(tipoEntity);

                    tipoRepository.save(tipoEntity);

                    return evento;
                });
    }
}
