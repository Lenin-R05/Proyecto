package com.upec.proyecto.servlet;

import com.upec.proyecto.model.Inventario; // Asegúrate que este sea el modelo correcto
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

@WebServlet(name = "InventarioContableServlet", urlPatterns = {"/InventarioContableServlet"})
public class InventarioContableServlet extends HttpServlet {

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
            // 1. Cargar la lista de inventario
            TypedQuery<Inventario> query = em.createQuery("SELECT i FROM Inventario i", Inventario.class);
            List<Inventario> listaInventario = query.getResultList();
            
            // 2. Calcular el valor total (asumiendo relación con Producto y precioUnitario)
            // Asumiendo que Inventario 'i' tiene relación 'idProducto' con 'precioUnitario'
            // Y que precioUnitario y cantidad son BigDecimal
            String jpqlValor = "SELECT COALESCE(SUM(i.cantidad * i.idProducto.precioUnitario), 0) FROM Inventario i";
            TypedQuery<BigDecimal> totalQuery = em.createQuery(jpqlValor, BigDecimal.class);
            BigDecimal totalValorInventario = totalQuery.getSingleResult();
            
            // 3. Poner los datos en el request
            request.setAttribute("listaInventario", listaInventario);
            request.setAttribute("totalValorInventario", totalValorInventario);
            // --- FIN LÓGICA AÑADIDA ---

            request.getRequestDispatcher("/inventario.jsp").forward(request, response);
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
}