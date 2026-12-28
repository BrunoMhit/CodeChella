package br.com.alura.codechella.infra.controller;



import br.com.alura.codechella.application.evento.DadosCadastroEvento;
import br.com.alura.codechella.application.usecases.CriarEvento;
import br.com.alura.codechella.application.usecases.ListarEventos;
import br.com.alura.codechella.domain.evento.Endereco;
import br.com.alura.codechella.domain.evento.Evento;
import jakarta.validation.Valid;
import br.com.alura.codechella.application.usecases.ReduzirEstoque;
import br.com.alura.codechella.application.ingresso.DadosMovimentacaoEstoque;
import org.springframework.http.HttpStatus;
import br.com.alura.codechella.application.usecases.CadastrarTipoIngresso;
import br.com.alura.codechella.application.ingresso.DadosCadastroTipoIngresso;
import br.com.alura.codechella.domain.ingresso.TipoIngresso;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import br.com.alura.codechella.application.usecases.BuscarEvento;
import java.util.UUID;
import br.com.alura.codechella.application.usecases.ReporEstoque;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/eventos")
public class EventoController {
    private final CriarEvento criarEvento;
    private final ListarEventos listarEventos;
    private final BuscarEvento buscarEvento;
    private final CadastrarTipoIngresso cadastrarTipoIngresso;
    private final ReduzirEstoque reduzirEstoque;
    private final ReporEstoque reporEstoque;

    public EventoController(CriarEvento criarEvento, ListarEventos listarEventos, BuscarEvento buscarEvento, CadastrarTipoIngresso cadastrarTipoIngresso, ReduzirEstoque reduzirEstoque, ReporEstoque reporEstoque) {
        this.criarEvento = criarEvento;
        this.listarEventos = listarEventos;
        this.buscarEvento = buscarEvento;
        this.cadastrarTipoIngresso = cadastrarTipoIngresso;
        this.reduzirEstoque = reduzirEstoque;
        this.reporEstoque = reporEstoque;
    }

    @PostMapping
    public ResponseEntity<EventoDto> cadastrarEvento(
            @RequestBody @Valid DadosCadastroEvento dados) {

        Endereco endereco = new Endereco(
                dados.endereco().cep(),
                dados.endereco().numero(),
                dados.endereco().complemento()
        );

        Evento evento = new Evento(
                dados.categoria(),
                dados.descricao(),
                dados.data(),
                endereco
        );

        Evento salvo = criarEvento.cadastrarEvento(evento);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(converterParaDto(salvo));
    }
    @GetMapping
    public List<EventoDto> listarEventos() {
        return listarEventos.obterTodosEventos().stream()
                .map(this::converterParaDto)
                .collect(Collectors.toList());
    }
    private EventoDto converterParaDto(Evento evento) {
        return new EventoDto(
                evento.getUuid(),
                evento.getCategoria(),
                evento.getDescricao(),
                evento.getDateTime(),
                evento.getEndereco().getCep(),
                evento.getEndereco().getNumero(),
                evento.getEndereco().getComplemento()
        );
    }

    @GetMapping("/{uuid}")
    public ResponseEntity<EventoDto> buscarEventoPorUuid(
            @PathVariable UUID uuid){
        return buscarEvento.buscarPorUuid(uuid).map(this::converterParaDto).map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/{uuid}/tipos-ingresso")
    public ResponseEntity<TipoIngressoDto> cadastrarTipoIngresso(
            @PathVariable UUID uuid,
            @RequestBody @Valid DadosCadastroTipoIngresso dados) {

        TipoIngresso tipo = new TipoIngresso(
                dados.setor(),
                dados.definicao(),
                dados.valor(),
                dados.totalDisponivel()
        );

        return cadastrarTipoIngresso.cadastrarTipoIngresso(uuid, tipo)
                .map(evento -> ResponseEntity.status(HttpStatus.CREATED)
                        .body(converterTipoIngressoParaDto(evento, tipo)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    private TipoIngressoDto converterTipoIngressoParaDto(Evento evento, TipoIngresso tipo) {

        return new TipoIngressoDto(
                evento.getUuid(),
                tipo.getSetor(),
                tipo.getDefinicao(),
                tipo.getValor(),
                tipo.getTotalDisponivel()
        );
    }

    @PatchMapping("/{uuid}/tipos-ingresso/estoque/reduzir")
    public ResponseEntity<TipoIngressoDto> reduzirEstoque(
            @PathVariable UUID uuid,
            @RequestBody @Valid DadosMovimentacaoEstoque dados) {

        return reduzirEstoque.reduzirEstoque(
                        uuid,
                        dados.setor(),
                        dados.definicao(),
                        dados.quantidade())
                .map(evento -> {
                    TipoIngresso tipo = evento.buscarTipoIngresso(
                                    dados.setor(), dados.definicao())
                            .orElseThrow(() -> new IllegalStateException(
                                    "Tipo de ingresso não encontrado após a atualização."));

                    return ResponseEntity.ok(
                            converterTipoIngressoParaDto(evento, tipo));
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PatchMapping("/{uuid}/tipos-ingresso/estoque/repor")
    public ResponseEntity<TipoIngressoDto> reporEstoque(
            @PathVariable UUID uuid,
            @RequestBody @Valid DadosMovimentacaoEstoque dados) {

        return reporEstoque.reporEstoque(
                        uuid,
                        dados.setor(),
                        dados.definicao(),
                        dados.quantidade())
                .map(evento -> {
                    TipoIngresso tipo = evento.buscarTipoIngresso(
                                    dados.setor(), dados.definicao())
                            .orElseThrow(() -> new IllegalStateException(
                                    "Tipo de ingresso não encontrado após a atualização."));

                    return ResponseEntity.ok(
                            converterTipoIngressoParaDto(evento, tipo));
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/{uuid}/tipos-ingresso")
    public ResponseEntity<List<TipoIngressoDto>> listarTiposIngresso(
            @PathVariable UUID uuid) {

        return buscarEvento.buscarPorUuid(uuid)
                .map(evento -> evento.getTipoIngressos().stream()
                        .map(tipo -> converterTipoIngressoParaDto(evento, tipo))
                        .toList())
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

}
