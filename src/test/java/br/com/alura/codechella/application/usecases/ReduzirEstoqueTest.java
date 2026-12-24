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

class ReduzirEstoqueTest {

    private final RepositorioDeEvento repositorio =
            mock(RepositorioDeEvento.class);

    private final ReduzirEstoque reduzirEstoque =
            new ReduzirEstoque(repositorio);

    @Test
    void deveReduzirEstoqueDeEventoExistente() {
        UUID uuid = UUID.randomUUID();
        Evento evento = mock(Evento.class);

        when(repositorio.reduzirEstoque(
                uuid, Setor.PISTA, Definicao.INTEIRA, 30))
                .thenReturn(Optional.of(evento));

        Optional<Evento> resultado = reduzirEstoque.reduzirEstoque(
                uuid, Setor.PISTA, Definicao.INTEIRA, 30);

        assertTrue(resultado.isPresent());
        assertSame(evento, resultado.get());

        verify(repositorio).reduzirEstoque(
                uuid, Setor.PISTA, Definicao.INTEIRA, 30);
    }

    @Test
    void deveRetornarVazioQuandoEventoNaoExistir() {
        UUID uuid = UUID.randomUUID();

        when(repositorio.reduzirEstoque(
                uuid, Setor.PISTA, Definicao.INTEIRA, 30))
                .thenReturn(Optional.empty());

        Optional<Evento> resultado = reduzirEstoque.reduzirEstoque(
                uuid, Setor.PISTA, Definicao.INTEIRA, 30);

        assertTrue(resultado.isEmpty());

        verify(repositorio).reduzirEstoque(
                uuid, Setor.PISTA, Definicao.INTEIRA, 30);
    }

    @Test
    void devePropagarExcecaoQuandoEstoqueForInsuficiente() {
        UUID uuid = UUID.randomUUID();

        when(repositorio.reduzirEstoque(
                uuid, Setor.PISTA, Definicao.INTEIRA, 150))
                .thenThrow(new IllegalArgumentException(
                        "Estoque insuficiente de ingressos."));

        assertThrows(IllegalArgumentException.class,
                () -> reduzirEstoque.reduzirEstoque(
                        uuid, Setor.PISTA, Definicao.INTEIRA, 150));

        verify(repositorio).reduzirEstoque(
                uuid, Setor.PISTA, Definicao.INTEIRA, 150);
    }
}