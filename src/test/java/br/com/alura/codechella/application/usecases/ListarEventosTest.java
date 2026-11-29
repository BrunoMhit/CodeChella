package br.com.alura.codechella.application.usecases;

import br.com.alura.codechella.application.gateways.RepositorioDeEvento;
import br.com.alura.codechella.domain.evento.Evento;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ListarEventosTest {

    private final RepositorioDeEvento repositorio =
            mock(RepositorioDeEvento.class);

    private final ListarEventos listarEventos =
            new ListarEventos(repositorio);

    @Test
    void deveListarTodosOsEventos() {
        Evento evento = mock(Evento.class);

        when(repositorio.listarTodos()).thenReturn(List.of(evento));

        List<Evento> resultado = listarEventos.obterTodosEventos();

        assertEquals(1, resultado.size());
        assertSame(evento, resultado.get(0));

        verify(repositorio).listarTodos();
    }

    @Test
    void deveRetornarListaVaziaQuandoNaoExistiremEventos() {
        when(repositorio.listarTodos()).thenReturn(List.of());

        List<Evento> resultado = listarEventos.obterTodosEventos();

        assertTrue(resultado.isEmpty());

        verify(repositorio).listarTodos();
    }
}
