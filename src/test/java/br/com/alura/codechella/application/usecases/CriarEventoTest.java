package br.com.alura.codechella.application.usecases;

import br.com.alura.codechella.application.gateways.RepositorioDeEvento;
import br.com.alura.codechella.domain.evento.Evento;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class CriarEventoTest {
    private final RepositorioDeEvento repositorio =
            mock(RepositorioDeEvento.class);
    private final CriarEvento criarEvento =
            new CriarEvento(repositorio);


    @Test
    void deveCadastrarEvento() {
        Evento evento = mock(Evento.class);
        Evento eventoSalvo = mock(Evento.class);

        when(repositorio.cadastrarEvento(evento))
                .thenReturn(eventoSalvo);

        Evento resultado = criarEvento.cadastrarEvento(evento);

        assertSame(eventoSalvo, resultado);

        verify(repositorio).cadastrarEvento(evento);
    }
}
