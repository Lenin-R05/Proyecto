package com.upec.proyecto.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;
import java.io.IOException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

@WebServlet(name = "AuditoriaServlet", urlPatterns = {"/auditoria"})
public class AuditoriaServlet extends HttpServlet {

    private DataSource getDataSource() throws NamingException {
        InitialContext ic = new InitialContext();
        for (String jndi : new String[]{"jdbc/proyectoe","java:comp/env/jdbc/proyectoDB"}) {
            try {
                Object o = ic.lookup(jndi);
                if (o instanceof DataSource) return (DataSource) o;
            } catch (Exception ignored) {}
        }
        throw new NamingException("No se encontró el DataSource JDBC.");
    }

    private String ctx(HttpServletRequest req, String path) {
        String base = req.getContextPath();
        return (base == null ? "" : base) + (path.startsWith("/") ? path : "/" + path);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession ses = req.getSession(false);
        if (ses == null || !"empleado".equals(ses.getAttribute("rol"))) {
            resp.sendRedirect(ctx(req, "login.jsp?error=sin_permiso"));
            return;
        }

        String desde = req.getParameter("desde");
        String hasta = req.getParameter("hasta");
        if (desde == null || desde.isBlank()) desde = "2025-01-01";
        if (hasta == null || hasta.isBlank()) hasta = java.time.LocalDate.now().toString();

        List<Map<String, Object>> auditoria = new ArrayList<>();

        String sql = """
            SELECT 
                c.id_carrito,
                cl.nombre AS cliente,
                c.fecha_compra,
                f.numero_factura,
                f.total_factura,
                COALESCE(SUM(d.cantidad * d.precio_unitario), 0) AS total_calculado_detalle,
                CASE 
                    WHEN f.total_factura = COALESCE(SUM(d.cantidad * d.precio_unitario), 0) 
                    THEN 'Coincide' ELSE 'Discrepancia' 
                END AS verificacion_total
            FROM carrito c
            JOIN cliente cl ON c.id_cliente = cl.id_cliente
            JOIN factura f ON c.id_carrito = f.id_carrito
            LEFT JOIN detalle d ON c.id_carrito = d.id_carrito
            WHERE c.estado = 'comprado'
              AND c.fecha_compra BETWEEN ? AND ?
            GROUP BY 
                c.id_carrito, cl.nombre, c.fecha_compra, f.numero_factura, f.total_factura
            ORDER BY c.fecha_compra DESC
            """;

        Connection cn = null;
        try {
            // OBTENER CONEXIÓN CON MANEJO DE NamingException
            DataSource ds;
            try {
                ds = getDataSource(); // Aquí puede lanzar NamingException
            } catch (NamingException e) {
                getServletContext().log("Error JNDI: No se encontró DataSource", e);
                req.setAttribute("error", "Error de configuración del servidor (JNDI)");
                req.getRequestDispatcher("/auditoria.jsp").forward(req, resp);
                return;
            }

            cn = ds.getConnection();
            try (PreparedStatement ps = cn.prepareStatement(sql)) {
                ps.setString(1, desde);
                ps.setString(2, hasta);

                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Map<String, Object> fila = new HashMap<>();
                        fila.put("id_carrito", rs.getInt("id_carrito"));
                        fila.put("cliente", rs.getString("cliente"));
                        fila.put("fecha_compra", rs.getDate("fecha_compra"));
                        fila.put("numero_factura", rs.getString("numero_factura"));
                        fila.put("total_factura", rs.getDouble("total_factura"));
                        fila.put("total_calculado_detalle", rs.getDouble("total_calculado_detalle"));
                        fila.put("verificacion_total", rs.getString("verificacion_total"));
                        auditoria.add(fila);
                    }
                }
            }

        } catch (SQLException e) {
            getServletContext().log("Error SQL en auditoría", e);
            req.setAttribute("error", "Error en base de datos: " + e.getMessage());

        } finally {
            if (cn != null) {
                try { cn.close(); } catch (SQLException ignored) {}
            }
        }

        req.setAttribute("auditoria", auditoria);
        req.setAttribute("desde", desde);
        req.setAttribute("hasta", hasta);
        req.getRequestDispatcher("/auditoria.jsp").forward(req, resp);
    }
}