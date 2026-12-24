package br.com.alura.codechella.infra.gateways;

import br.com.alura.codechella.domain.evento.Categoria;
import br.com.alura.codechella.domain.evento.Endereco;
import br.com.alura.codechella.domain.evento.Evento;
import br.com.alura.codechella.domain.ingresso.Definicao;
import br.com.alura.codechella.domain.ingresso.Setor;
import br.com.alura.codechella.domain.ingresso.TipoIngresso;
import br.com.alura.codechella.infra.evento.EventoEntity;
import br.com.alura.codechella.infra.ingresso.TipoIngressoEntity;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class EventoEntityMapperTest {

    private final EventoEntityMapper mapper = new EventoEntityMapper();
    private Evento criarEvento() {
        Endereco endereco = new Endereco(
                "70000-000", 100, "Area de eventos"
        );

        Evento evento = new Evento(
                Categoria.FESTIVAL,
                "CodeChella",
                LocalDateTime.of(2026, 12, 20, 18, 0),
                endereco
        );

        evento.incluiNovoTipoDeIngressoAoEvento(
                new TipoIngresso(
                        Setor.PISTA,
                        Definicao.INTEIRA,
                        150.0,
                        100
                )
        );

        return evento;
    }
    @Test
    void deveConverterEventoParaEntity() {
        Evento evento = criarEvento();

        EventoEntity entity = mapper.toEntity(evento);

        assertEquals(evento.getUuid(), entity.getUuid());
        assertEquals(evento.getCategoria(), entity.getCategoria());
        assertEquals(evento.getDescricao(), entity.getDescricao());
        assertEquals(evento.getDateTime(), entity.getData());

        assertEquals("70000-000", entity.getEndereco().getCep());
        assertEquals(100, entity.getEndereco().getNumero());
        assertEquals("Area de eventos", entity.getEndereco().getComplemento());

        assertEquals(1, entity.getTipoIngressos().size());

        TipoIngressoEntity tipo = entity.getTipoIngressos().get(0);

        assertEquals(Setor.PISTA, tipo.getSetor());
        assertEquals(Definicao.INTEIRA, tipo.getDefinicao());
        assertEquals(150.0, tipo.getValor());
        assertEquals(100, tipo.getTotalDisponivel());

        assertSame(entity, tipo.getEvento());
    }

    @Test
    void deveConverterEntityParaEvento() {
        Evento original = criarEvento();
        EventoEntity entity = mapper.toEntity(original);
        Evento evento = mapper.toDomain(entity);
        assertEquals(original.getUuid(), evento.getUuid());
        assertEquals(original.getCategoria(), evento.getCategoria());
        assertEquals(original.getDescricao(), evento.getDescricao());
        assertEquals(original.getDateTime(), evento.getDateTime());
        assertEquals("70000-000", evento.getEndereco().getCep());
        assertEquals(100, evento.getEndereco().getNumero());
        assertEquals("Area de eventos", evento.getEndereco().getComplemento());

        assertEquals(1, evento.getTipoIngressos().size());

        TipoIngresso tipo = evento.getTipoIngressos().get(0);

        assertEquals(Setor.PISTA, tipo.getSetor());
        assertEquals(Definicao.INTEIRA, tipo.getDefinicao());
        assertEquals(150.0, tipo.getValor());
        assertEquals(100, tipo.getTotalDisponivel());
    }

    @Test
    void deveAtualizarEstoquePreservandoIdentificadores() {
        Evento evento = criarEvento();
        EventoEntity entity = mapper.toEntity(evento);

        entity.setId(1L);

        TipoIngressoEntity tipo = entity.getTipoIngressos().get(0);
        tipo.setId(10L);

        evento.reduzirEstoqueDeIngresso(
                Setor.PISTA, Definicao.INTEIRA, 30);

        mapper.atualizarEstoque(evento, entity);

        assertEquals(70, tipo.getTotalDisponivel());
        assertEquals(1L, entity.getId());
        assertEquals(10L, tipo.getId());
        assertSame(tipo, entity.getTipoIngressos().get(0));
        assertSame(entity, tipo.getEvento());
    }

    @Test
    void deveAtualizarEstoqueDeMultiplosTiposDeIngresso() {
        Evento evento = criarEvento();

        evento.incluiNovoTipoDeIngressoAoEvento(
                new TipoIngresso(
                        Setor.CAMAROTE, Definicao.INTEIRA, 300.0, 50));

        EventoEntity entity = mapper.toEntity(evento);

        evento.reduzirEstoqueDeIngresso(
                Setor.PISTA, Definicao.INTEIRA, 30);

        evento.reporEstoqueDeIngresso(
                Setor.CAMAROTE, Definicao.INTEIRA, 20);

        mapper.atualizarEstoque(evento, entity);

        assertEquals(70, entity.getTipoIngressos()
                .get(0).getTotalDisponivel());

        assertEquals(70, entity.getTipoIngressos()
                .get(1).getTotalDisponivel());
    }

    @Test
    void deveImpedirAtualizacaoDeEventosDiferentes() {
        Evento primeiroEvento = criarEvento();
        Evento segundoEvento = criarEvento();

        EventoEntity entity = mapper.toEntity(segundoEvento);

        primeiroEvento.reduzirEstoqueDeIngresso(
                Setor.PISTA, Definicao.INTEIRA, 30);

        assertThrows(IllegalArgumentException.class,
                () -> mapper.atualizarEstoque(primeiroEvento, entity));

        assertEquals(100, entity.getTipoIngressos()
                .get(0).getTotalDisponivel());
    }

    @Test
    void deveImpedirAtualizacaoParcialDeEstoque() {
        Evento evento = criarEvento();
        EventoEntity entity = mapper.toEntity(evento);

        TipoIngressoEntity outroTipo = new TipoIngressoEntity(
                Setor.CAMAROTE, Definicao.INTEIRA, 300.0, 50);

        outroTipo.setEvento(entity);
        entity.getTipoIngressos().add(outroTipo);

        evento.reduzirEstoqueDeIngresso(
                Setor.PISTA, Definicao.INTEIRA, 30);

        assertThrows(IllegalArgumentException.class,
                () -> mapper.atualizarEstoque(evento, entity));

        assertEquals(100, entity.getTipoIngressos()
                .get(0).getTotalDisponivel());

        assertEquals(50, outroTipo.getTotalDisponivel());
    }

    @Test
    void deveImpedirAtualizacaoComTipoAdicionalNoDominio() {
        Evento evento = criarEvento();
        EventoEntity entity = mapper.toEntity(evento);

        evento.incluiNovoTipoDeIngressoAoEvento(
                new TipoIngresso(
                        Setor.CAMAROTE,
                        Definicao.INTEIRA,
                        300.0,
                        50));

        evento.reduzirEstoqueDeIngresso(
                Setor.PISTA, Definicao.INTEIRA, 30);

        assertThrows(IllegalArgumentException.class,
                () -> mapper.atualizarEstoque(evento, entity));

        assertEquals(100, entity.getTipoIngressos()
                .get(0).getTotalDisponivel());

        assertEquals(1, entity.getTipoIngressos().size());
    }

    @Test
    void devePreservarEstoqueAtualizadoAoReconstruirEvento() {
        Evento original = criarEvento();
        EventoEntity entity = mapper.toEntity(original);

        original.reduzirEstoqueDeIngresso(
                Setor.PISTA, Definicao.INTEIRA, 30);

        mapper.atualizarEstoque(original, entity);

        Evento reconstruido = mapper.toDomain(entity);

        TipoIngresso ingresso = reconstruido.buscarTipoIngresso(
                Setor.PISTA, Definicao.INTEIRA).orElseThrow();

        assertEquals(original.getUuid(), reconstruido.getUuid());
        assertEquals(70, ingresso.getTotalDisponivel());
        assertTrue(ingresso.possuiDisponibilidade());
    }

    @Test
    void deveReconstruirEventoComEstoqueEsgotadoEPermitirReposicao() {
        Evento original = criarEvento();
        EventoEntity entity = mapper.toEntity(original);

        original.reduzirEstoqueDeIngresso(
                Setor.PISTA, Definicao.INTEIRA, 100);

        mapper.atualizarEstoque(original, entity);

        Evento reconstruido = mapper.toDomain(entity);

        TipoIngresso ingresso = reconstruido.buscarTipoIngresso(
                Setor.PISTA, Definicao.INTEIRA).orElseThrow();

        assertEquals(0, ingresso.getTotalDisponivel());
        assertFalse(ingresso.possuiDisponibilidade());

        reconstruido.reporEstoqueDeIngresso(
                Setor.PISTA, Definicao.INTEIRA, 40);

        mapper.atualizarEstoque(reconstruido, entity);

        assertEquals(40, ingresso.getTotalDisponivel());
        assertTrue(ingresso.possuiDisponibilidade());
        assertEquals(40, entity.getTipoIngressos()
                .get(0).getTotalDisponivel());
    }

    @Test
    void deveImpedirAtualizacaoComTiposDuplicadosNaEntidade() {
        Evento evento = criarEvento();

        evento.incluiNovoTipoDeIngressoAoEvento(
                new TipoIngresso(
                        Setor.CAMAROTE, Definicao.INTEIRA, 300.0, 50));

        EventoEntity entity = mapper.toEntity(evento);

        TipoIngressoEntity primeiro = entity.getTipoIngressos().get(0);
        TipoIngressoEntity segundo = entity.getTipoIngressos().get(1);

        segundo.setSetor(Setor.PISTA);

        evento.reduzirEstoqueDeIngresso(
                Setor.PISTA, Definicao.INTEIRA, 30);

        assertThrows(IllegalArgumentException.class,
                () -> mapper.atualizarEstoque(evento, entity));

        assertEquals(100, primeiro.getTotalDisponivel());
        assertEquals(50, segundo.getTotalDisponivel());
    }

    @Test
    void deveImpedirAtualizacaoComTipoSemCorrespondencia() {
        Evento evento = criarEvento();

        evento.incluiNovoTipoDeIngressoAoEvento(
                new TipoIngresso(
                        Setor.CAMAROTE, Definicao.INTEIRA, 300.0, 50));

        EventoEntity entity = mapper.toEntity(evento);

        TipoIngressoEntity primeiro = entity.getTipoIngressos().get(0);
        TipoIngressoEntity segundo = entity.getTipoIngressos().get(1);

        segundo.setDefinicao(Definicao.MEIA);

        evento.reduzirEstoqueDeIngresso(
                Setor.PISTA, Definicao.INTEIRA, 30);

        assertThrows(IllegalArgumentException.class,
                () -> mapper.atualizarEstoque(evento, entity));

        assertEquals(100, primeiro.getTotalDisponivel());
        assertEquals(50, segundo.getTotalDisponivel());
    }
}