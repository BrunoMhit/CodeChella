package br.com.alura.codechella.infra.gateways;

import br.com.alura.codechella.application.gateways.RepositorioDeEvento;
import br.com.alura.codechella.domain.evento.Categoria;
import br.com.alura.codechella.domain.evento.Endereco;
import br.com.alura.codechella.domain.evento.Evento;
import br.com.alura.codechella.domain.ingresso.Definicao;
import br.com.alura.codechella.domain.ingresso.Setor;
import br.com.alura.codechella.domain.ingresso.TipoIngresso;
import br.com.alura.codechella.domain.ingresso.TipoIngressoDuplicadoException;
import br.com.alura.codechella.domain.ingresso.EstoqueInsuficienteException;
import br.com.alura.codechella.domain.ingresso.TipoIngressoNaoEncontradoException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:postgresql://localhost/codechella_test_db",
        "spring.jpa.hibernate.ddl-auto=update"
})
class RepositorioDeEventoJpaIntegrationTest {

    @Autowired
    private RepositorioDeEvento repositorio;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void verificarBancoDeTestes() {

        String banco = jdbcTemplate.queryForObject(
                "SELECT current_database()", String.class);

        assertEquals(
                "codechella_test_db",
                banco,
                "Os testes devem utilizar exclusivamente o banco de testes."
        );
    }

    private Evento criarEvento() {

        Evento evento = new Evento(
                Categoria.FESTIVAL,
                "CodeChella - Teste de Integracao",
                LocalDateTime.now().plusMonths(1),
                new Endereco(
                        "10000-000",
                        100,
                        "Area de festival"
                )
        );

        return repositorio.cadastrarEvento(evento);
    }

    private UUID criarEventoComTipoIngresso() {

        Evento evento = criarEvento();

        TipoIngresso tipo = new TipoIngresso(
                Setor.PISTA,
                Definicao.INTEIRA,
                150.0,
                100
        );

        repositorio.cadastrarTipoIngresso(
                evento.getUuid(), tipo).orElseThrow();

        return evento.getUuid();
    }

    private TipoIngresso consultarTipoIngresso(UUID uuid) {

        return repositorio.buscarPorUuid(uuid)
                .orElseThrow()
                .buscarTipoIngresso(
                        Setor.PISTA,
                        Definicao.INTEIRA
                )
                .orElseThrow();
    }

    @Test
    void devePersistirEvento() {

        Evento evento = criarEvento();

        Evento encontrado = repositorio
                .buscarPorUuid(evento.getUuid())
                .orElseThrow();

        assertEquals(
                evento.getUuid(),
                encontrado.getUuid()
        );

        assertEquals(
                evento.getDescricao(),
                encontrado.getDescricao()
        );

        assertEquals(
                Categoria.FESTIVAL,
                encontrado.getCategoria()
        );
    }

    @Test
    void devePersistirTipoIngresso() {

        UUID uuid = criarEventoComTipoIngresso();

        TipoIngresso tipo = consultarTipoIngresso(uuid);

        assertEquals(Setor.PISTA, tipo.getSetor());
        assertEquals(Definicao.INTEIRA, tipo.getDefinicao());
        assertEquals(150.0, tipo.getValor());
        assertEquals(100, tipo.getTotalDisponivel());
    }

    @Test
    void devePersistirReducaoDeEstoque() {

        UUID uuid = criarEventoComTipoIngresso();

        repositorio.reduzirEstoque(
                uuid,
                Setor.PISTA,
                Definicao.INTEIRA,
                30
        ).orElseThrow();

        assertEquals(
                70,
                consultarTipoIngresso(uuid).getTotalDisponivel()
        );
    }

    @Test
    void devePersistirReposicaoDeEstoque() {

        UUID uuid = criarEventoComTipoIngresso();

        repositorio.reporEstoque(
                uuid,
                Setor.PISTA,
                Definicao.INTEIRA,
                50
        ).orElseThrow();

        assertEquals(
                150,
                consultarTipoIngresso(uuid).getTotalDisponivel()
        );
    }

    @Test
    void devePreservarEstoqueQuandoReducaoForInvalida() {

        UUID uuid = criarEventoComTipoIngresso();

        assertThrows(
                EstoqueInsuficienteException.class,
                () -> repositorio.reduzirEstoque(
                        uuid,
                        Setor.PISTA,
                        Definicao.INTEIRA,
                        150
                )
        );

        assertEquals(
                100,
                consultarTipoIngresso(uuid).getTotalDisponivel()
        );
    }

    @Test
    void deveImpedirPersistenciaDeTipoIngressoDuplicado() {

        UUID uuid = criarEventoComTipoIngresso();

        TipoIngresso duplicado = new TipoIngresso(
                Setor.PISTA,
                Definicao.INTEIRA,
                200.0,
                50
        );

        assertThrows(
                TipoIngressoDuplicadoException.class,
                () -> repositorio.cadastrarTipoIngresso(
                        uuid,
                        duplicado
                )
        );

        Evento evento = repositorio.buscarPorUuid(uuid)
                .orElseThrow();

        assertEquals(1, evento.getTipoIngressos().size());

        assertEquals(
                100,
                consultarTipoIngresso(uuid).getTotalDisponivel()
        );
    }

