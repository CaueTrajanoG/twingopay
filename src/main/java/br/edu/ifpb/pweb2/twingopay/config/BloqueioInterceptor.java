package br.edu.ifpb.pweb2.twingopay.config;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import br.edu.ifpb.pweb2.twingopay.model.Correntista;
import br.edu.ifpb.pweb2.twingopay.repository.CorrentistaRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@Component
public class BloqueioInterceptor implements HandlerInterceptor {

    private final CorrentistaRepository repo;

    public BloqueioInterceptor(CorrentistaRepository repo) {
        this.repo = repo;
    }

    @Override
    public boolean preHandle(HttpServletRequest req, HttpServletResponse res, Object handler) throws Exception {
        HttpSession session = req.getSession(false);
        if (session == null)
            return true;

        Correntista logado = (Correntista) session.getAttribute("correntistaLogado");
        if (logado == null)
            return true;

        boolean bloqueado = repo.findById(logado.getId()).map(Correntista::isBloqueado).orElse(true);
        if (bloqueado) {
            session.invalidate();
            SecurityContextHolder.clearContext();
            res.sendRedirect(req.getContextPath() + "/login?bloqueado");
            return false;
        }
        return true;
    }
}