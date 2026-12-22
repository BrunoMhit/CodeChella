package br.com.alura.codechella.domain.evento;

import br.com.alura.codechella.domain.ingresso.Definicao;
import br.com.alura.codechella.domain.ingresso.Setor;
import br.com.alura.codechella.domain.ingresso.TipoIngresso;
import org.junit.jupiter.api.Test;
import java.util.Optional;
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

    @Test
    void deveEncontrarTipoIngressoPorSetorEDefinicao() {
        Evento evento = criarEventoDeTeste();

        TipoIngresso primeiro = new TipoIngresso(
                Setor.PISTA, Definicao.INTEIRA, 150.0, 100);

        TipoIngresso segundo = new TipoIngresso(
                Setor.PISTA, Definicao.MEIA, 75.0, 50);

        evento.incluiNovoTipoDeIngressoAoEvento(primeiro);
        evento.incluiNovoTipoDeIngressoAoEvento(segundo);

        Optional<TipoIngresso> resultado =
                evento.buscarTipoIngresso(Setor.PISTA, Definicao.MEIA);

        assertTrue(resultado.isPresent());
        assertSame(segundo, resultado.get());
    }

    @Test
    void deveRetornarVazioQuandoTipoIngressoNaoExistir() {
        Evento evento = criarEventoDeTeste();

        evento.incluiNovoTipoDeIngressoAoEvento(
                new TipoIngresso(
                        Setor.PISTA, Definicao.INTEIRA, 150.0, 100));

        assertTrue(evento.buscarTipoIngresso(
                Setor.CAMAROTE, Definicao.INTEIRA).isEmpty());

        assertTrue(evento.buscarTipoIngresso(
                Setor.PISTA, Definicao.MEIA).isEmpty());
    }

    @Test
    void deveRetornarVazioQuandoEventoNaoPossuirIngressos() {
        Evento evento = criarEventoDeTeste();

        assertTrue(evento.buscarTipoIngresso(
                Setor.PISTA, Definicao.INTEIRA).isEmpty());
    }

    @Test
    void deveImpedirBuscaComSetorNulo() {
        Evento evento = criarEventoDeTeste();

        assertThrows(IllegalArgumentException.class,
                () -> evento.buscarTipoIngresso(
                        null, Definicao.INTEIRA));
    }

    @Test
    void deveImpedirBuscaComDefinicaoNula() {
        Evento evento = criarEventoDeTeste();

        assertThrows(IllegalArgumentException.class,
                () -> evento.buscarTipoIngresso(
                        Setor.PISTA, null));
    }

    @Test
    void deveReduzirEstoqueDeIngressoDoEvento() {
        Evento evento = criarEventoDeTeste();

        TipoIngresso ingresso = new TipoIngresso(
                Setor.PISTA, Definicao.INTEIRA, 150.0, 100);

        TipoIngresso outroIngresso = new TipoIngresso(
                Setor.PISTA, Definicao.MEIA, 75.0, 50);

        evento.incluiNovoTipoDeIngressoAoEvento(ingresso);
        evento.incluiNovoTipoDeIngressoAoEvento(outroIngresso);

        evento.reduzirEstoqueDeIngresso(
                Setor.PISTA, Definicao.INTEIRA, 30);

        assertEquals(70, ingresso.getTotalDisponivel());
        assertEquals(50, outroIngresso.getTotalDisponivel());
    }

    @Test
    void deveReporEstoqueDeIngressoDoEvento() {
        Evento evento = criarEventoDeTeste();

        TipoIngresso ingresso = new TipoIngresso(
                Setor.PISTA, Definicao.INTEIRA, 150.0, 100);

        evento.incluiNovoTipoDeIngressoAoEvento(ingresso);

        evento.reporEstoqueDeIngresso(
                Setor.PISTA, Definicao.INTEIRA, 50);

        assertEquals(150, ingresso.getTotalDisponivel());
    }

    @Test
    void deveImpedirReducaoDeIngressoInexistente() {
        Evento evento = criarEventoDeTeste();

        assertThrows(IllegalArgumentException.class,
                () -> evento.reduzirEstoqueDeIngresso(
                        Setor.PISTA, Definicao.INTEIRA, 10));
    }

    @Test
    void deveImpedirReposicaoDeIngressoInexistente() {
        Evento evento = criarEventoDeTeste();

        assertThrows(IllegalArgumentException.class,
                () -> evento.reporEstoqueDeIngresso(
                        Setor.PISTA, Definicao.INTEIRA, 10));
    }

    @Test
    void deveImpedirReducaoComEstoqueInsuficiente() {
        Evento evento = criarEventoDeTeste();

        TipoIngresso ingresso = new TipoIngresso(
                Setor.PISTA, Definicao.INTEIRA, 150.0, 100);

        evento.incluiNovoTipoDeIngressoAoEvento(ingresso);

        assertThrows(IllegalArgumentException.class,
                () -> evento.reduzirEstoqueDeIngresso(
                        Setor.PISTA, Definicao.INTEIRA, 150));

        assertEquals(100, ingresso.getTotalDisponivel());
    }

    @Test
    void deveImpedirReposicaoComQuantidadeInvalida() {
        Evento evento = criarEventoDeTeste();

        TipoIngresso ingresso = new TipoIngresso(
                Setor.PISTA, Definicao.INTEIRA, 150.0, 100);

        evento.incluiNovoTipoDeIngressoAoEvento(ingresso);

        assertThrows(IllegalArgumentException.class,
                () -> evento.reporEstoqueDeIngresso(
                        Setor.PISTA, Definicao.INTEIRA, -10));

        assertEquals(100, ingresso.getTotalDisponivel());
    }

    @Test
    void deveGerenciarOperacoesSucessivasDeEstoque() {
        Evento evento = criarEventoDeTeste();

        TipoIngresso ingresso = new TipoIngresso(
                Setor.PISTA, Definicao.INTEIRA, 150.0, 100);

        evento.incluiNovoTipoDeIngressoAoEvento(ingresso);

        evento.reduzirEstoqueDeIngresso(
                Setor.PISTA, Definicao.INTEIRA, 30);

        evento.reporEstoqueDeIngresso(
                Setor.PISTA, Definicao.INTEIRA, 20);

        evento.reduzirEstoqueDeIngresso(
                Setor.PISTA, Definicao.INTEIRA, 10);

        assertEquals(80, ingresso.getTotalDisponivel());
        assertTrue(ingresso.possuiDisponibilidade());
    }

    @Test
    void deveRestabelecerDisponibilidadeDeIngressoDoEvento() {
        Evento evento = criarEventoDeTeste();

        TipoIngresso ingresso = new TipoIngresso(
                Setor.PISTA, Definicao.INTEIRA, 150.0, 100);

        evento.incluiNovoTipoDeIngressoAoEvento(ingresso);

        evento.reduzirEstoqueDeIngresso(
                Setor.PISTA, Definicao.INTEIRA, 100);

        assertEquals(0, ingresso.getTotalDisponivel());
        assertFalse(ingresso.possuiDisponibilidade());

        evento.reporEstoqueDeIngresso(
                Setor.PISTA, Definicao.INTEIRA, 50);

        assertEquals(50, ingresso.getTotalDisponivel());
        assertTrue(ingresso.possuiDisponibilidade());
    }

    @Test
    void devePreservarEstoqueAposOperacaoInvalida() {
        Evento evento = criarEventoDeTeste();

        TipoIngresso ingresso = new TipoIngresso(
                Setor.PISTA, Definicao.INTEIRA, 150.0, 100);

        evento.incluiNovoTipoDeIngressoAoEvento(ingresso);

        evento.reduzirEstoqueDeIngresso(
                Setor.PISTA, Definicao.INTEIRA, 30);

        assertThrows(IllegalArgumentException.class,
                () -> evento.reduzirEstoqueDeIngresso(
                        Setor.PISTA, Definicao.INTEIRA, 80));

        assertEquals(70, ingresso.getTotalDisponivel());

        evento.reporEstoqueDeIngresso(
                Setor.PISTA, Definicao.INTEIRA, 20);

        assertEquals(90, ingresso.getTotalDisponivel());
    }

    @Test
    void deveManterEstoquesIndependentesAoReduzirIngressos() {
        Evento primeiroEvento = criarEventoDeTeste();
        Evento segundoEvento = criarEventoDeTeste();

        TipoIngresso primeiroIngresso = new TipoIngresso(
                Setor.PISTA, Definicao.INTEIRA, 150.0, 100);

        TipoIngresso segundoIngresso = new TipoIngresso(
                Setor.PISTA, Definicao.INTEIRA, 150.0, 200);

        primeiroEvento.incluiNovoTipoDeIngressoAoEvento(primeiroIngresso);
        segundoEvento.incluiNovoTipoDeIngressoAoEvento(segundoIngresso);

        primeiroEvento.reduzirEstoqueDeIngresso(
                Setor.PISTA, Definicao.INTEIRA, 30);

        assertEquals(70, primeiroIngresso.getTotalDisponivel());
        assertEquals(200, segundoIngresso.getTotalDisponivel());
    }

    @Test
    void deveManterEstoquesIndependentesAoReporIngressos() {
        Evento primeiroEvento = criarEventoDeTeste();
        Evento segundoEvento = criarEventoDeTeste();

        TipoIngresso primeiroIngresso = new TipoIngresso(
                Setor.PISTA, Definicao.INTEIRA, 150.0, 100);

        TipoIngresso segundoIngresso = new TipoIngresso(
                Setor.PISTA, Definicao.INTEIRA, 150.0, 200);

        primeiroEvento.incluiNovoTipoDeIngressoAoEvento(primeiroIngresso);
        segundoEvento.incluiNovoTipoDeIngressoAoEvento(segundoIngresso);

        primeiroEvento.reporEstoqueDeIngresso(
                Setor.PISTA, Definicao.INTEIRA, 50);

        assertEquals(150, primeiroIngresso.getTotalDisponivel());
        assertEquals(200, segundoIngresso.getTotalDisponivel());
    }
}