    @Test
    void deveImpedirMovimentacaoDeTipoIngressoInexistente() {

        UUID uuid = criarEventoComTipoIngresso();

        assertThrows(
                TipoIngressoNaoEncontradoException.class,
                () -> repositorio.reduzirEstoque(
                        uuid,
                        Setor.CAMAROTE,
                        Definicao.INTEIRA,
                        10
                )
        );

        assertThrows(
                TipoIngressoNaoEncontradoException.class,
                () -> repositorio.reporEstoque(
                        uuid,
                        Setor.CAMAROTE,
                        Definicao.INTEIRA,
                        10
                )
        );

        Evento evento = repositorio.buscarPorUuid(uuid)
                .orElseThrow();

        assertEquals(1, evento.getTipoIngressos().size());

        assertEquals(
                100,
                consultarTipoIngresso(uuid).getTotalDisponivel()
        );
    }

    @Test
    void deveImpedirReducaoConcorrenteAcimaDoEstoque()
            throws Exception {

        UUID uuid = criarEventoComTipoIngresso();

        ExecutorService executor =
                Executors.newFixedThreadPool(2);

        CountDownLatch prontas = new CountDownLatch(2);
        CountDownLatch inicio = new CountDownLatch(1);

        Callable<Boolean> operacao = () -> {

            prontas.countDown();

            if (!inicio.await(5, TimeUnit.SECONDS)) {
                throw new IllegalStateException(
                        "Tempo limite para iniciar a operação.");
            }

            try {
                repositorio.reduzirEstoque(
                        uuid,
                        Setor.PISTA,
                        Definicao.INTEIRA,
                        80
                ).orElseThrow();

                return true;

            } catch (EstoqueInsuficienteException ex) {
                return false;
            }
        };

        try {
            Future<Boolean> primeiraOperacao =
                    executor.submit(operacao);

            Future<Boolean> segundaOperacao =
                    executor.submit(operacao);

            assertTrue(prontas.await(5, TimeUnit.SECONDS));

            inicio.countDown();

            boolean primeiroResultado =
                    primeiraOperacao.get(15, TimeUnit.SECONDS);

            boolean segundoResultado =
                    segundaOperacao.get(15, TimeUnit.SECONDS);

            assertNotEquals(
                    primeiroResultado,
                    segundoResultado,
                    "Somente uma operação deve ser bem-sucedida."
            );

            assertEquals(
                    20,
                    consultarTipoIngresso(uuid).getTotalDisponivel()
            );

        } finally {
            inicio.countDown();
            executor.shutdownNow();
            executor.awaitTermination(15, TimeUnit.SECONDS);
        }
    }

    @Test
    void deveImpedirDuplicidadeDiretamenteNoBanco() {

        UUID uuid = criarEventoComTipoIngresso();

        Long eventoId = jdbcTemplate.queryForObject(
                "SELECT id FROM eventos WHERE uuid = ?",
                Long.class,
                uuid
        );

        DataIntegrityViolationException excecao = assertThrows(DataIntegrityViolationException.class,
                () -> jdbcTemplate.update("""
                        INSERT INTO tipo_ingresso
                        (evento_id, setor, definicao, valor, total_disponivel)
                        VALUES (?, ?, ?, ?, ?)
                        """,
                        eventoId,
                        "PISTA",
                        "INTEIRA",
                        150.0,
                        100
                )
        );

        assertTrue(
                excecao.getMostSpecificCause().getMessage()
                        .contains("uk_tipo_ingresso_evento_setor_definicao")
        );

        Evento evento = repositorio.buscarPorUuid(uuid)
                .orElseThrow();

        assertEquals(1, evento.getTipoIngressos().size());

        assertEquals(
                100,
                consultarTipoIngresso(uuid).getTotalDisponivel()
        );
    }

    @Test
    void devePermitirReducoesConcorrentesComEstoqueSuficiente()
            throws Exception {

        UUID uuid = criarEventoComTipoIngresso();

        ExecutorService executor =
                Executors.newFixedThreadPool(2);

        CountDownLatch prontas = new CountDownLatch(2);
        CountDownLatch inicio = new CountDownLatch(1);

        Callable<Boolean> operacao = () -> {

            prontas.countDown();

            if (!inicio.await(5, TimeUnit.SECONDS)) {
                throw new IllegalStateException(
                        "Tempo limite para iniciar a operação.");
            }

            repositorio.reduzirEstoque(
                    uuid,
                    Setor.PISTA,
                    Definicao.INTEIRA,
                    30
            ).orElseThrow();

            return true;
        };

        try {
            Future<Boolean> primeiraOperacao =
                    executor.submit(operacao);

            Future<Boolean> segundaOperacao =
                    executor.submit(operacao);

            assertTrue(prontas.await(5, TimeUnit.SECONDS));

            inicio.countDown();

            assertTrue(
                    primeiraOperacao.get(15, TimeUnit.SECONDS)
            );

            assertTrue(
                    segundaOperacao.get(15, TimeUnit.SECONDS)
            );

            assertEquals(
                    40,
                    consultarTipoIngresso(uuid).getTotalDisponivel()
            );

        } finally {
            inicio.countDown();
            executor.shutdownNow();
            executor.awaitTermination(15, TimeUnit.SECONDS);
        }
    }
}