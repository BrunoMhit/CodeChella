package br.com.alura.codechella.config;

import br.com.alura.codechella.application.usecases.ListarEventos;
import br.com.alura.codechella.application.gateways.RepositorioDeEvento;
import br.com.alura.codechella.infra.evento.EventoRepository;
import br.com.alura.codechella.infra.gateways.EventoEntityMapper;
import br.com.alura.codechella.infra.gateways.RepositorioDeEventoJpa;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import br.com.alura.codechella.application.usecases.CriarEvento;
import br.com.alura.codechella.application.usecases.BuscarEvento;
import br.com.alura.codechella.application.usecases.CadastrarTipoIngresso;
import br.com.alura.codechella.infra.ingresso.TipoRepository;
import br.com.alura.codechella.application.usecases.ReduzirEstoque;
import br.com.alura.codechella.application.usecases.ReporEstoque;

@Configuration
public class EventoConfig {
    @Bean
    RepositorioDeEvento criarRepositorioEventoJpa(EventoRepository repositorio, EventoEntityMapper mapper, TipoRepository tipoRepository) {
        return new RepositorioDeEventoJpa(repositorio, mapper, tipoRepository);
    }

    @Bean
    EventoEntityMapper retornoEventoMapper(){
        return new EventoEntityMapper();
    }

    @Bean
    ListarEventos listarEventos(RepositorioDeEvento repositorio){
        return new ListarEventos(repositorio);
    }

    @Bean
    CriarEvento criarEvento(RepositorioDeEvento repositorio){
        return new CriarEvento(repositorio);
    }

    @Bean
    BuscarEvento buscarEvento(RepositorioDeEvento repositorio) {
        return new BuscarEvento(repositorio);
    }

    @Bean
    ReduzirEstoque reduzirEstoque(RepositorioDeEvento repositorio) {
        return new ReduzirEstoque(repositorio);
    }

    @Bean
    ReporEstoque reporEstoque(RepositorioDeEvento repositorio) {
        return new ReporEstoque(repositorio);
    }

    @Bean
    CadastrarTipoIngresso cadastrarTipoIngresso(RepositorioDeEvento repositorio) {
        return new CadastrarTipoIngresso(repositorio);
    }
}
