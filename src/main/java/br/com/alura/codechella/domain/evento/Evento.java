package br.com.alura.codechella.domain.evento;

import br.com.alura.codechella.domain.ingresso.TipoIngresso;
import br.com.alura.codechella.domain.ingresso.TipoIngressoDuplicadoException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.Objects;
import br.com.alura.codechella.domain.ingresso.Definicao;
import br.com.alura.codechella.domain.ingresso.Setor;
import java.util.Optional;
import br.com.alura.codechella.domain.ingresso.TipoIngressoNaoEncontradoException;

public class Evento {
    private final UUID uuid;
    private Categoria categoria;
    private String descricao;
    private LocalDateTime dateTime;
    private Endereco endereco;
    private final List<TipoIngresso> tipoIngressos = new ArrayList<>();

    public Evento(Categoria categoria, String descricao, LocalDateTime dateTime, Endereco endereco) {
        this.categoria = categoria;
        this.descricao = descricao;
        this.dateTime = dateTime;
        this.endereco = endereco;

        this.uuid = UUID.randomUUID();
    }

    public Evento(UUID uuid, Categoria categoria, String descricao, LocalDateTime dateTime, Endereco endereco){
        this.uuid = Objects.requireNonNull(uuid);
        this.categoria = categoria;
        this.descricao = descricao;
        this.dateTime = dateTime;
        this.endereco = endereco;

    }

    public void incluiNovoTipoDeIngressoAoEvento(TipoIngresso tipoIngresso) {

        if (tipoIngresso == null) {
            throw new IllegalArgumentException(
                    "O tipo de ingresso não pode ser do tipo nulo");
        }

        boolean jaExiste = buscarTipoIngresso(
                tipoIngresso.getSetor(),
                tipoIngresso.getDefinicao()).isPresent();

        if (jaExiste) {
            throw new TipoIngressoDuplicadoException(
                    "Já tem um tipo de ingresso com esse setor e definição");
        }

        this.tipoIngressos.add(tipoIngresso);
    }

    public Optional<TipoIngresso> buscarTipoIngresso(Setor setor, Definicao definicao) {

        if (setor == null || definicao == null) {
            throw new IllegalArgumentException(
                    "O setor e a definição são obrigatórios.");
        }

        return tipoIngressos.stream()
                .filter(tipo -> tipo.getSetor() == setor
                        && tipo.getDefinicao() == definicao)
                .findFirst();
    }


    public void reduzirEstoqueDeIngresso(Setor setor, Definicao definicao, int quantidade) {

        TipoIngresso ingresso = obterTipoIngresso(setor, definicao);

        ingresso.reduzirEstoque(quantidade);
    }

    public void reporEstoqueDeIngresso(Setor setor, Definicao definicao, int quantidade) {

        TipoIngresso ingresso = obterTipoIngresso(setor, definicao);

        ingresso.reporEstoque(quantidade);
    }

    private TipoIngresso obterTipoIngresso(Setor setor, Definicao definicao) {

        return buscarTipoIngresso(setor, definicao)
                .orElseThrow(() ->
                        new TipoIngressoNaoEncontradoException(
                                "Tipo de ingresso não encontrado no evento."));
    }

    public UUID getUuid(){
        return uuid;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public String getDescricao() {
        return descricao;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public Endereco getEndereco() {
        return endereco;
    }

    public List<TipoIngresso> getTipoIngressos() {
        return List.copyOf(tipoIngressos);
    }
}
