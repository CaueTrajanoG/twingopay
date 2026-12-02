
package br.edu.ifpb.pweb2.twingopay.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import br.edu.ifpb.pweb2.twingopay.enuns.Movimento;
import br.edu.ifpb.pweb2.twingopay.model.Categoria;
import br.edu.ifpb.pweb2.twingopay.model.Correntista;
import br.edu.ifpb.pweb2.twingopay.model.Transacao;
import br.edu.ifpb.pweb2.twingopay.repository.CategoriaRepository;
import br.edu.ifpb.pweb2.twingopay.repository.TransacaoRepository;
import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/orcamento")
public class OrcamentoController {

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private TransacaoRepository transacaoRepository;

    @GetMapping
    public String verOrcamento(
            @RequestParam(value = "ano", required = false) Integer ano,
            HttpSession session,
            Model model) {

        Correntista correntista = (Correntista) session.getAttribute("correntistaLogado");
        if (correntista == null) {
            return "redirect:/login";
        }

        if (ano == null) {
            ano = LocalDate.now().getYear();
        }

        List<Categoria> categorias = categoriaRepository.findAll();
        categorias.sort(
                Comparator.comparing(Categoria::getNatureza)
                        .thenComparingInt(Categoria::getOrdem));

        List<Transacao> transacoes = transacaoRepository.findByConta_Correntista_IdAndDataBetween(
                correntista.getId(), LocalDate.of(ano, 1, 1), LocalDate.of(ano, 12, 31));

        // Armazena os valores dos 12 meses e o total anual de cada categoria.
        Map<Integer, BigDecimal[]> valores = new HashMap<>();

        for (Categoria c : categorias) {
            BigDecimal[] linha = new BigDecimal[13];
            Arrays.fill(linha, BigDecimal.ZERO);
            valores.put(c.getId(), linha);
        }

        for (Transacao t : transacoes) {
            if (t.getCategoria() == null || t.getData() == null || t.getValor() == null) {
                continue;
            }

            BigDecimal[] linha = valores.get(t.getCategoria().getId());

            if (linha == null) {
                continue;
            }

            BigDecimal v = t.getMovimento() == Movimento.DEBITO
                    ? t.getValor().negate()
                    : t.getValor();

            int mes = t.getData().getMonthValue() - 1;

            linha[mes] = linha[mes].add(v);
            linha[12] = linha[12].add(v);
        }

        int anoAtual = LocalDate.now().getYear();

        List<Integer> anos = new ArrayList<>(
                IntStream.rangeClosed(anoAtual - 5, anoAtual + 1)
                        .boxed()
                        .toList());

        if (!anos.contains(ano)) {
            anos.add(ano);
            Collections.sort(anos);
        }

        model.addAttribute("anos", anos);

        // Esconde categorias desativadas que não têm nenhum valor no ano.
        categorias.removeIf(c -> !c.isAtivo()
                && Arrays.stream(valores.get(c.getId()))
                        .allMatch(v -> v.signum() == 0));

        // Prepara os dados que serão utilizados pelo gráfico Chart.js.
        List<Map<String, Object>> dadosGrafico = new ArrayList<>();

        for (Categoria categoria : categorias) {
            Map<String, Object> dadosCategoria = new LinkedHashMap<>();

            dadosCategoria.put("nome", categoria.getNome());
            dadosCategoria.put("natureza", categoria.getNatureza().name());
            dadosCategoria.put(
                    "valores",
                    Arrays.asList(Arrays.copyOf(valores.get(categoria.getId()), 12)));

            dadosGrafico.add(dadosCategoria);
        }

        model.addAttribute("categorias", categorias);
        model.addAttribute("valores", valores);
        model.addAttribute("dadosGrafico", dadosGrafico);
        model.addAttribute("anoSelecionado", ano);
        model.addAttribute("titulo", "Orçamento Anual");

        return "orcamento/anual";
    }
}
