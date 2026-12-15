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
}