package br.com.alura.codechella.infra.controller;

import br.com.alura.codechella.application.usecases.CriarEvento;
import br.com.alura.codechella.application.usecases.ListarEventos;
import br.com.alura.codechella.application.usecases.ReporEstoque;
import br.com.alura.codechella.domain.evento.Categoria;
import br.com.alura.codechella.domain.evento.Endereco;
import br.com.alura.codechella.domain.evento.Evento;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.*;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import java.time.LocalDateTime;
import br.com.alura.codechella.application.usecases.CadastrarTipoIngresso;
import br.com.alura.codechella.domain.ingresso.TipoIngresso;
import br.com.alura.codechella.domain.ingresso.TipoIngressoDuplicadoException;
import br.com.alura.codechella.domain.ingresso.Setor;
import br.com.alura.codechella.domain.ingresso.Definicao;
import java.util.List;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import br.com.alura.codechella.application.usecases.ReduzirEstoque;
import java.util.Optional;
import java.util.UUID;
import br.com.alura.codechella.application.usecases.BuscarEvento;
import br.com.alura.codechella.domain.ingresso.EstoqueInsuficienteException;
import br.com.alura.codechella.domain.ingresso.TipoIngressoNaoEncontradoException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.RestControllerAdvice;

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
    @MockBean
    private CadastrarTipoIngresso cadastrarTipoIngresso;
    @MockBean
    private ReduzirEstoque reduzirEstoque;
    @MockBean
    private ReporEstoque reporEstoque;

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

    private String jsonTipoIngressoValido() {
        return """
            {
                "setor": "PISTA",
                "definicao": "INTEIRA",
                "valor": 150.00,
                "totalDisponivel": 100
            }
            """;
    }

    @Test
    void deveCadastrarTipoIngresso() throws Exception {

        Evento evento = criarEventoDeTeste();
        UUID uuid = evento.getUuid();

        when(cadastrarTipoIngresso.cadastrarTipoIngresso(
                eq(uuid), any(TipoIngresso.class)))
                .thenAnswer(invocacao -> {
                    TipoIngresso tipo = invocacao.getArgument(1);
                    evento.incluiNovoTipoDeIngressoAoEvento(tipo);
                    return Optional.of(evento);
                });

        mockMvc.perform(post(
                        "/eventos/{uuid}/tipos-ingresso", uuid)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonTipoIngressoValido()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.eventoUuid")
                        .value(uuid.toString()))
                .andExpect(jsonPath("$.setor").value("PISTA"))
                .andExpect(jsonPath("$.definicao").value("INTEIRA"))
                .andExpect(jsonPath("$.valor").value(150.0))
                .andExpect(jsonPath("$.totalDisponivel").value(100));

        verify(cadastrarTipoIngresso).cadastrarTipoIngresso(
                eq(uuid),
                argThat(tipo ->
                        tipo.getSetor() == Setor.PISTA
                                && tipo.getDefinicao() == Definicao.INTEIRA
                                && tipo.getValor().equals(150.0)
                                && tipo.getTotalDisponivel() == 100));
    }

    @Test
    void deveRetornar404AoCadastrarTipoEmEventoInexistente()
            throws Exception {

        UUID uuid = UUID.randomUUID();

        when(cadastrarTipoIngresso.cadastrarTipoIngresso(
                eq(uuid), any(TipoIngresso.class)))
                .thenReturn(Optional.empty());

        mockMvc.perform(post(
                        "/eventos/{uuid}/tipos-ingresso", uuid)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonTipoIngressoValido()))
                .andExpect(status().isNotFound());

        verify(cadastrarTipoIngresso).cadastrarTipoIngresso(
                eq(uuid), any(TipoIngresso.class));
    }

    @Test
    void deveRetornar400QuandoDadosDoTipoIngressoForemAusentes()
            throws Exception {

        UUID uuid = UUID.randomUUID();

        mockMvc.perform(post(
                        "/eventos/{uuid}/tipos-ingresso", uuid)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.length()").value(4));

        verifyNoInteractions(cadastrarTipoIngresso);
    }

    @Test
    void deveRetornar409QuandoTipoIngressoForDuplicado()
            throws Exception {

        UUID uuid = UUID.randomUUID();

        when(cadastrarTipoIngresso.cadastrarTipoIngresso(
                eq(uuid), any(TipoIngresso.class)))
                .thenThrow(new TipoIngressoDuplicadoException(
                        "Tipo de ingresso duplicado."));

        mockMvc.perform(post(
                        "/eventos/{uuid}/tipos-ingresso", uuid)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonTipoIngressoValido()))
                .andExpect(status().isConflict())
                .andExpect(content().string(
                        "Tipo de ingresso duplicado."));

        verify(cadastrarTipoIngresso).cadastrarTipoIngresso(
                eq(uuid), any(TipoIngresso.class));
    }

    @Test
    void deveRetornar400QuandoValorEEstoqueForemNegativos()
            throws Exception {

        UUID uuid = UUID.randomUUID();

        String json = """
            {
                "setor": "PISTA",
                "definicao": "INTEIRA",
                "valor": -150.00,
                "totalDisponivel": -10
            }
            """;

        mockMvc.perform(post(
                        "/eventos/{uuid}/tipos-ingresso", uuid)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.length()").value(2));

        verifyNoInteractions(cadastrarTipoIngresso);
    }

    @Test
    void deveRetornar400QuandoSetorForInvalido()
            throws Exception {

        UUID uuid = UUID.randomUUID();

        String json = jsonTipoIngressoValido()
                .replace("PISTA", "SETOR_INVALIDO");

        mockMvc.perform(post(
                        "/eventos/{uuid}/tipos-ingresso", uuid)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(cadastrarTipoIngresso);
    }

    @Test
    void devePermitirTipoIngressoGratuitoComEstoqueZerado()
            throws Exception {

        Evento evento = criarEventoDeTeste();
        UUID uuid = evento.getUuid();

        when(cadastrarTipoIngresso.cadastrarTipoIngresso(
                eq(uuid), any(TipoIngresso.class)))
                .thenAnswer(invocacao -> {
                    TipoIngresso tipo = invocacao.getArgument(1);
                    evento.incluiNovoTipoDeIngressoAoEvento(tipo);
                    return Optional.of(evento);
                });

        String json = """
            {
                "setor": "PISTA",
                "definicao": "INTEIRA",
                "valor": 0.0,
                "totalDisponivel": 0
            }
            """;

        mockMvc.perform(post(
                        "/eventos/{uuid}/tipos-ingresso", uuid)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.valor").value(0.0))
                .andExpect(jsonPath("$.totalDisponivel").value(0));

        verify(cadastrarTipoIngresso).cadastrarTipoIngresso(
                eq(uuid), any(TipoIngresso.class));
    }

    private Evento criarEventoComTipoIngressoDeTeste() {

        Evento evento = criarEventoDeTeste();

        evento.incluiNovoTipoDeIngressoAoEvento(
                new TipoIngresso(
                        Setor.PISTA,
                        Definicao.INTEIRA,
                        150.0,
                        100
                )
        );

        return evento;
    }

    private String jsonMovimentacaoEstoque(int quantidade) {
        return """
            {
                "setor": "PISTA",
                "definicao": "INTEIRA",
                "quantidade": %d
            }
            """.formatted(quantidade);
    }

    @Test
    void deveReduzirEstoqueDeTipoIngresso() throws Exception {

        Evento evento = criarEventoComTipoIngressoDeTeste();
        UUID uuid = evento.getUuid();

        evento.reduzirEstoqueDeIngresso(
                Setor.PISTA, Definicao.INTEIRA, 10);

        when(reduzirEstoque.reduzirEstoque(
                uuid, Setor.PISTA, Definicao.INTEIRA, 10))
                .thenReturn(Optional.of(evento));

        mockMvc.perform(patch(
                        "/eventos/{uuid}/tipos-ingresso/estoque/reduzir", uuid)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMovimentacaoEstoque(10)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.eventoUuid")
                        .value(uuid.toString()))
                .andExpect(jsonPath("$.setor").value("PISTA"))
                .andExpect(jsonPath("$.definicao").value("INTEIRA"))
                .andExpect(jsonPath("$.valor").value(150.0))
                .andExpect(jsonPath("$.totalDisponivel").value(90));

        verify(reduzirEstoque).reduzirEstoque(
                uuid, Setor.PISTA, Definicao.INTEIRA, 10);
    }

    @Test
    void deveRetornar404AoReduzirEstoqueDeTipoIngressoInexistente() throws Exception {

        UUID uuid = UUID.randomUUID();

        when(reduzirEstoque.reduzirEstoque(
                uuid, Setor.PISTA, Definicao.INTEIRA, 10))
                .thenThrow(new TipoIngressoNaoEncontradoException(
                        "Tipo de ingresso não encontrado no evento."));

        mockMvc.perform(patch(
                        "/eventos/{uuid}/tipos-ingresso/estoque/reduzir", uuid)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMovimentacaoEstoque(10)))
                .andExpect(status().isNotFound())
                .andExpect(content().string(
                        "Tipo de ingresso não encontrado no evento."));

        verify(reduzirEstoque).reduzirEstoque(
                uuid, Setor.PISTA, Definicao.INTEIRA, 10);
    }

    @Test
    void deveRetornar400AoReduzirEstoqueComQuantidadeZero()
            throws Exception {

        UUID uuid = UUID.randomUUID();

        mockMvc.perform(patch(
                        "/eventos/{uuid}/tipos-ingresso/estoque/reduzir", uuid)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMovimentacaoEstoque(0)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].campo").value("quantidade"));

        verifyNoInteractions(reduzirEstoque);
    }

    @Test
    void deveRetornar400AoReduzirEstoqueComQuantidadeNegativa()
            throws Exception {

        UUID uuid = UUID.randomUUID();

        mockMvc.perform(patch(
                        "/eventos/{uuid}/tipos-ingresso/estoque/reduzir", uuid)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMovimentacaoEstoque(-10)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].campo").value("quantidade"));

        verifyNoInteractions(reduzirEstoque);
    }

    @Test
    void deveRetornar400QuandoDadosDaReducaoForemAusentes()
            throws Exception {

        UUID uuid = UUID.randomUUID();

        mockMvc.perform(patch(
                        "/eventos/{uuid}/tipos-ingresso/estoque/reduzir", uuid)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.length()").value(3));

        verifyNoInteractions(reduzirEstoque);
    }

    @Test
    void deveRetornar409QuandoEstoqueForInsuficiente()
            throws Exception {

        UUID uuid = UUID.randomUUID();

        when(reduzirEstoque.reduzirEstoque(
                uuid, Setor.PISTA, Definicao.INTEIRA, 150))
                .thenThrow(new EstoqueInsuficienteException(
                        "Estoque insuficiente de ingressos."));

        mockMvc.perform(patch(
                        "/eventos/{uuid}/tipos-ingresso/estoque/reduzir", uuid)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMovimentacaoEstoque(150)))
                .andExpect(status().isConflict())
                .andExpect(content().string(
                        "Estoque insuficiente de ingressos."));

        verify(reduzirEstoque).reduzirEstoque(
                uuid, Setor.PISTA, Definicao.INTEIRA, 150);
    }

    @Test
    void devePermitirEsgotamentoCompletoDoEstoque()
            throws Exception {

        Evento evento = criarEventoComTipoIngressoDeTeste();
        UUID uuid = evento.getUuid();

        evento.reduzirEstoqueDeIngresso(
                Setor.PISTA, Definicao.INTEIRA, 100);

        when(reduzirEstoque.reduzirEstoque(
                uuid, Setor.PISTA, Definicao.INTEIRA, 100))
                .thenReturn(Optional.of(evento));

        mockMvc.perform(patch(
                        "/eventos/{uuid}/tipos-ingresso/estoque/reduzir", uuid)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMovimentacaoEstoque(100)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalDisponivel").value(0));

        verify(reduzirEstoque).reduzirEstoque(
                uuid, Setor.PISTA, Definicao.INTEIRA, 100);
    }

    @Test
    void deveReporEstoqueDeTipoIngresso() throws Exception {

        Evento evento = criarEventoComTipoIngressoDeTeste();
        UUID uuid = evento.getUuid();

        evento.reporEstoqueDeIngresso(
                Setor.PISTA, Definicao.INTEIRA, 50);

        when(reporEstoque.reporEstoque(
                uuid, Setor.PISTA, Definicao.INTEIRA, 50))
                .thenReturn(Optional.of(evento));

        mockMvc.perform(patch(
                        "/eventos/{uuid}/tipos-ingresso/estoque/repor", uuid)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMovimentacaoEstoque(50)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.eventoUuid")
                        .value(uuid.toString()))
                .andExpect(jsonPath("$.setor").value("PISTA"))
                .andExpect(jsonPath("$.definicao").value("INTEIRA"))
                .andExpect(jsonPath("$.valor").value(150.0))
                .andExpect(jsonPath("$.totalDisponivel").value(150));

        verify(reporEstoque).reporEstoque(
                uuid, Setor.PISTA, Definicao.INTEIRA, 50);
    }

    @Test
    void deveRetornar404AoReporEstoqueDeEventoInexistente()
            throws Exception {

        UUID uuid = UUID.randomUUID();

        when(reporEstoque.reporEstoque(
                uuid, Setor.PISTA, Definicao.INTEIRA, 50))
                .thenReturn(Optional.empty());

        mockMvc.perform(patch(
                        "/eventos/{uuid}/tipos-ingresso/estoque/repor", uuid)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMovimentacaoEstoque(50)))
                .andExpect(status().isNotFound());

        verify(reporEstoque).reporEstoque(
                uuid, Setor.PISTA, Definicao.INTEIRA, 50);
    }

    @Test
    void deveRetornar400AoReporEstoqueComQuantidadeZero()
            throws Exception {

        UUID uuid = UUID.randomUUID();

        mockMvc.perform(patch(
                        "/eventos/{uuid}/tipos-ingresso/estoque/repor", uuid)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMovimentacaoEstoque(0)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].campo").value("quantidade"));

        verifyNoInteractions(reporEstoque);
    }

    @Test
    void deveRetornar400AoReporEstoqueComQuantidadeNegativa()
            throws Exception {

        UUID uuid = UUID.randomUUID();

        mockMvc.perform(patch(
                        "/eventos/{uuid}/tipos-ingresso/estoque/repor", uuid)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMovimentacaoEstoque(-50)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].campo").value("quantidade"));

        verifyNoInteractions(reporEstoque);
    }

    @Test
    void deveRetornar400QuandoDadosDaReposicaoForemAusentes()
            throws Exception {

        UUID uuid = UUID.randomUUID();

        mockMvc.perform(patch(
                        "/eventos/{uuid}/tipos-ingresso/estoque/repor", uuid)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.length()").value(3));

        verifyNoInteractions(reporEstoque);
    }

    @Test
    void deveRetornar400QuandoReposicaoExcederLimiteDeEstoque()
            throws Exception {

        UUID uuid = UUID.randomUUID();

        when(reporEstoque.reporEstoque(
                uuid, Setor.PISTA, Definicao.INTEIRA, Integer.MAX_VALUE))
                .thenThrow(new IllegalArgumentException(
                        "A quantidade excede o limite de estoque."));

        mockMvc.perform(patch(
                        "/eventos/{uuid}/tipos-ingresso/estoque/repor", uuid)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMovimentacaoEstoque(Integer.MAX_VALUE)))
                .andExpect(status().isBadRequest());

        verify(reporEstoque).reporEstoque(
                uuid, Setor.PISTA, Definicao.INTEIRA, Integer.MAX_VALUE);
    }

    @Test
    void devePermitirReposicaoDeEstoqueEsgotado()
            throws Exception {

        Evento evento = criarEventoComTipoIngressoDeTeste();
        UUID uuid = evento.getUuid();

        evento.reduzirEstoqueDeIngresso(
                Setor.PISTA, Definicao.INTEIRA, 100);

        evento.reporEstoqueDeIngresso(
                Setor.PISTA, Definicao.INTEIRA, 50);

        when(reporEstoque.reporEstoque(
                uuid, Setor.PISTA, Definicao.INTEIRA, 50))
                .thenReturn(Optional.of(evento));

        mockMvc.perform(patch(
                        "/eventos/{uuid}/tipos-ingresso/estoque/repor", uuid)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMovimentacaoEstoque(50)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalDisponivel").value(50));

        verify(reporEstoque).reporEstoque(
                uuid, Setor.PISTA, Definicao.INTEIRA, 50);
    }

    @Test
    void deveRetornar404AoReporEstoqueDeTipoIngressoInexistente() throws Exception {

        UUID uuid = UUID.randomUUID();
        when(reporEstoque.reporEstoque(
                uuid, Setor.PISTA, Definicao.INTEIRA, 50))
                .thenThrow(new TipoIngressoNaoEncontradoException(
                        "Tipo de ingresso não encontrado no evento."));

        mockMvc.perform(patch(
                        "/eventos/{uuid}/tipos-ingresso/estoque/repor", uuid)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMovimentacaoEstoque(50)))
                .andExpect(status().isNotFound())
                .andExpect(content().string(
                        "Tipo de ingresso não encontrado no evento."));

        verify(reporEstoque).reporEstoque(
                uuid, Setor.PISTA, Definicao.INTEIRA, 50);
    }

    @Test
    void deveListarTiposIngressoDeEvento() throws Exception {

        Evento evento = criarEventoComTipoIngressoDeTeste();
        UUID uuid = evento.getUuid();

        evento.incluiNovoTipoDeIngressoAoEvento(
                new TipoIngresso(
                        Setor.CAMAROTE,
                        Definicao.INTEIRA,
                        300.0,
                        50
                )
        );

        when(buscarEvento.buscarPorUuid(uuid))
                .thenReturn(Optional.of(evento));

        mockMvc.perform(get(
                        "/eventos/{uuid}/tipos-ingresso", uuid))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].eventoUuid")
                        .value(uuid.toString()))
                .andExpect(jsonPath("$[0].setor").value("PISTA"))
                .andExpect(jsonPath("$[0].definicao").value("INTEIRA"))
                .andExpect(jsonPath("$[0].valor").value(150.0))
                .andExpect(jsonPath("$[0].totalDisponivel").value(100))
                .andExpect(jsonPath("$[1].setor").value("CAMAROTE"))
                .andExpect(jsonPath("$[1].valor").value(300.0))
                .andExpect(jsonPath("$[1].totalDisponivel").value(50));

        verify(buscarEvento).buscarPorUuid(uuid);
    }

    @Test
    void deveRetornarListaVaziaQuandoEventoNaoPossuirTiposIngresso()
            throws Exception {

        Evento evento = criarEventoDeTeste();
        UUID uuid = evento.getUuid();

        when(buscarEvento.buscarPorUuid(uuid))
                .thenReturn(Optional.of(evento));

        mockMvc.perform(get(
                        "/eventos/{uuid}/tipos-ingresso", uuid))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        verify(buscarEvento).buscarPorUuid(uuid);
    }

    @Test
    void deveRetornar404AoListarTiposIngressoDeEventoInexistente()
            throws Exception {

        UUID uuid = UUID.randomUUID();

        when(buscarEvento.buscarPorUuid(uuid))
                .thenReturn(Optional.empty());

        mockMvc.perform(get(
                        "/eventos/{uuid}/tipos-ingresso", uuid))
                .andExpect(status().isNotFound());

        verify(buscarEvento).buscarPorUuid(uuid);
    }

    @Test
    void deveRetornar400AoListarTiposIngressoComUuidInvalido()
            throws Exception {

        mockMvc.perform(get(
                        "/eventos/{uuid}/tipos-ingresso", "uuid-invalido"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(buscarEvento);
    }

    @Test
    void deveRetornar400AoReduzirEstoqueDeTipoIngressoInexistente()
            throws Exception {

        UUID uuid = UUID.randomUUID();

        when(reduzirEstoque.reduzirEstoque(
                uuid, Setor.PISTA, Definicao.INTEIRA, 10))
                .thenThrow(new IllegalArgumentException(
                        "Tipo de ingresso não encontrado no evento."));

        mockMvc.perform(patch(
                        "/eventos/{uuid}/tipos-ingresso/estoque/reduzir", uuid)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMovimentacaoEstoque(10)))
                .andExpect(status().isBadRequest());

        verify(reduzirEstoque).reduzirEstoque(
                uuid, Setor.PISTA, Definicao.INTEIRA, 10);
    }

    @Test
    void deveRetornar400AoReduzirEstoqueComSetorInvalido()
            throws Exception {

        UUID uuid = UUID.randomUUID();

        String json = jsonMovimentacaoEstoque(10)
                .replace("PISTA", "SETOR_INVALIDO");

        mockMvc.perform(patch(
                        "/eventos/{uuid}/tipos-ingresso/estoque/reduzir", uuid)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(reduzirEstoque);
    }

    @Test
    void deveRetornar500SemExporDetalhesInternos()
            throws Exception {

        when(listarEventos.obterTodosEventos())
                .thenThrow(new RuntimeException(
                        "Falha interna na consulta SQL da tabela eventos."));

        mockMvc.perform(get("/eventos"))
                .andExpect(status().isInternalServerError())
                .andExpect(content().string(
                        "Ocorreu um erro interno no servidor."));

        verify(listarEventos).obterTodosEventos();
    }

}
