
package br.edu.ifpb.pweb2.twingopay.controller;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import br.edu.ifpb.pweb2.twingopay.enuns.Natureza;
import br.edu.ifpb.pweb2.twingopay.model.Categoria;
import br.edu.ifpb.pweb2.twingopay.model.Correntista;
import br.edu.ifpb.pweb2.twingopay.repository.CategoriaRepository;
import br.edu.ifpb.pweb2.twingopay.repository.CorrentistaRepository;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

@Controller
@RequestMapping("/admin")
public class AdministradorController {

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private CorrentistaRepository correntistaRepository;

    @Autowired
    private CategoriaRepository categoriaRepository;

    @GetMapping("/list")
    public String getList(
            @RequestParam(value = "pagina", defaultValue = "0") int pagina,
            Model model) {

        PageRequest pageable = PageRequest.of(
                Math.max(pagina, 0),
                10,
                Sort.by("id").ascending()
        );

        Page<Correntista> correntistas = correntistaRepository.findAll(pageable);

        model.addAttribute("correntistas", correntistas);
        model.addAttribute("paginaAtual", correntistas.getNumber());
        model.addAttribute("totalPaginas", correntistas.getTotalPages());

        return "correntistas/list";
    }

    @GetMapping("/login")
    public String getLogin() {
        return "admin/loginAdmin";
    }

    @PostMapping("/criarCorrentista")
    public String criarCorrentista(
            @Valid Correntista correntista,
            BindingResult result,
            @RequestParam(value = "confirmarSenha", required = false) String confirmarSenha,
            RedirectAttributes attr) {

        if (correntista.getUsername() != null
                && correntistaRepository.existsByUsername(correntista.getUsername())) {
            result.rejectValue("username", "duplicado", "Este usuário já está em uso.");
        }

        if (correntista.getSenha() != null
                && !correntista.getSenha().equals(confirmarSenha)) {
            result.rejectValue("senha", "confirmacao", "As senhas não coincidem.");
        }

        if (result.hasErrors()) {
            return "correntistas/form";
        }

        correntista.setSenha(passwordEncoder.encode(correntista.getSenha()));
        correntistaRepository.save(correntista);

        attr.addFlashAttribute(
                "mensagem",
                "Correntista '" + correntista.getUsername() + "' cadastrado com sucesso."
        );

        return "redirect:/admin/painelAdmin";
    }

    @PostMapping("/criarCategoria")
    public String criaCategoria(
            @Valid Categoria categoria,
            BindingResult result,
            RedirectAttributes attr,
            Model model) {

        if (categoria.getNome() != null
                && categoriaRepository.existsByNomeIgnoreCase(categoria.getNome().trim())) {
            result.rejectValue("nome", "duplicado", "Já existe uma categoria com esse nome.");
        }

        if (result.hasErrors()) {
            model.addAttribute("naturezas", Natureza.values());
            return "categorias/form";
        }

        categoria.setNome(categoria.getNome().trim());
        categoriaRepository.save(categoria);

        attr.addFlashAttribute(
                "mensagem",
                "Categoria '" + categoria.getNome() + "' cadastrada com sucesso."
        );

        return "redirect:/admin/categorias";
    }

    @GetMapping("/categoria/novo")
    public String formNovaCategoria(Model model) {
        Categoria categoria = new Categoria();
        categoria.setAtivo(true);

        model.addAttribute("categoria", categoria);
        model.addAttribute("naturezas", Natureza.values());

        return "categorias/form";
    }

    @GetMapping("/painelAdmin")
    public String painelAdmin(
            HttpSession session,
            @RequestParam(value = "pagina", defaultValue = "0") int pagina,
            Model model) {

        Correntista admin = (Correntista) session.getAttribute("correntistaLogado");

        if (admin == null || !admin.isAdmin()) {
            return "redirect:/login";
        }

        PageRequest pageable = PageRequest.of(
                Math.max(pagina, 0),
                10,
                Sort.by("id").ascending()
        );

        Page<Correntista> correntistas = correntistaRepository.findAll(pageable);

        model.addAttribute("admin", admin);
        model.addAttribute("correntistas", correntistas);
        model.addAttribute("paginaAtual", correntistas.getNumber());
        model.addAttribute("totalPaginas", correntistas.getTotalPages());

        return "admin/painelAdmin";
    }

