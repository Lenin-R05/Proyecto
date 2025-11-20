package com.upec.proyecto.servlet;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@WebServlet(name = "PanelContableServlet", urlPatterns = {"/panel-contable", "/PanelContableServlet"})
public class PanelContableServlet extends HttpServlet {

    private EntityManagerFactory emf;

    @Override
    public void init() throws ServletException {
        emf = Persistence.createEntityManagerFactory("ProyectoPU");
        // Aquí puedes inicializar tus JPA Controllers si los necesitas
    }

    private String ctx(HttpServletRequest req, String path) {
        String base = req.getContextPath();
        return (base == null ? "" : base) + (path.startsWith("/") ? path : "/" + path);
    }

    private boolean requireLogin(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession ses = request.getSession(false);
        String correo = (ses == null) ? null : (String) ses.getAttribute("usuarioCorreo");
        if (correo != null && !correo.isBlank()) return true;
        String destino = request.getRequestURI() + (request.getQueryString() == null ? "" : "?" + request.getQueryString());
        String next = URLEncoder.encode(destino, StandardCharsets.UTF_8);
        response.sendRedirect(ctx(request, "login.jsp?next=" + next));
        return false;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (!requireLogin(request, response)) return;

        try {
            // Si luego quieres, carga el plan de cuentas y lo pones como atributo
            request.getRequestDispatcher("/panel-contable.jsp").forward(request, response);
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "Error: " + e.getMessage());
            request.getRequestDispatcher("/panel-contable.jsp").forward(request, response);
        }
    }

    @Override
    public void destroy() {
        if (emf != null) emf.close();
    }
}
