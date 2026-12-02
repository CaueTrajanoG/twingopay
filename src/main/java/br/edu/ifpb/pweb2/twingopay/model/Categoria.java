package br.edu.ifpb.pweb2.twingopay.model;

import br.edu.ifpb.pweb2.twingopay.enuns.Natureza;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "tb_categoria")
@Getter
@Setter
@NoArgsConstructor
public class Categoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotBlank(message = "Informe o nome da categoria.")
    @Size(max = 60, message = "O nome deve ter no máximo 60 caracteres.")
    private String nome;

    private boolean ativo; // remova o @NotNull: boolean primitivo nunca é null

    @NotNull(message = "Informe a ordem de exibição.")
    @Min(value = 1, message = "A ordem deve ser maior ou igual a 1.")
    private Integer ordem;

    @NotNull(message = "Informe a natureza da categoria.")
    @Enumerated(EnumType.STRING)
    private Natureza natureza;

    public String getNome() {
        return this.nome;
    }

    public boolean isAtivo() {
        return this.ativo;
    }

    public Integer getOrdem() {
        return this.ordem;
    }

}
