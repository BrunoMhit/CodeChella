package br.com.alura.codechella.application.usecases;

import br.com.alura.codechella.application.gateways.RepositorioDeEvento;
import br.com.alura.codechella.domain.evento.Evento;
import org.junit.jupiter.api.Test;
import java.util.Optional;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


class BuscarEventoTest {
    private final RepositorioDeEvento repositorio = mock(RepositorioDeEvento.class);
    private final BuscarEvento buscarEvento = new BuscarEvento(repositorio);

    @Test
    void deveBuscarEventoPorUuid() {
        UUID uuid = UUID.randomUUID();
        Evento evento = mock(Evento.class);

        when(repositorio.buscarPorUuid(uuid)).thenReturn(Optional.of(evento));
        Optional<Evento> resultado = buscarEvento.buscarPorUuid(uuid);
        assertTrue(resultado.isPresent());
        assertSame(evento, resultado.get());
        verify(repositorio).buscarPorUuid(uuid);
    }

    @Test
    void deveRetornarOptionalVazioQuandoEventoNaoExistir() {
        UUID uuid = UUID.randomUUID();
        when(repositorio.buscarPorUuid(uuid)).thenReturn(Optional.empty());
        Optional<Evento> resultado = buscarEvento.buscarPorUuid(uuid);
        assertTrue(resultado.isEmpty());

        verify(repositorio).buscarPorUuid(uuid);
    }

}
