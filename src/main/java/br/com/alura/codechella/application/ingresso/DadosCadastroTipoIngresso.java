package br.com.alura.codechella.application.ingresso;

import br.com.alura.codechella.domain.ingresso.Definicao;
import br.com.alura.codechella.domain.ingresso.Setor;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record DadosCadastroTipoIngresso(

        @NotNull(message = "O setor do ingresso é obrigatório") Setor setor,
        @NotNull(message = "A definição do ingresso é obrigatória") Definicao definicao,
        @NotNull(message = "O valor do ingresso é obrigatório")
        @PositiveOrZero(message = "O valor não pode ser negativo") Double valor,
        @NotNull(message = "A quantidade disponível é obrigatória")
        @PositiveOrZero(message = "A quantidade disponível não pode ser negativa") Integer totalDisponivel

) {
}