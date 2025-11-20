package com.upec.proyecto.servlet;

import com.upec.proyecto.model.CuentasPorCobrar; // Asegúrate que este sea el modelo correcto
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import jakarta.persistence.TypedQuery;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

@WebServlet(name = "CuentasPorCobrarServlet", urlPatterns = {"/CuentasPorCobrarServlet"})
public class CuentasPorCobrarServlet extends HttpServlet {

    private EntityManagerFactory emf;

    @Override
    public void init() throws ServletException {
        emf = Persistence.createEntityManagerFactory("ProyectoPU");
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
        
        EntityManager em = emf.createEntityManager();
        try {
            // --- LÓGICA AÑADIDA ---
            // 1. Cargar la lista de CuentasPorCobrar (asumiendo que tienes un modelo CuentasPorCobrar)
            TypedQuery<CuentasPorCobrar> query = em.createQuery("SELECT c FROM CuentasPorCobrar c", CuentasPorCobrar.class);
            List<CuentasPorCobrar> listaCxc = query.getResultList();
            
            // 2. Calcular el total (asumiendo que el campo se llama 'monto' y es BigDecimal)
            TypedQuery<BigDecimal> totalQuery = em.createQuery("SELECT COALESCE(SUM(c.monto), 0) FROM CuentasPorCobrar c", BigDecimal.class);
            BigDecimal totalCxc = totalQuery.getSingleResult();
            
            // 3. Poner los datos en el request
            request.setAttribute("listaCxc", listaCxc);
            request.setAttribute("totalCxc", totalCxc);
            // --- FIN LÓGICA AÑADIDA ---

            request.getRequestDispatcher("/cuentas-por-cobrar.jsp").forward(request, response);
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "Error: " + e.getMessage());
            request.getRequestDispatcher("/error.jsp").forward(request, response);
        } finally {
            em.close();
        }
    }
    
    @Override
    public void destroy() {
        if (emf != null) emf.close();
    }

    private static class CuentasPorCobrar {

        public CuentasPorCobrar() {
        }
    }
}