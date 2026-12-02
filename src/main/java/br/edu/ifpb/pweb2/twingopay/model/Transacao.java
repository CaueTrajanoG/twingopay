package br.edu.ifpb.pweb2.twingopay.model;

import java.math.BigDecimal;
import java.time.LocalDate;

import br.edu.ifpb.pweb2.twingopay.enuns.Movimento;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "tb_transacao")
@Getter
@Setter
@NoArgsConstructor
@ToString(exclude = "conta")
public class Transacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotNull(message = "Informe a data.")
    private LocalDate data;

    @NotBlank(message = "Informe a descrição.")
    @Size(max = 100, message = "A descrição deve ter no máximo 100 caracteres.")
    private String descricao;

    @NotNull(message = "Informe o valor.")
    @DecimalMin(value = "0.01", message = "O valor deve ser maior que zero.")
    private BigDecimal valor;

    @NotNull(message = "Selecione o movimento.")
    @Enumerated(EnumType.STRING)
    private Movimento movimento;

    @NotNull(message = "Selecione a categoria.")
    @ManyToOne
    private Categoria categoria;

    @ManyToOne
    private Conta conta;

    public BigDecimal getValor() {
        return this.valor;
    }

    public LocalDate getData() {
        return this.data;
    }

    public Categoria getCategoria() {
        return this.categoria;
    }

    public Integer getId() {
        return this.id;
    }

    public Movimento getMovimento() {
        return this.movimento;
    }
}
