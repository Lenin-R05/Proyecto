package com.upec.proyecto.servlet;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;

@WebServlet(name = "EstadisticasServlet", urlPatterns = {"/EstadisticasServlet"})
public class EstadisticasServlet extends HttpServlet {
    
    private EntityManagerFactory emf;
    
    @Override
    public void init() throws ServletException {
        emf = Persistence.createEntityManagerFactory("ProyectoPU");
    }
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        
        EntityManager em = emf.createEntityManager();
        PrintWriter out = response.getWriter();
        
        try {
            // Total Ingresos (suma de todas las facturas)
            String jpqlIngresos = "SELECT COALESCE(SUM(f.totalFactura), 0) FROM Factura f";
            BigDecimal totalIngresos = em.createQuery(jpqlIngresos, BigDecimal.class)
                    .getSingleResult();
            
            // Total Egresos (calcula desde transacciones o suma de compras)
            String jpqlEgresos = "SELECT COALESCE(SUM(t.monto), 0) FROM TransaccionesContables t " +
                    "WHERE t.idCuentaDebe.tipoCuenta IN ('gasto', 'costo')";
            BigDecimal totalEgresos;
            try {
                totalEgresos = em.createQuery(jpqlEgresos, BigDecimal.class).getSingleResult();
            } catch (Exception e) {
                totalEgresos = BigDecimal.ZERO;
            }
            
            // Balance = Ingresos - Egresos
            BigDecimal balance = totalIngresos.subtract(totalEgresos);
            
            // Total de facturas
            String jpqlFacturas = "SELECT COUNT(f) FROM Factura f";
            Long totalFacturas = em.createQuery(jpqlFacturas, Long.class).getSingleResult();
            
            // Construir JSON
            String json = String.format(
                "{\"ingresos\": %.2f, \"egresos\": %.2f, \"balance\": %.2f, \"facturas\": %d}",
                totalIngresos.doubleValue(),
                totalEgresos.doubleValue(),
                balance.doubleValue(),
                totalFacturas
            );
            
            out.print(json);
            
        } catch (Exception e) {
            e.printStackTrace();
            out.print("{\"error\": \"" + e.getMessage() + "\"}");
        } finally {
            em.close();
            out.flush();
        }
    }
    
    @Override
    public void destroy() {
        if (emf != null) {
            emf.close();
        }
    }
}