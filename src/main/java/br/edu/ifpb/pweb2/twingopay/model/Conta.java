package br.edu.ifpb.pweb2.twingopay.model;

import java.math.BigDecimal;
import java.util.List;

import br.edu.ifpb.pweb2.twingopay.enuns.Movimento;
import br.edu.ifpb.pweb2.twingopay.enuns.TipoConta;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "tb_conta")
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(exclude = { "transacoes", "correntista" })
public class Conta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotBlank(message = "Informe o número da conta.")
    @Size(max = 20, message = "O número deve ter no máximo 20 caracteres.")
    private String numero;

    @NotBlank(message = "Informe a descrição.")
    @Size(max = 100, message = "A descrição deve ter no máximo 100 caracteres.")
    private String descricao;

    @NotNull(message = "Selecione o tipo da conta.")
    @Enumerated(EnumType.STRING)
    private TipoConta tipo;

    @Min(value = 1, message = "O dia deve estar entre 1 e 31.")
    @Max(value = 31, message = "O dia deve estar entre 1 e 31.")
    private Integer diaFechamento;

    @ManyToOne
    private Correntista correntista;

    @OneToMany(mappedBy = "conta", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Transacao> transacoes;

    public BigDecimal getSaldo() {
        BigDecimal total = BigDecimal.ZERO;
        for (Transacao t : this.transacoes) {
            if (t.getMovimento() == Movimento.DEBITO) {
                total = total.subtract(t.getValor());
            } else {
                total = total.add(t.getValor());
            }
        }
        return total;
    }

    public List<Transacao> getTransacoes() {
        return this.transacoes;
    }

    public Integer getCorrentistaId() {
        return this.correntista.getId();
    }

    public void setCorrentista(Correntista cor) {
        this.correntista = cor;
    }

    public String getNumero() {
        return this.numero;
    }

}
