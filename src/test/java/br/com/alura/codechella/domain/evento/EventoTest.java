package br.com.alura.codechella.domain.evento;

import br.com.alura.codechella.domain.ingresso.Definicao;
import br.com.alura.codechella.domain.ingresso.Setor;
import br.com.alura.codechella.domain.ingresso.TipoIngresso;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class EventoTest {

    private Evento criarEventoDeTeste() {
        return new Evento(
                Categoria.FESTIVAL,
                "CodeChella",
                LocalDateTime.now().plusMonths(1),
                new Endereco("10000-000", 100, "Area de festival")
        );
    }
    @Test
    void deveIncluirTipoIngressoValido() {
        Evento evento = criarEventoDeTeste();

        TipoIngresso ingresso = new TipoIngresso(
                Setor.PISTA, Definicao.INTEIRA, 150.0, 100);

        evento.incluiNovoTipoDeIngressoAoEvento(ingresso);

        assertEquals(1, evento.getTipoIngressos().size());
        assertSame(ingresso, evento.getTipoIngressos().get(0));
    }

    @Test
    void deveImpedirInclusaoDeTipoIngressoNulo() {
        Evento evento = criarEventoDeTeste();

        assertThrows(IllegalArgumentException.class,
                () -> evento.incluiNovoTipoDeIngressoAoEvento(null));

        assertTrue(evento.getTipoIngressos().isEmpty());
    }

    @Test
    void deveImpedirTiposDeIngressoDuplicados() {
        Evento evento = criarEventoDeTeste();

        TipoIngresso primeiro = new TipoIngresso(
                Setor.PISTA, Definicao.INTEIRA, 150.0, 100);

        TipoIngresso segundo = new TipoIngresso(
                Setor.PISTA, Definicao.INTEIRA, 200.0, 50);

        evento.incluiNovoTipoDeIngressoAoEvento(primeiro);

        assertThrows(IllegalArgumentException.class,
                () -> evento.incluiNovoTipoDeIngressoAoEvento(segundo));

        assertEquals(1, evento.getTipoIngressos().size());
    }

    @Test
    void devePermitirTiposComDefinicoesDiferentes() {
        Evento evento = criarEventoDeTeste();

        evento.incluiNovoTipoDeIngressoAoEvento(
                new TipoIngresso(
                        Setor.PISTA, Definicao.INTEIRA, 150.0, 100));

        evento.incluiNovoTipoDeIngressoAoEvento(
                new TipoIngresso(
                        Setor.PISTA, Definicao.MEIA, 75.0, 100));

        assertEquals(2, evento.getTipoIngressos().size());
    }

    @Test
    void devePermitirTiposComSetoresDiferentes() {
        Evento evento = criarEventoDeTeste();

        evento.incluiNovoTipoDeIngressoAoEvento(
                new TipoIngresso(
                        Setor.PISTA, Definicao.INTEIRA, 150.0, 100));

        evento.incluiNovoTipoDeIngressoAoEvento(
                new TipoIngresso(
                        Setor.CAMAROTE, Definicao.INTEIRA, 300.0, 50));

        assertEquals(2, evento.getTipoIngressos().size());
    }
    @Test
    void deveImpedirModificacaoExternaDaListaDeIngressos() {
        Evento evento = criarEventoDeTeste();

        TipoIngresso ingresso = new TipoIngresso(
                Setor.PISTA, Definicao.INTEIRA, 150.0, 100);

        assertThrows(UnsupportedOperationException.class,
                () -> evento.getTipoIngressos().add(ingresso));

        assertTrue(evento.getTipoIngressos().isEmpty());
    }
}