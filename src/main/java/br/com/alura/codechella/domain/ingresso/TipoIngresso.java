package br.com.alura.codechella.domain.ingresso;

public class TipoIngresso {

    private final Setor setor;
    private final Definicao definicao;
    private final Double valor;
    private int totalDisponivel;

    public TipoIngresso(Setor setor, Definicao definicao,
                        Double valor, int totalDisponivel) {

        if (setor == null) {
            throw new IllegalArgumentException(
                    "O setor do ingresso é obrigatório.");
        }
        if (definicao == null) {
            throw new IllegalArgumentException(
                    "A definição do ingresso é obrigatória.");
        }
        if (valor == null || !Double.isFinite(valor) || valor < 0) {
            throw new IllegalArgumentException(
                    "O valor do ingresso deve ser válido e não negativo.");
        }
        if (totalDisponivel < 0) {
            throw new IllegalArgumentException(
                    "A quantidade disponível não pode ser negativa.");
        }

        this.setor = setor;
        this.definicao = definicao;
        this.valor = valor;
        this.totalDisponivel = totalDisponivel;
    }

    public boolean possuiDisponibilidade() {
        return totalDisponivel > 0;
    }

    public void reduzirEstoque(int quantidade) {
        if (quantidade <= 0) {
            throw new IllegalArgumentException(
                    "Deve ser maior que zero.");
        }

        if (quantidade > totalDisponivel) {
            throw new EstoqueInsuficienteException(
                    "Estoque insuficiente de ingressos.");
        }

        this.totalDisponivel -= quantidade;
    }

    public void reporEstoque(int quantidade) {
        if (quantidade <= 0) {
            throw new IllegalArgumentException(
                    "Deve ser maior que zero.");
        }

        if (quantidade > Integer.MAX_VALUE - totalDisponivel) {
            throw new IllegalArgumentException(
                    "A quantidade excede o limite de estoque.");
        }

        this.totalDisponivel += quantidade;
    }

    public Setor getSetor() {
        return setor;
    }

    public Definicao getDefinicao() {
        return definicao;
    }

    public Double getValor() {
        return valor;
    }

    public int getTotalDisponivel() {
        return totalDisponivel;
    }
}