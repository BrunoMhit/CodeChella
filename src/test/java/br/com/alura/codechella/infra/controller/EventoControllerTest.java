package br.com.alura.codechella.infra.controller;

import br.com.alura.codechella.application.usecases.CriarEvento;
import br.com.alura.codechella.application.usecases.ListarEventos;
import br.com.alura.codechella.domain.evento.Categoria;
import br.com.alura.codechella.domain.evento.Endereco;
import br.com.alura.codechella.domain.evento.Evento;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.*;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import java.time.LocalDateTime;
import java.util.List;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import java.util.Optional;
import java.util.UUID;
import br.com.alura.codechella.application.usecases.BuscarEvento;

@WebMvcTest(EventoController.class)
class EventoControllerTest {
    @Autowired
    private MockMvc mockMvc;
    @MockBean
    private CriarEvento criarEvento;
    @MockBean
    private ListarEventos listarEventos;
    @MockBean
    private BuscarEvento buscarEvento;

    private Evento criarEventoDeTeste() {
        return new Evento(
                Categoria.FESTIVAL,
                "CodeChella",
                LocalDateTime.now().plusMonths(1).withNano(0),
                new Endereco(
                        "10000-000",
                        100,
                        "Area de festival"
                )
        );
    }
    @Test
    void deveCadastrarEvento() throws Exception {
        Evento evento = criarEventoDeTeste();

        when(criarEvento.cadastrarEvento(any(Evento.class)))
                .thenReturn(evento);

        String json = """
                {
                    "categoria": "FESTIVAL",
                    "descricao": "CodeChella",
                    "endereco": {
                        "cep": "10000-000",
                        "numero": 100,
                        "complemento": "Area de festival"
                    },
                    "data": "%s"
                }
                """.formatted(evento.getDateTime());

        mockMvc.perform(post("/eventos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.uuid")
                        .value(evento.getUuid().toString()))
                .andExpect(jsonPath("$.categoria")
                        .value("FESTIVAL"))
                .andExpect(jsonPath("$.descricao")
                        .value("CodeChella"));

        verify(criarEvento).cadastrarEvento(any(Evento.class));
    }

    @Test
    void deveListarEventos() throws Exception {
        Evento evento = criarEventoDeTeste();

        when(listarEventos.obterTodosEventos())
                .thenReturn(List.of(evento));

        mockMvc.perform(get("/eventos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].uuid")
                        .value(evento.getUuid().toString()))
                .andExpect(jsonPath("$[0].descricao")
                        .value("CodeChella"));

        verify(listarEventos).obterTodosEventos();
    }
    @Test
    void deveRetornarErro400AoCadastrarEventoInvalido()
            throws Exception {

        mockMvc.perform(post("/eventos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.length()").value(4));

        verifyNoInteractions(criarEvento);
    }

    @Test
    void deveBuscarEventoPorUuid() throws Exception {
        Evento evento = criarEventoDeTeste();
        UUID uuid = evento.getUuid();
        when(buscarEvento.buscarPorUuid(uuid))
                .thenReturn(Optional.of(evento));

        mockMvc.perform(get("/eventos/{uuid}", uuid))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.uuid").value(uuid.toString()))
                .andExpect(jsonPath("$.descricao").value(evento.getDescricao()));

        verify(buscarEvento).buscarPorUuid(uuid);
    }

    @Test
    void deveRetornar404QuandoEventoNaoExistir() throws Exception {
        UUID uuid = UUID.randomUUID();
        when(buscarEvento.buscarPorUuid(uuid))
                .thenReturn(Optional.empty());

        mockMvc.perform(get("/eventos/{uuid}", uuid))
                .andExpect(status().isNotFound());

        verify(buscarEvento).buscarPorUuid(uuid);
    }

    @Test
    void deveRetornar400QuandoUuidForInvalido() throws Exception {
        mockMvc.perform(get("/eventos/{uuid}", "uuid-inválido"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(buscarEvento);
    }
}
