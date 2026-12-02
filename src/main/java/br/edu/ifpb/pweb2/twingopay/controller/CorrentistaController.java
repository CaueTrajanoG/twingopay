package br.edu.ifpb.pweb2.twingopay.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import br.edu.ifpb.pweb2.twingopay.enuns.Movimento;
import br.edu.ifpb.pweb2.twingopay.exception.AcessoNegadoException;
import br.edu.ifpb.pweb2.twingopay.exception.RecursoNaoEncontradoException;
import br.edu.ifpb.pweb2.twingopay.model.Comentario;
import br.edu.ifpb.pweb2.twingopay.model.Conta;
import br.edu.ifpb.pweb2.twingopay.model.Correntista;
import br.edu.ifpb.pweb2.twingopay.model.Transacao;
import br.edu.ifpb.pweb2.twingopay.repository.ComentarioRepository;
import br.edu.ifpb.pweb2.twingopay.repository.ContaRepository;
import br.edu.ifpb.pweb2.twingopay.repository.CorrentistaRepository;
import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/correntistas")
public class CorrentistaController {

    @Autowired
    private ComentarioRepository comentarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private CorrentistaRepository correntistaRepository;

    @Autowired
    private ContaRepository contaRepository;

    @GetMapping("/form")
    public String getForm(Correntista correntista, Model model) {
        model.addAttribute("correntista", correntista);
        return "correntistas/form";
    }

    @GetMapping("/list")
    public String getList(Model model, HttpSession session) {
        Correntista correntista = (Correntista) session.getAttribute("correntistaLogado");
        if (correntista == null) {
            return "redirect:/login";
        }
        model.addAttribute("contas", contaRepository.findByCorrentista_id(correntista.getId()));
        return "correntistas/list";
    }

    @PostMapping("/save")
    public String save(Correntista correntista, RedirectAttributes attr, Model model) {
        correntista.setSenha(passwordEncoder.encode(correntista.getSenha()));
        correntistaRepository.save(correntista);
        model.addAttribute("correntistas", correntistaRepository.findAll());
        return "redirect:/correntistas/list";
    }

    @GetMapping("/contas/{id}")
    public String detalhesConta(
            @PathVariable Integer id,
            @RequestParam(value = "dataInicio", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate dataInicio,
            @RequestParam(value = "dataFim", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate dataFim,
            HttpSession session,
            Model model) {

        Correntista correntista = (Correntista) session.getAttribute("correntistaLogado");
        if (correntista == null) {
            return "redirect:/login";
        }

        Optional<Conta> contaOpt = contaRepository.findById(id);
        if (contaOpt.isEmpty()) {
            throw new RecursoNaoEncontradoException("Conta não encontrada");
        }

        if (!contaOpt.get().getCorrentistaId().equals(correntista.getId())) {
            throw new AcessoNegadoException("Você não tem acesso a essa conta");
        }

        Conta conta = contaOpt.get();

        if (dataInicio == null && dataFim == null) {
            YearMonth mesAtual = YearMonth.now();
            dataInicio = mesAtual.atDay(1);
            dataFim = mesAtual.atEndOfMonth();
        } else if (dataFim == null) {
            dataFim = YearMonth.from(dataInicio).atEndOfMonth(); // só início: até o fim daquele mês
        } else if (dataInicio == null) {
            dataInicio = YearMonth.from(dataFim).atDay(1); // só fim: desde o começo daquele mês
        }

        if (dataInicio.isAfter(dataFim)) { // datas invertidas, ele desinverte
            LocalDate tmp = dataInicio;
            dataInicio = dataFim;
            dataFim = tmp;
        }

        LocalDate inicioFiltro = dataInicio;
        LocalDate fimFiltro = dataFim;

        List<Transacao> transacoesFiltradas = conta.getTransacoes();

        if (inicioFiltro != null && fimFiltro != null) {
            transacoesFiltradas = transacoesFiltradas.stream()
                    .filter(t -> t.getData() != null
                            && !t.getData().isBefore(inicioFiltro)
                            && !t.getData().isAfter(fimFiltro))
                    .collect(Collectors.toList());
        }

        BigDecimal saldoPeriodo = transacoesFiltradas.stream()
                .map(t -> t.getMovimento() == Movimento.DEBITO ? t.getValor().negate() : t.getValor())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        model.addAttribute("saldoPeriodo", saldoPeriodo);

        Map<Integer, Comentario> comentarios = new HashMap<>();

        for (Transacao t : transacoesFiltradas) {
            comentarioRepository.findByTransacao_Id(t.getId())
                    .ifPresent(comentario -> comentarios.put(t.getId(), comentario));
        }

        model.addAttribute("comentarios", comentarios);

        model.addAttribute("conta", conta);
        model.addAttribute("transacoes", transacoesFiltradas);
        model.addAttribute("dataInicio", dataInicio);
        model.addAttribute("dataFim", dataFim);

        return "contas/detalhesConta";
    }

    @GetMapping("/contas/novaConta")
    public String formNovaConta(HttpSession session, Model model) {
        Correntista correntista = (Correntista) session.getAttribute("correntistaLogado");
        if (correntista == null) {
            return "redirect:/login";
        }
        model.addAttribute("conta", new Conta());
        return "contas/novaConta";
    }
}