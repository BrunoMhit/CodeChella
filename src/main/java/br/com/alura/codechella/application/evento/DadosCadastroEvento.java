package br.com.alura.codechella.application.evento;

import br.com.alura.codechella.domain.evento.Categoria;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record DadosCadastroEvento(
        @NotNull(message = "Preencha a categoria do evento!")
        Categoria categoria,

        @NotBlank(message = "Preencha a descrição do evento!")
        String descricao,

        @NotNull(message = "Preencha o endereço do evento!")
        @Valid
        DadosEndereco endereco,

        @NotNull(message = "Preecnha a data do evento!")
        @Future(message = "Preencha a data do evento!")
        LocalDateTime data
) {
}
