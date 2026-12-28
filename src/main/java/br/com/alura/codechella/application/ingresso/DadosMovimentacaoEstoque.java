package br.com.alura.codechella.application.ingresso;

import br.com.alura.codechella.domain.ingresso.Definicao;
import br.com.alura.codechella.domain.ingresso.Setor;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record DadosMovimentacaoEstoque(

        @NotNull(message = "O setor do ingresso é obrigatório.")
        Setor setor,
        @NotNull(message = "A definição do ingresso é obrigatória.")
        Definicao definicao,
        @NotNull(message = "A quantidade é obrigatória.")
        @Positive(message = "A quantidade deve ser maior que zero.")
        Integer quantidade

) {
}