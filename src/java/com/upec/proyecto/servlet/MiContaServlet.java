package com.upec.proyecto.servlet;

import com.upec.proyecto.controllers.TransaccionesContablesJpaController;
import com.upec.proyecto.model.TransaccionesContables;
import com.upec.proyecto.service.AnalisisFinancieroService;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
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
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * Dashboard contable (Mi Conta).
 */
@WebServlet(name = "MiContaServlet", urlPatterns = {"/miconta", "/MiContaServlet"})
public class MiContaServlet extends HttpServlet {

    private EntityManagerFactory emf;
    private AnalisisFinancieroService analisisService;
    private TransaccionesContablesJpaController transaccionesController;

    @Override
    public void init() throws ServletException {
        try {
            emf = Persistence.createEntityManagerFactory("ProyectoPU");
            analisisService = new AnalisisFinancieroService(emf);
            transaccionesController = new TransaccionesContablesJpaController(emf);
        } catch (Exception e) {
            throw new ServletException("Error al inicializar MiContaServlet", e);
        }
    }

    private String ctx(HttpServletRequest req, String path) {
        String base = req.getContextPath();
        return (base == null ? "" : base) + (path.startsWith("/") ? path : "/" + path);
    }

    /** Requiere sesión: permite empleado o admin. */
    private boolean requireLogin(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession ses = request.getSession(false);
        String correo = (ses == null) ? null : (String) ses.getAttribute("usuarioCorreo");
        String tipo   = (ses == null) ? null : (String) ses.getAttribute("usuarioTipo");
        if (correo != null && !correo.isBlank() && (tipo == null || "empleado".equals(tipo) || "admin".equalsIgnoreCase(tipo))) {
            return true;
        }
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
            // Rango del mes actual
            Calendar cal = Calendar.getInstance();
            cal.set(Calendar.DAY_OF_MONTH, 1);
            cal.set(Calendar.HOUR_OF_DAY, 0);
            cal.set(Calendar.MINUTE, 0);
            cal.set(Calendar.SECOND, 0);
            cal.set(Calendar.MILLISECOND, 0);
            Date fechaInicioMes = cal.getTime();
            cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH));
            cal.set(Calendar.HOUR_OF_DAY, 23);
            cal.set(Calendar.MINUTE, 59);
            cal.set(Calendar.SECOND, 59);
            Date fechaFinMes = cal.getTime();

            Map<String, Object> kpis = null;
            BigDecimal ingresosMes = BigDecimal.ZERO;
            BigDecimal gastosMes   = BigDecimal.ZERO;
            BigDecimal utilidadMes = BigDecimal.ZERO;
            try {
                kpis = analisisService.calcularRatiosFinancieros(fechaFinMes);
                ingresosMes = analisisService.calcularVentasPeriodo(fechaInicioMes, fechaFinMes);
                gastosMes   = analisisService.calcularCostosYGastosPeriodo(fechaInicioMes, fechaFinMes);
                utilidadMes = ingresosMes.subtract(gastosMes);
            } catch (Exception ex) {
                System.err.println("KPIs MiConta: " + ex.getMessage());
            }

            List<TransaccionesContables> transaccionesRecientes = null;
            try {
                transaccionesRecientes = transaccionesController.findTransaccionesContablesEntities(5, 0);
            } catch (Exception ex) {
                System.err.println("Transacciones recientes: " + ex.getMessage());
            }

            request.setAttribute("kpis", kpis);
            request.setAttribute("ingresosMes", ingresosMes);
            request.setAttribute("gastosMes", gastosMes);
            request.setAttribute("utilidadMes", utilidadMes);
            request.setAttribute("transaccionesRecientes", transaccionesRecientes);
            request.setAttribute("fechaInicio", fechaInicioMes);
            request.setAttribute("fechaFin", fechaFinMes);

            request.getRequestDispatcher("/miconta.jsp").forward(request, response);

        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "Error al cargar el dashboard: " + e.getMessage());
            request.getRequestDispatcher("/miconta.jsp").forward(request, response);
        }
    }

    @Override
    public void destroy() {
        if (emf != null && emf.isOpen()) emf.close();
    }
}
