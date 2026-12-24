package br.com.alura.codechella.application.usecases;

import br.com.alura.codechella.application.gateways.RepositorioDeEvento;
import br.com.alura.codechella.domain.evento.Evento;
import br.com.alura.codechella.domain.ingresso.Definicao;
import br.com.alura.codechella.domain.ingresso.Setor;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ReporEstoqueTest {

    private final RepositorioDeEvento repositorio =
            mock(RepositorioDeEvento.class);

    private final ReporEstoque reporEstoque =
            new ReporEstoque(repositorio);

    @Test
    void deveReporEstoqueDeEventoExistente() {
        UUID uuid = UUID.randomUUID();
        Evento evento = mock(Evento.class);

        when(repositorio.reporEstoque(
                uuid, Setor.PISTA, Definicao.INTEIRA, 50))
                .thenReturn(Optional.of(evento));

        Optional<Evento> resultado = reporEstoque.reporEstoque(
                uuid, Setor.PISTA, Definicao.INTEIRA, 50);

        assertTrue(resultado.isPresent());
        assertSame(evento, resultado.get());

        verify(repositorio).reporEstoque(
                uuid, Setor.PISTA, Definicao.INTEIRA, 50);
    }

    @Test
    void deveRetornarVazioQuandoEventoNaoExistir() {
        UUID uuid = UUID.randomUUID();

        when(repositorio.reporEstoque(
                uuid, Setor.PISTA, Definicao.INTEIRA, 50))
                .thenReturn(Optional.empty());

        Optional<Evento> resultado = reporEstoque.reporEstoque(
                uuid, Setor.PISTA, Definicao.INTEIRA, 50);

        assertTrue(resultado.isEmpty());

        verify(repositorio).reporEstoque(
                uuid, Setor.PISTA, Definicao.INTEIRA, 50);
    }

    @Test
    void devePropagarExcecaoQuandoQuantidadeForInvalida() {
        UUID uuid = UUID.randomUUID();

        when(repositorio.reporEstoque(
                uuid, Setor.PISTA, Definicao.INTEIRA, -10))
                .thenThrow(new IllegalArgumentException(
                        "Deve ser maior que zero."));

        assertThrows(IllegalArgumentException.class,
                () -> reporEstoque.reporEstoque(
                        uuid, Setor.PISTA, Definicao.INTEIRA, -10));

        verify(repositorio).reporEstoque(
                uuid, Setor.PISTA, Definicao.INTEIRA, -10);
    }
}