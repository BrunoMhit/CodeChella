package br.com.alura.codechella.domain.evento;

import br.com.alura.codechella.domain.ingresso.TipoIngresso;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.Objects;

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

        boolean jaExiste = tipoIngressos.stream()
                .anyMatch(tipo ->
                        tipo.getSetor() == tipoIngresso.getSetor()
                                && tipo.getDefinicao() == tipoIngresso.getDefinicao());
        if (jaExiste) {
            throw new IllegalArgumentException(
                    "Já tem um tipo de ingresso com esse setor e definição");
        }

        this.tipoIngressos.add(tipoIngresso);
    }

    public void aumentaNumeroDeIngressoPorTipo(){
        //implementar aqui, uma classe não poded só ter get e set, regra de negócio vai aqui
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
