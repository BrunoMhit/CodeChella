package br.com.alura.codechella.domain.ingresso;

public class TipoIngressoDuplicadoException extends IllegalArgumentException {
    public TipoIngressoDuplicadoException(String mensagem) {
        super(mensagem);
    }
}