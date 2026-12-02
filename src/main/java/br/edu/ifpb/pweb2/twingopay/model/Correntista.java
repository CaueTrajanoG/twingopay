package br.edu.ifpb.pweb2.twingopay.model;

import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "tb_correntista")
@Getter
@Setter
@NoArgsConstructor
@ToString(exclude = "contas")
public class Correntista {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotBlank(message = "Informe o usuário.")
    @Size(min = 3, max = 30, message = "O usuário deve ter entre 3 e 30 caracteres.")
    @Column(unique = true, nullable = false)
    private String username;

    @NotBlank(message = "Informe a senha.")
    @Size(min = 6, message = "A senha deve ter pelo menos 6 caracteres.")
    private String senha;

    private boolean admin;

    public Integer getId() {
        return this.id;
    }

    @Column(nullable = false, columnDefinition = "boolean default false")
    private boolean bloqueado;

    public String getNome() {
        return this.username;
    }

    public String getSenha() {
        return this.senha;
    }

    public void setSenha(String encryptSenha) {
        this.senha = encryptSenha;
    }

    public boolean isAdmin() {
        return this.admin;
    }

    public boolean isBloqueado() {
        return this.bloqueado;
    }

    public void setBloqueado(boolean block) {
        this.bloqueado = block;
    }

    public String getUsername() {
        return this.username;
    }

    @OneToMany(mappedBy = "correntista", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Conta> contas;

}
