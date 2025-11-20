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

@WebServlet(name = "LibroMayorServlet", urlPatterns = {"/LibroMayorServlet"})
public class LibroMayorServlet extends HttpServlet {

    private EntityManagerFactory emf;

    @Override
    public void init() throws ServletException {
        emf = Persistence.createEntityManagerFactory("ProyectoPU");
        // TODO: Inicializar (ej: new CuentasContablesJpaController(emf))
    }
    
    // --- Helper de Sesión ---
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
    // --- Fin Helper ---

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        if (!requireLogin(request, response)) return;

        try {
            // TODO: Cargar la lista de CuentasContables para el <select>
            // List<CuentasContables> cuentas = ...
            // request.setAttribute("listaCuentas", cuentas);
            
            // TODO: Si se selecciona una cuenta, cargar sus movimientos
            // String idCuenta = request.getParameter("id_cuenta");
            // if (idCuenta != null) { ... }

            request.getRequestDispatcher("/libro-mayor.jsp").forward(request, response);
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "Error: " + e.getMessage());
            request.getRequestDispatcher("/error.jsp").forward(request, response);
        }
    }
    
    @Override
    public void destroy() {
        if (emf != null) emf.close();
    }
}