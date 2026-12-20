package br.com.alura.codechella.domain.ingresso;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TipoIngressoTest {

    @Test
    void deveCriarTipoIngressoValido() {
        TipoIngresso ingresso = new TipoIngresso(
                Setor.PISTA, Definicao.INTEIRA, 150.0, 100);
        assertEquals(Setor.PISTA, ingresso.getSetor());
        assertEquals(Definicao.INTEIRA, ingresso.getDefinicao());
        assertEquals(150.0, ingresso.getValor());
        assertEquals(100, ingresso.getTotalDisponivel());
    }

    @Test
    void deveImpedirSetorNulo() {
        assertThrows(IllegalArgumentException.class,
                () -> new TipoIngresso(null, Definicao.INTEIRA, 150.0, 100));
    }

    @Test
    void deveImpedirDefinicaoNula() {
        assertThrows(IllegalArgumentException.class,
                () -> new TipoIngresso(Setor.PISTA, null, 150.0, 100));
    }

    @Test
    void deveImpedirValorNulo() {
        assertThrows(IllegalArgumentException.class,
                () -> new TipoIngresso(Setor.PISTA, Definicao.INTEIRA, null, 100));
    }

    @Test
    void deveImpedirValorNegativo() {
        assertThrows(IllegalArgumentException.class,
                () -> new TipoIngresso(Setor.PISTA, Definicao.INTEIRA, -50.0, 100));
    }

    @Test
    void deveImpedirValorNaoFinito() {
        assertThrows(IllegalArgumentException.class,
                () -> new TipoIngresso(Setor.PISTA, Definicao.INTEIRA, Double.NaN, 100));

        assertThrows(IllegalArgumentException.class,
                () -> new TipoIngresso(Setor.PISTA, Definicao.INTEIRA, Double.POSITIVE_INFINITY, 100));
    }

    @Test
    void deveImpedirQuantidadeNegativa() {
        assertThrows(IllegalArgumentException.class, () -> new TipoIngresso(Setor.PISTA, Definicao.INTEIRA, 150.0, -10));
    }

    @Test
    void devePermitirIngressoGratuito() {
        TipoIngresso ingresso = new TipoIngresso(Setor.PISTA, Definicao.INTEIRA, 0.0, 100);
        assertEquals(0.0, ingresso.getValor());
    }

    @Test
    void devePermitirQuantidadeZero() {
        TipoIngresso ingresso = new TipoIngresso(Setor.PISTA, Definicao.INTEIRA, 150.0, 0);
        assertEquals(0, ingresso.getTotalDisponivel());
    }

    @Test
    void devePossuirDisponibilidadeQuandoHouverIngressos() {
        TipoIngresso ingresso = new TipoIngresso(
                Setor.PISTA, Definicao.INTEIRA, 150.0, 100);

        assertTrue(ingresso.possuiDisponibilidade());
    }

    @Test
    void naoDevePossuirDisponibilidadeQuandoEstoqueForZero() {
        TipoIngresso ingresso = new TipoIngresso(
                Setor.PISTA, Definicao.INTEIRA, 150.0, 0);

        assertFalse(ingresso.possuiDisponibilidade());
    }

    @Test
    void deveReduzirEstoqueDeIngressos() {
        TipoIngresso ingresso = new TipoIngresso(
                Setor.PISTA, Definicao.INTEIRA, 150.0, 100);

        ingresso.reduzirEstoque(20);

        assertEquals(80, ingresso.getTotalDisponivel());
        assertTrue(ingresso.possuiDisponibilidade());
    }

    @Test
    void devePermitirEsgotamentoDoEstoque() {
        TipoIngresso ingresso = new TipoIngresso(
                Setor.PISTA, Definicao.INTEIRA, 150.0, 100);

        ingresso.reduzirEstoque(100);

        assertEquals(0, ingresso.getTotalDisponivel());
        assertFalse(ingresso.possuiDisponibilidade());
    }

    @Test
    void deveImpedirReducaoComEstoqueInsuficiente() {
        TipoIngresso ingresso = new TipoIngresso(
                Setor.PISTA, Definicao.INTEIRA, 150.0, 100);

        assertThrows(IllegalArgumentException.class,
                () -> ingresso.reduzirEstoque(150));

        assertEquals(100, ingresso.getTotalDisponivel());
    }

    @Test
    void deveImpedirReducaoComQuantidadeZero() {
        TipoIngresso ingresso = new TipoIngresso(
                Setor.PISTA, Definicao.INTEIRA, 150.0, 100);

        assertThrows(IllegalArgumentException.class,
                () -> ingresso.reduzirEstoque(0));

        assertEquals(100, ingresso.getTotalDisponivel());
    }

    @Test
    void deveImpedirReducaoComQuantidadeNegativa() {
        TipoIngresso ingresso = new TipoIngresso(
                Setor.PISTA, Definicao.INTEIRA, 150.0, 100);

        assertThrows(IllegalArgumentException.class,
                () -> ingresso.reduzirEstoque(-10));

        assertEquals(100, ingresso.getTotalDisponivel());
    }

    @Test
    void deveReporEstoqueDeIngressos() {
        TipoIngresso ingresso = new TipoIngresso(
                Setor.PISTA, Definicao.INTEIRA, 150.0, 100);

        ingresso.reporEstoque(50);

        assertEquals(150, ingresso.getTotalDisponivel());
    }

    @Test
    void deveRestabelecerDisponibilidadeDeIngressoEsgotado() {
        TipoIngresso ingresso = new TipoIngresso(
                Setor.PISTA, Definicao.INTEIRA, 150.0, 0);

        ingresso.reporEstoque(20);

        assertEquals(20, ingresso.getTotalDisponivel());
        assertTrue(ingresso.possuiDisponibilidade());
    }

    @Test
    void deveImpedirReposicaoComQuantidadeZero() {
        TipoIngresso ingresso = new TipoIngresso(
                Setor.PISTA, Definicao.INTEIRA, 150.0, 100);

        assertThrows(IllegalArgumentException.class,
                () -> ingresso.reporEstoque(0));

        assertEquals(100, ingresso.getTotalDisponivel());
    }

    @Test
    void deveImpedirReposicaoComQuantidadeNegativa() {
        TipoIngresso ingresso = new TipoIngresso(
                Setor.PISTA, Definicao.INTEIRA, 150.0, 100);

        assertThrows(IllegalArgumentException.class,
                () -> ingresso.reporEstoque(-10));

        assertEquals(100, ingresso.getTotalDisponivel());
    }

    @Test
    void deveImpedirReposicaoAcimaDoLimiteDeEstoque() {
        TipoIngresso ingresso = new TipoIngresso(
                Setor.PISTA, Definicao.INTEIRA,
                150.0, Integer.MAX_VALUE);

        assertThrows(IllegalArgumentException.class,
                () -> ingresso.reporEstoque(1));

        assertEquals(Integer.MAX_VALUE,
                ingresso.getTotalDisponivel());
    }

    @Test
    void deveControlarEstoqueAposOperacoesSucessivas() {
        TipoIngresso ingresso = new TipoIngresso(
                Setor.PISTA, Definicao.INTEIRA, 150.0, 100);

        ingresso.reduzirEstoque(30);
        ingresso.reporEstoque(20);
        ingresso.reduzirEstoque(40);

        assertEquals(50, ingresso.getTotalDisponivel());
        assertTrue(ingresso.possuiDisponibilidade());
    }

    @Test
    void deveRestabelecerEstoqueAposEsgotamento() {
        TipoIngresso ingresso = new TipoIngresso(
                Setor.PISTA, Definicao.INTEIRA, 150.0, 100);

        ingresso.reduzirEstoque(100);

        assertFalse(ingresso.possuiDisponibilidade());

        ingresso.reporEstoque(50);

        assertEquals(50, ingresso.getTotalDisponivel());
        assertTrue(ingresso.possuiDisponibilidade());
    }

    @Test
    void deveImpedirReducaoAposEsgotamentoDoEstoque() {
        TipoIngresso ingresso = new TipoIngresso(
                Setor.PISTA, Definicao.INTEIRA, 150.0, 100);

        ingresso.reduzirEstoque(100);

        assertThrows(IllegalArgumentException.class,
                () -> ingresso.reduzirEstoque(1));

        assertEquals(0, ingresso.getTotalDisponivel());
        assertFalse(ingresso.possuiDisponibilidade());
    }

    @Test
    void devePermitirReposicaoAteLimiteMaximoDeEstoque() {
        TipoIngresso ingresso = new TipoIngresso(
                Setor.PISTA, Definicao.INTEIRA,
                150.0, Integer.MAX_VALUE - 10);

        ingresso.reporEstoque(10);

        assertEquals(Integer.MAX_VALUE,
                ingresso.getTotalDisponivel());
    }
}