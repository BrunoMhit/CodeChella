package br.com.alura.codechella.domain.ingresso;

public class EstoqueInsuficienteException extends IllegalArgumentException {

    public EstoqueInsuficienteException(String mensagem) {
        super(mensagem);
    }
}