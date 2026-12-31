package br.com.alura.codechella.infra.ingresso;

import br.com.alura.codechella.infra.evento.EventoEntity;
import br.com.alura.codechella.domain.ingresso.Definicao;
import br.com.alura.codechella.domain.ingresso.Setor;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
        name = "tipo_ingresso",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_tipo_ingresso_evento_setor_definicao",
                        columnNames = {
                                "evento_id",
                                "setor",
                                "definicao"
                        }
                )
        }
)
public class TipoIngressoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JsonIgnore
    private EventoEntity evento;

    @Enumerated(EnumType.STRING)
    private Setor setor;

    @Enumerated(EnumType.STRING)
    private Definicao definicao;

    private Double valor;
    private int totalDisponivel;

    @OneToMany(
            mappedBy = "tipo",
            cascade = CascadeType.ALL,
            fetch = FetchType.EAGER
    )
    @JsonIgnore
    private List<IngressoEntity> ingressos = new ArrayList<>();

    protected TipoIngressoEntity() {
    }

    public TipoIngressoEntity(
            Setor setor,
            Definicao definicao,
            Double valor,
            int totalDisponivel) {

        this.setor = setor;
        this.definicao = definicao;
        this.valor = valor;
        this.totalDisponivel = totalDisponivel;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public EventoEntity getEvento() {
        return evento;
    }

    public void setEvento(EventoEntity evento) {
        this.evento = evento;
    }

    public Setor getSetor() {
        return setor;
    }

    public void setSetor(Setor setor) {
        this.setor = setor;
    }

    public Definicao getDefinicao() {
        return definicao;
    }

    public void setDefinicao(Definicao definicao) {
        this.definicao = definicao;
    }

    public Double getValor() {
        return valor;
    }

    public void setValor(Double valor) {
        this.valor = valor;
    }

    public int getTotalDisponivel() {
        return totalDisponivel;
    }

    public void setTotalDisponivel(int totalDisponivel) {
        this.totalDisponivel = totalDisponivel;
    }

    public List<IngressoEntity> getIngressos() {
        return ingressos;
    }

    public void setIngressos(List<IngressoEntity> ingressos) {
        ingressos.forEach(i -> i.setTipo(this));
        this.ingressos = ingressos;
    }
}