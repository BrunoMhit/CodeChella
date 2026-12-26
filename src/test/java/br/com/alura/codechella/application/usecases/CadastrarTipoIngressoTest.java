package br.com.alura.codechella.application.usecases;

import br.com.alura.codechella.application.gateways.RepositorioDeEvento;
import br.com.alura.codechella.domain.evento.Evento;
import br.com.alura.codechella.domain.ingresso.TipoIngresso;
import br.com.alura.codechella.domain.ingresso.Setor;
import br.com.alura.codechella.domain.ingresso.Definicao;

import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CadastrarTipoIngressoTest {

    private final RepositorioDeEvento repositorio =
            mock(RepositorioDeEvento.class);

    private final CadastrarTipoIngresso casoDeUso =
            new CadastrarTipoIngresso(repositorio);

    @Test
    void deveCadastrarTipoIngressoEmEventoExistente() {

        UUID uuid = UUID.randomUUID();

        Evento evento = mock(Evento.class);

        TipoIngresso tipo = new TipoIngresso(
                Setor.PISTA, Definicao.INTEIRA, 150.0, 100);

        when(repositorio.cadastrarTipoIngresso(uuid, tipo))
                .thenReturn(Optional.of(evento));

        Optional<Evento> resultado =
                casoDeUso.cadastrarTipoIngresso(uuid, tipo);

        assertTrue(resultado.isPresent());
        assertSame(evento, resultado.get());

        verify(repositorio).cadastrarTipoIngresso(uuid, tipo);
    }

    @Test
    void deveRetornarVazioQuandoEventoNaoExistir() {

        UUID uuid = UUID.randomUUID();

        TipoIngresso tipo = new TipoIngresso(
                Setor.PISTA, Definicao.INTEIRA, 150.0, 100);

        when(repositorio.cadastrarTipoIngresso(uuid, tipo))
                .thenReturn(Optional.empty());

        Optional<Evento> resultado =
                casoDeUso.cadastrarTipoIngresso(uuid, tipo);

        assertTrue(resultado.isEmpty());

        verify(repositorio).cadastrarTipoIngresso(uuid, tipo);
    }

    @Test
    void devePropagarExcecaoQuandoTipoIngressoForDuplicado() {

        UUID uuid = UUID.randomUUID();

        TipoIngresso tipo = new TipoIngresso(
                Setor.PISTA, Definicao.INTEIRA, 150.0, 100);

        when(repositorio.cadastrarTipoIngresso(uuid, tipo))
                .thenThrow(new IllegalArgumentException(
                        "Tipo de ingresso duplicado."));

        assertThrows(IllegalArgumentException.class,
                () -> casoDeUso.cadastrarTipoIngresso(uuid, tipo));

        verify(repositorio).cadastrarTipoIngresso(uuid, tipo);
    }
}