    @GetMapping("/correntistas/novo")
    public String formNovoCorrentista(HttpSession session, Model model) {
        Correntista admin = (Correntista) session.getAttribute("correntistaLogado");

        if (admin == null || !admin.isAdmin()) {
            return "redirect:/login";
        }

        model.addAttribute("correntista", new Correntista());

        return "correntistas/form";
    }

    @GetMapping("/categorias")
    public String listarCategorias(
            @RequestParam(value = "ativo", required = false) Boolean ativo,
            @RequestParam(value = "pagina", defaultValue = "0") int pagina,
            Model model) {

        PageRequest pageable = PageRequest.of(
                Math.max(pagina, 0),
                10,
                Sort.by("ordem").ascending()
        );

        Page<Categoria> categorias = (ativo == null)
                ? categoriaRepository.findAll(pageable)
                : categoriaRepository.findByAtivo(ativo, pageable);

        model.addAttribute("categorias", categorias);
        model.addAttribute("filtroAtivo", ativo);

        return "categorias/list";
    }

    @GetMapping("/categoria/editar/{id}")
    public String formEditarCategoria(
            @PathVariable Integer id,
            Model model,
            RedirectAttributes attr) {

        Optional<Categoria> categoria = categoriaRepository.findById(id);

        if (categoria.isEmpty()) {
            attr.addFlashAttribute("erro", "Categoria não encontrada.");
            return "redirect:/admin/categorias";
        }

        model.addAttribute("categoria", categoria.get());
        model.addAttribute("naturezas", Natureza.values());
        model.addAttribute("editando", true);

        return "categorias/form";
    }

    @PostMapping("/categoria/editar/{id}")
    public String editarCategoria(
            @PathVariable Integer id,
            @Valid Categoria categoria,
            BindingResult result,
            RedirectAttributes attr,
            Model model) {

        Optional<Categoria> existente = categoriaRepository.findById(id);

        if (existente.isEmpty()) {
            attr.addFlashAttribute("mensagem", "Categoria não encontrada.");
            return "redirect:/admin/categorias";
        }

        String nome = categoria.getNome() == null ? "" : categoria.getNome().trim();

        if (!nome.isEmpty()
                && !nome.equalsIgnoreCase(existente.get().getNome())
                && categoriaRepository.existsByNomeIgnoreCase(nome)) {
            result.rejectValue("nome", "duplicado", "Já existe uma categoria com esse nome.");
        }

        if (result.hasErrors()) {
            categoria.setId(id);
            model.addAttribute("naturezas", Natureza.values());
            model.addAttribute("editando", true);

            return "categorias/form";
        }

        Categoria atualizada = existente.get();
        atualizada.setNome(nome);
        atualizada.setOrdem(categoria.getOrdem());
        atualizada.setNatureza(categoria.getNatureza());
        atualizada.setAtivo(categoria.isAtivo());

        categoriaRepository.save(atualizada);

        attr.addFlashAttribute(
                "mensagem",
                "Categoria '" + nome + "' atualizada com sucesso."
        );

        return "redirect:/admin/categorias";
    }

    @PostMapping("/correntistas/{id}/bloqueio")
    public String alternarBloqueio(
            @PathVariable Integer id,
            HttpSession session,
            RedirectAttributes attr) {

        Correntista admin = (Correntista) session.getAttribute("correntistaLogado");

        Optional<Correntista> opt = correntistaRepository.findById(id);

        if (opt.isEmpty()) {
            attr.addFlashAttribute("mensagem", "Correntista não encontrado.");
            return "redirect:/admin/painelAdmin";
        }

        Correntista c = opt.get();

        if (admin != null && c.getId().equals(admin.getId())) {
            attr.addFlashAttribute("mensagem", "Você não pode bloquear a si mesmo.");
            return "redirect:/admin/painelAdmin";
        }

        c.setBloqueado(!c.isBloqueado());
        correntistaRepository.save(c);

        attr.addFlashAttribute(
                "mensagem",
                "Correntista '" + c.getUsername() + "' "
                        + (c.isBloqueado() ? "bloqueado" : "desbloqueado")
                        + " com sucesso."
        );

        return "redirect:/admin/painelAdmin";
    }
}
