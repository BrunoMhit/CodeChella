package br.com.alura.codechella.infra.exception;

import br.com.alura.codechella.application.exception.ValidacaoException;
import br.com.alura.codechella.domain.ingresso.TipoIngressoDuplicadoException;
import br.com.alura.codechella.domain.ingresso.EstoqueInsuficienteException;
import br.com.alura.codechella.domain.ingresso.TipoIngressoNaoEncontradoException;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class TratadorDeErros {

    private static final Logger logger =
            LoggerFactory.getLogger(TratadorDeErros.class);

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity tratarErro404() {
        return ResponseEntity.notFound().build();
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity tratarErro400(
            MethodArgumentNotValidException ex) {

        var erros = ex.getFieldErrors();

        return ResponseEntity.badRequest()
                .body(erros.stream()
                        .map(DadosErroValidacao::new)
                        .toList());
    }

    @ExceptionHandler(ValidacaoException.class)
    public ResponseEntity tratarErroRegraDeNegocio(
            ValidacaoException ex) {

        return ResponseEntity.badRequest()
                .body(ex.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> tratarErro500(Exception ex) {

        logger.error("Erro interno inesperado na aplicação.", ex);

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Ocorreu um erro interno no servidor.");
    }

    private record DadosErroValidacao(
            String campo, String mensagem) {

        public DadosErroValidacao(FieldError erro) {
            this(erro.getField(), erro.getDefaultMessage());
        }
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<String> tratarErroTipoInvalido(
            MethodArgumentTypeMismatchException ex) {

        return ResponseEntity.badRequest()
                .body("Valor inválido para o seguinte parâmetro: "
                        + ex.getMessage());
    }

    @ExceptionHandler(TipoIngressoDuplicadoException.class)
    public ResponseEntity<String> tratarErro409(
            TipoIngressoDuplicadoException ex) {

        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ex.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> tratarErroArgumentoInvalido(
            IllegalArgumentException ex) {

        return ResponseEntity.badRequest()
                .body("Dados inválidos para a operação.");
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<String> tratarErroJsonInvalido(
            HttpMessageNotReadableException ex) {

        return ResponseEntity.badRequest()
                .body("O corpo da requisição contém dados inválidos.");
    }

    @ExceptionHandler(EstoqueInsuficienteException.class)
    public ResponseEntity<String> tratarEstoqueInsuficiente(
            EstoqueInsuficienteException ex) {

        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ex.getMessage());
    }

    @ExceptionHandler(TipoIngressoNaoEncontradoException.class)
    public ResponseEntity<String> tratarTipoIngressoNaoEncontrado(
            TipoIngressoNaoEncontradoException ex) {

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ex.getMessage());
    }
}