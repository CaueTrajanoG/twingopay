package br.edu.ifpb.pweb2.twingopay.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import br.edu.ifpb.pweb2.twingopay.enuns.Natureza;
import br.edu.ifpb.pweb2.twingopay.model.Categoria;
import br.edu.ifpb.pweb2.twingopay.model.Correntista;
import br.edu.ifpb.pweb2.twingopay.repository.CategoriaRepository;
import br.edu.ifpb.pweb2.twingopay.repository.CorrentistaRepository;

@Component
public class DataSeeder implements CommandLineRunner {

    private final CorrentistaRepository correntistaRepo;
    private final CategoriaRepository categoriaRepo;
    private final PasswordEncoder encoder;

    public DataSeeder(CorrentistaRepository correntistaRepo,
            CategoriaRepository categoriaRepo,
            PasswordEncoder encoder) {
        this.correntistaRepo = correntistaRepo;
        this.categoriaRepo = categoriaRepo;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        criarAdmin();
        criarCategorias();
    }

    private void criarAdmin() {
        if (correntistaRepo.findByUsername("admin").isEmpty()) {
            Correntista c = new Correntista();
            c.setUsername("admin");
            c.setSenha(encoder.encode("admin123"));
            c.setAdmin(true);
            correntistaRepo.save(c);
        }
    }

    private void criarCategorias() {
        // ENTRADA
        criar("Salário", Natureza.ENTRADA, 1);
        criar("Cashback", Natureza.ENTRADA, 2);
        criar("Resgate Investimento", Natureza.ENTRADA, 3);
        criar("Outras Entradas", Natureza.ENTRADA, 4);
        // SAÍDA
        criar("Saúde e Remédios", Natureza.SAIDA, 1);
        criar("Academia e Personal", Natureza.SAIDA, 2);
        criar("Carros e Uber", Natureza.SAIDA, 3);
        criar("Educação e Cursos", Natureza.SAIDA, 4);
        criar("Lazer e Turismo", Natureza.SAIDA, 5);
        criar("Condomínio", Natureza.SAIDA, 6);
        criar("Energia", Natureza.SAIDA, 7);
        criar("Celular", Natureza.SAIDA, 8);
        criar("Internet", Natureza.SAIDA, 9);
        criar("Itens Pessoais", Natureza.SAIDA, 10);
        criar("Feira", Natureza.SAIDA, 11);
        criar("Casa", Natureza.SAIDA, 12);
        criar("Impostos", Natureza.SAIDA, 13);
        criar("Outros gastos", Natureza.SAIDA, 14);
        // INVESTIMENTO
        criar("Aporte Renda Fixa", Natureza.INVESTIMENTO, 1);
        criar("Aporte Renda Variável", Natureza.INVESTIMENTO, 2);
        criar("Aporte Reserva Emergência", Natureza.INVESTIMENTO, 3);
        criar("Aporte Previdência", Natureza.INVESTIMENTO, 4);
    }

    private void criar(String nome, Natureza natureza, int ordem) {
        if (categoriaRepo.existsByNomeIgnoreCase(nome)) {
            return; // já existe: não duplica
        }
        Categoria cat = new Categoria();
        cat.setNome(nome);
        cat.setNatureza(natureza);
        cat.setOrdem(ordem);
        cat.setAtivo(true);
        categoriaRepo.save(cat);
    }
}