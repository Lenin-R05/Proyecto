package com.upec.proyecto.servlet;

import com.upec.proyecto.model.BalanceGeneral;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet(name = "BalanceGeneralServlet", urlPatterns = {"/balance-general", "/BalanceGeneralServlet"})
public class BalanceGeneralServlet extends HttpServlet {

    private EntityManagerFactory emf;

    @Override
    public void init() {
        emf = Persistence.createEntityManagerFactory("ProyectoPU");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        EntityManager em = emf.createEntityManager();
        BalanceGeneral balance = new BalanceGeneral();

        try {
            // ---- ACTIVOS ----
            Double totalInventario   = em.createQuery(
                    "SELECT COALESCE(SUM(i.cantidad * i.idProducto.precioUnitario), 0.0) FROM Inventario i",
                    Double.class).getSingleResult();
            Double totalCtasCobrar   = em.createQuery(
                    "SELECT COALESCE(SUM(c.monto), 0.0) FROM CuentasPorCobrar c",
                    Double.class).getSingleResult();

            balance.setTotalInventario(totalInventario);
            balance.setTotalCuentasCobrar(totalCtasCobrar);
            balance.setTotalActivo(totalInventario + totalCtasCobrar);

            // ---- PASIVOS ----
            Double totalCtasPagar    = em.createQuery(
                    "SELECT COALESCE(SUM(p.monto), 0.0) FROM CuentasPorPagar p",
                    Double.class).getSingleResult();
            balance.setTotalCuentasPagar(totalCtasPagar);
            balance.setTotalPasivo(totalCtasPagar);

            // ---- PATRIMONIO (Utilidad) ----
            Double totalIngresos     = em.createQuery(
                    "SELECT COALESCE(SUM(f.totalFactura), 0.0) FROM Factura f",
                    Double.class).getSingleResult();
            Double totalEgresos      = em.createQuery(
                    "SELECT COALESCE(SUM(e.monto), 0.0) FROM Egresos e",
                    Double.class).getSingleResult();

            balance.setTotalIngresos(totalIngresos);
            balance.setTotalEgresos(totalEgresos);
            balance.setTotalPatrimonio(totalIngresos - totalEgresos);

            request.setAttribute("balance", balance);
            request.getRequestDispatcher("/balance-general.jsp").forward(request, response);

        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "Error al generar balance: " + e.getMessage());
            request.getRequestDispatcher("/balance-general.jsp").forward(request, response);
        } finally {
            em.close();
        }
    }

    @Override
    public void destroy() {
        if (emf != null) emf.close();
    }
}
