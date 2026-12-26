package br.com.alura.codechella.infra.gateways;

import br.com.alura.codechella.domain.evento.Evento;
import br.com.alura.codechella.infra.evento.EventoEntity;
import br.com.alura.codechella.infra.evento.EventoRepository;
import org.junit.jupiter.api.Test;
import br.com.alura.codechella.domain.ingresso.TipoIngresso;
import br.com.alura.codechella.domain.ingresso.Setor;
import br.com.alura.codechella.domain.ingresso.Definicao;
import java.util.List;
import br.com.alura.codechella.infra.ingresso.TipoRepository;
import br.com.alura.codechella.infra.ingresso.TipoIngressoEntity;
import java.util.Optional;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RepositorioDeEventoJpaTest {

    private final EventoRepository repository = mock(EventoRepository.class);
    private final EventoEntityMapper mapper = mock(EventoEntityMapper.class);
    private final TipoRepository tipoRepository = mock(TipoRepository.class);
    private final RepositorioDeEventoJpa repositorio = new RepositorioDeEventoJpa(repository, mapper, tipoRepository);

    @Test
    void deveListarTodosOsEventos() {
        EventoEntity entity = new EventoEntity();
        Evento evento = mock(Evento.class);

        when(repository.findAll()).thenReturn(List.of(entity));
        when(mapper.toDomain(entity)).thenReturn(evento);

        List<Evento> resultado = repositorio.listarTodos();

        assertEquals(1, resultado.size());
        assertSame(evento, resultado.get(0));

        verify(repository).findAll();
        verify(mapper).toDomain(entity);
    }

    @Test
    void deveRetornarListaVaziaQuandoNaoExistiremEventos() {
        when(repository.findAll()).thenReturn(List.of());

        List<Evento> resultado = repositorio.listarTodos();

        assertTrue(resultado.isEmpty());

        verify(repository).findAll();
        verifyNoInteractions(mapper);
    }

    @Test
    void deveCadastrarEvento() {
        Evento evento = mock(Evento.class);
        Evento eventoSalvo = mock(Evento.class);

        EventoEntity entity = new EventoEntity();
        EventoEntity entitySalva = new EventoEntity();
        entitySalva.setId(1L);

        when(evento.getTipoIngressos()).thenReturn(List.of());
        when(mapper.toEntity(evento)).thenReturn(entity);
        when(repository.save(entity)).thenReturn(entitySalva);
        when(mapper.toDomain(entitySalva)).thenReturn(eventoSalvo);
        Evento resultado = repositorio.cadastrarEvento(evento);
        assertSame(eventoSalvo, resultado);

        verify(mapper).toEntity(evento);
        verify(repository).save(entity);
        verify(mapper).toDomain(entitySalva);
    }

    @Test
    void deveImpedirCadastroDeEventoComTiposDeIngresso() {
        Evento evento = mock(Evento.class);
        TipoIngresso tipoIngresso = mock(TipoIngresso.class);

        when(evento.getTipoIngressos())
                .thenReturn(List.of(tipoIngresso));

        assertThrows(
                IllegalArgumentException.class,
                () -> repositorio.cadastrarEvento(evento)
        );

        verifyNoInteractions(repository, mapper);
    }


    @Test
    void deveBuscarEventoPorUuid() {
        UUID uuid = UUID.randomUUID();

        EventoEntity entity = new EventoEntity();
        entity.setUuid(uuid);

        Evento evento = mock(Evento.class);

        when(repository.findByUuid(uuid))
                .thenReturn(Optional.of(entity));

        when(mapper.toDomain(entity))
                .thenReturn(evento);

        Optional<Evento> resultado = repositorio.buscarPorUuid(uuid);

        assertTrue(resultado.isPresent());
        assertSame(evento, resultado.get());

        verify(repository).findByUuid(uuid);
        verify(mapper).toDomain(entity);
    }

    @Test
    void deveRetornarOptionalVazioQuandoEventoNaoExistir() {
        UUID uuid = UUID.randomUUID();

        when(repository.findByUuid(uuid))
                .thenReturn(Optional.empty());

        Optional<Evento> resultado = repositorio.buscarPorUuid(uuid);

        assertTrue(resultado.isEmpty());

        verify(repository).findByUuid(uuid);
        verifyNoInteractions(mapper);
    }

    @Test
    void deveReduzirEstoqueDeEventoExistente() {
        UUID uuid = UUID.randomUUID();

        EventoEntity entity = new EventoEntity();
        Evento evento = mock(Evento.class);

        when(repository.buscarPorUuidParaAtualizacao(uuid))
                .thenReturn(Optional.of(entity));

        when(mapper.toDomain(entity)).thenReturn(evento);

        Optional<Evento> resultado = repositorio.reduzirEstoque(
                uuid, Setor.PISTA, Definicao.INTEIRA, 30);

        assertTrue(resultado.isPresent());
        assertSame(evento, resultado.get());

        verify(repository).buscarPorUuidParaAtualizacao(uuid);

        verify(evento).reduzirEstoqueDeIngresso(
                Setor.PISTA, Definicao.INTEIRA, 30);

        verify(mapper).atualizarEstoque(evento, entity);
    }
    @Test
    void deveReporEstoqueDeEventoExistente() {
        UUID uuid = UUID.randomUUID();

        EventoEntity entity = new EventoEntity();
        Evento evento = mock(Evento.class);

        when(repository.buscarPorUuidParaAtualizacao(uuid))
                .thenReturn(Optional.of(entity));

        when(mapper.toDomain(entity)).thenReturn(evento);

        Optional<Evento> resultado = repositorio.reporEstoque(
                uuid, Setor.PISTA, Definicao.INTEIRA, 50);

        assertTrue(resultado.isPresent());
        assertSame(evento, resultado.get());

        verify(repository).buscarPorUuidParaAtualizacao(uuid);

        verify(evento).reporEstoqueDeIngresso(
                Setor.PISTA, Definicao.INTEIRA, 50);

        verify(mapper).atualizarEstoque(evento, entity);
    }

    @Test
    void deveRetornarVazioAoReduzirEstoqueDeEventoInexistente() {
        UUID uuid = UUID.randomUUID();

        when(repository.buscarPorUuidParaAtualizacao(uuid))
                .thenReturn(Optional.empty());

        Optional<Evento> resultado = repositorio.reduzirEstoque(
                uuid, Setor.PISTA, Definicao.INTEIRA, 30);

        assertTrue(resultado.isEmpty());

        verify(repository).buscarPorUuidParaAtualizacao(uuid);
        verifyNoInteractions(mapper);
    }

    @Test
    void deveRetornarVazioAoReporEstoqueDeEventoInexistente() {
        UUID uuid = UUID.randomUUID();

        when(repository.buscarPorUuidParaAtualizacao(uuid))
                .thenReturn(Optional.empty());

        Optional<Evento> resultado = repositorio.reporEstoque(
                uuid, Setor.PISTA, Definicao.INTEIRA, 50);

        assertTrue(resultado.isEmpty());

        verify(repository).buscarPorUuidParaAtualizacao(uuid);
        verifyNoInteractions(mapper);
    }

    @Test
    void deveImpedirAtualizacaoQuandoReducaoDeEstoqueForInvalida() {
        UUID uuid = UUID.randomUUID();

        EventoEntity entity = new EventoEntity();
        Evento evento = mock(Evento.class);

        when(repository.buscarPorUuidParaAtualizacao(uuid))
                .thenReturn(Optional.of(entity));

        when(mapper.toDomain(entity)).thenReturn(evento);

        doThrow(new IllegalArgumentException(
                "Estoque insuficiente de ingressos."))
                .when(evento).reduzirEstoqueDeIngresso(
                        Setor.PISTA, Definicao.INTEIRA, 150);

        assertThrows(IllegalArgumentException.class,
                () -> repositorio.reduzirEstoque(
                        uuid, Setor.PISTA, Definicao.INTEIRA, 150));

        verify(mapper, never()).atualizarEstoque(evento, entity);
    }

    @Test
    void deveCadastrarTipoIngressoEmEventoExistente() {
        UUID uuid = UUID.randomUUID();

        EventoEntity entity = new EventoEntity();
        entity.setUuid(uuid);
        entity.setId(1L);

        Evento evento = mock(Evento.class);

        TipoIngresso tipo = new TipoIngresso(
                Setor.PISTA, Definicao.INTEIRA, 150.0, 100);

        TipoIngressoEntity tipoEntity = new TipoIngressoEntity(
                Setor.PISTA, Definicao.INTEIRA, 150.0, 100);

        when(repository.buscarPorUuidParaAtualizacao(uuid))
                .thenReturn(Optional.of(entity));

        when(mapper.toDomain(entity)).thenReturn(evento);

        when(mapper.toTipoIngressoEntity(tipo))
                .thenReturn(tipoEntity);

        Optional<Evento> resultado =
                repositorio.cadastrarTipoIngresso(uuid, tipo);

        assertTrue(resultado.isPresent());
        assertSame(evento, resultado.get());

        assertEquals(1L, entity.getId());
        assertEquals(1, entity.getTipoIngressos().size());
        assertSame(tipoEntity, entity.getTipoIngressos().get(0));
        assertSame(entity, tipoEntity.getEvento());

        verify(evento).incluiNovoTipoDeIngressoAoEvento(tipo);
        verify(tipoRepository).save(tipoEntity);
        verify(repository, never()).save(any(EventoEntity.class));
    }

    @Test
    void deveRetornarVazioAoCadastrarTipoEmEventoInexistente() {
        UUID uuid = UUID.randomUUID();

        TipoIngresso tipo = new TipoIngresso(
                Setor.PISTA, Definicao.INTEIRA, 150.0, 100);

        when(repository.buscarPorUuidParaAtualizacao(uuid))
                .thenReturn(Optional.empty());

        Optional<Evento> resultado =
                repositorio.cadastrarTipoIngresso(uuid, tipo);

        assertTrue(resultado.isEmpty());

        verify(repository).buscarPorUuidParaAtualizacao(uuid);
        verifyNoInteractions(mapper, tipoRepository);
    }

    @Test
    void deveImpedirPersistenciaDeTipoIngressoDuplicado() {
        UUID uuid = UUID.randomUUID();

        EventoEntity entity = new EventoEntity();
        Evento evento = mock(Evento.class);

        TipoIngresso tipo = new TipoIngresso(
                Setor.PISTA, Definicao.INTEIRA, 150.0, 100);

        when(repository.buscarPorUuidParaAtualizacao(uuid))
                .thenReturn(Optional.of(entity));

        when(mapper.toDomain(entity)).thenReturn(evento);

        doThrow(new IllegalArgumentException(
                "Tipo de ingresso duplicado."))
                .when(evento).incluiNovoTipoDeIngressoAoEvento(tipo);

        assertThrows(IllegalArgumentException.class,
                () -> repositorio.cadastrarTipoIngresso(uuid, tipo));

        assertTrue(entity.getTipoIngressos().isEmpty());

        verify(mapper, never()).toTipoIngressoEntity(tipo);
        verifyNoInteractions(tipoRepository);
    }

}
