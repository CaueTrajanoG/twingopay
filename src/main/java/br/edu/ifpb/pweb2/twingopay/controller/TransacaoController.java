package br.edu.ifpb.pweb2.twingopay.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import br.edu.ifpb.pweb2.twingopay.enuns.Movimento;
import br.edu.ifpb.pweb2.twingopay.exception.DadosInvalidosException;
import br.edu.ifpb.pweb2.twingopay.model.Categoria;
import br.edu.ifpb.pweb2.twingopay.model.Conta;
import br.edu.ifpb.pweb2.twingopay.model.Transacao;
import br.edu.ifpb.pweb2.twingopay.repository.CategoriaRepository;
import br.edu.ifpb.pweb2.twingopay.repository.ContaRepository;
import br.edu.ifpb.pweb2.twingopay.repository.TransacaoRepository;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

@Controller
@RequestMapping("/transacoes")
public class TransacaoController {

    @Autowired
    private TransacaoRepository transacaoRepository;

    @Autowired
    private ContaRepository contaRepository;

    @Autowired
    private CategoriaRepository categoriaRepository;

    @GetMapping("/nova")
    public String formNovaTransacao(
            @RequestParam Integer contaId,
            Model model,
            HttpSession session) {
        if (session.getAttribute("correntistaLogado") == null) {
            return "redirect:/login";
        }

        Optional<Conta> contaOpt = contaRepository.findById(contaId);
        if (contaOpt.isEmpty()) {
            return "redirect:/correntistas/list";
        }

        Transacao transacao = new Transacao();
        transacao.setConta(contaOpt.get());

        model.addAttribute("transacao", transacao);
        model.addAttribute("conta", contaOpt.get());
        model.addAttribute("categorias", categoriasParaFormulario(transacao));
        model.addAttribute("movimentos", Movimento.values());

        return "transacoes/form";
    }

    @PostMapping("/salvar")
    public String salvarTransacao(@Valid Transacao transacao, BindingResult result,
            Model model, RedirectAttributes redirectAttributes) {

        Integer contaId = transacao.getConta() != null ? transacao.getConta().getId() : null;
        Conta conta = (contaId == null) ? null : contaRepository.findById(contaId).orElse(null);
        if (conta == null) {
            return "redirect:/correntistas/list";
        }

        if (result.hasErrors()) {
            model.addAttribute("conta", conta);
            model.addAttribute("categorias", categoriasParaFormulario(transacao));
            model.addAttribute("movimentos", Movimento.values());
            return "transacoes/form";
        }

        transacao.setConta(conta);
        transacaoRepository.save(transacao);
        redirectAttributes.addFlashAttribute("mensagem", "Transação salva!");
        return "redirect:/correntistas/contas/" + conta.getId();
    }

    @GetMapping("/editar/{id}")
    public String formEditarTransacao(
            @PathVariable("id") Integer id,
            Model model,
            HttpSession session) {
        if (session.getAttribute("correntistaLogado") == null) {
            return "redirect:/login";
        }

        Optional<Transacao> transacaoOpt = transacaoRepository.findById(id);
        if (transacaoOpt.isEmpty()) {
            return "redirect:/correntistas/list";
        }

        Transacao transacao = transacaoOpt.get();

        model.addAttribute("transacao", transacao);
        model.addAttribute("conta", transacao.getConta());
        model.addAttribute("categorias", categoriasParaFormulario(transacao));
        model.addAttribute("movimentos", Movimento.values());

        return "transacoes/form";
    }

    private List<Categoria> categoriasParaFormulario(Transacao transacao) {
        List<Categoria> categorias = new ArrayList<>(categoriaRepository.findByAtivoTrueOrderByNomeAsc());
        Categoria atual = transacao.getCategoria();
        if (atual != null && atual.getId() != null
                && categorias.stream().noneMatch(c -> c.getId().equals(atual.getId()))) {
            categoriaRepository.findById(atual.getId()).ifPresent(categorias::add);
        }
        return categorias;
    }
}
