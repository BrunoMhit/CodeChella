package br.com.alura.codechella.domain.ingresso;

public class TipoIngressoNaoEncontradoException extends IllegalArgumentException {

    public TipoIngressoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}