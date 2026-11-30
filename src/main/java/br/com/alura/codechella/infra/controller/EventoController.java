package br.com.alura.codechella.infra.controller;



import br.com.alura.codechella.application.usecases.ListarEventos;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/eventos")
public class EventoController {

//    @PostMapping\
//    @Transactional
//    public ResponseEntity cadastrar(@RequestBody @Valid DadosCadastroEvento dadosCadastro, UriComponentsBuilder uriBuilder) {
//        DadosEvento dadosEvento = service.cadastrarEvento(dadosCadastro);
//        var uri = uriBuilder.path("/eventos/{id}").buildAndExpand(dadosEvento.id()).toUri();
//        return ResponseEntity.created(uri).body(dadosEvento);
//    }
    private final ListarEventos listarEventos;

        public EventoController(ListarEventos listarEventos) {
            this.listarEventos = listarEventos;
        }
        @GetMapping
        public List<EventoDto> listarEventos() {
            return listarEventos.obterTodosEventos().stream()
                    .map(e -> new EventoDto(
                            e.getUuid(),
                            e.getCategoria(),
                            e.getDescricao(),
                            e.getDateTime(),
                            e.getEndereco().getCep(),
                            e.getEndereco().getNumero(),
                            e.getEndereco().getComplemento()
                    ))
                    .collect(Collectors.toList());
        }

}
