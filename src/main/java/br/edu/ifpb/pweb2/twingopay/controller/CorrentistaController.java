
package br.edu.ifpb.pweb2.twingopay.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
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
import br.edu.ifpb.pweb2.twingopay.repository.TransacaoRepository;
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

    @Autowired
    private TransacaoRepository transacaoRepository;

    @GetMapping("/form")
    public String getForm(Correntista correntista, Model model) {
        model.addAttribute("correntista", correntista);
        return "correntistas/form";
    }

    @GetMapping("/list")
    public String getList(
            @RequestParam(value = "pagina", defaultValue = "0") int pagina,
            Model model,
            HttpSession session) {

        Correntista correntista = (Correntista) session.getAttribute("correntistaLogado");

        if (correntista == null) {
            return "redirect:/login";
        }

        PageRequest pageable = PageRequest.of(
                Math.max(pagina, 0),
                10,
                Sort.by("id").ascending()
        );

        Page<Conta> contas = contaRepository.findByCorrentista_id(
                correntista.getId(), pageable
        );

        model.addAttribute("contas", contas);
        model.addAttribute("paginaAtual", contas.getNumber());
        model.addAttribute("totalPaginas", contas.getTotalPages());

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
            @RequestParam(value = "dataInicio", required = false)
            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate dataInicio,
            @RequestParam(value = "dataFim", required = false)
            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate dataFim,
            @RequestParam(value = "pagina", defaultValue = "0") int pagina,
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
            dataFim = YearMonth.from(dataInicio).atEndOfMonth();
        } else if (dataInicio == null) {
            dataInicio = YearMonth.from(dataFim).atDay(1);
        }

        if (dataInicio.isAfter(dataFim)) {
            LocalDate tmp = dataInicio;
            dataInicio = dataFim;
            dataFim = tmp;
        }

        PageRequest pageable = PageRequest.of(
                Math.max(pagina, 0),
                10,
                Sort.by("data").descending()
        );

        Page<Transacao> transacoes = transacaoRepository.findByConta_IdAndDataBetween(
                conta.getId(),
                dataInicio,
                dataFim,
                pageable
        );

        BigDecimal saldoPeriodo = transacaoRepository.calcularSaldoPeriodo(
                conta.getId(),
                dataInicio,
                dataFim,
                Movimento.DEBITO
        );

        Map<Integer, Comentario> comentarios = new HashMap<>();

        for (Transacao t : transacoes.getContent()) {
            comentarioRepository.findByTransacao_Id(t.getId())
                    .ifPresent(comentario -> comentarios.put(t.getId(), comentario));
        }

        model.addAttribute("saldoPeriodo", saldoPeriodo);
        model.addAttribute("comentarios", comentarios);
        model.addAttribute("conta", conta);
        model.addAttribute("transacoes", transacoes);
        model.addAttribute("paginaAtual", transacoes.getNumber());
        model.addAttribute("totalPaginas", transacoes.getTotalPages());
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
