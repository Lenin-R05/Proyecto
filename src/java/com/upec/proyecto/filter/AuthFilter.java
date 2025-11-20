package com.upec.proyecto.filter;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

@WebFilter(urlPatterns = {
        "/miconta", "/panel-contable",
        "/estados-financieros", "/balance-general",
        "/auditoria",
        "/libro-diario", "/libro-mayor",
        "/ingresos-contables", "/egresos-contables",
        "/cuentas-cobrar", "/cuentas-pagar",
        "/inventario-contable", "/reportes-contables"
})
public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest r = (HttpServletRequest) req;
        HttpServletResponse p = (HttpServletResponse) res;
        HttpSession s = r.getSession(false);

        boolean logged = (s != null && s.getAttribute("cliente") != null);
        if (!logged) {
            p.sendRedirect(r.getContextPath() + "/login.jsp");
            return;
        }
        chain.doFilter(req, res);
    }
}
