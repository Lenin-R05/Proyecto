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

@WebServlet(name="EmpleadoMovimientosServlet", urlPatterns={"/EmpleadoMovimientosServlet"})
public class EmpleadoMovimientosServlet extends HttpServlet {

    private static final String SCHEMA = "proyectoe";

    private DataSource getDataSource() throws NamingException {
        InitialContext ic = new InitialContext();
        for (String jndi : new String[]{"jdbc/proyectoe","java:comp/env/jdbc/proyectoDB"}) {
            try { Object o = ic.lookup(jndi); if (o instanceof DataSource) return (DataSource) o; } catch(Exception ignored){}
        }
        throw new NamingException("No se encontró el DataSource JDBC.");
    }

    private String ctx(HttpServletRequest req, String path) {
        String base = req.getContextPath();
        return (base == null ? "" : base) + (path.startsWith("/") ? path : "/" + path);
    }

    // ======= DTOs con getters para EL =======
    public static class InvRow {
        private int idInventario, idBodega;
        private String bodega, producto;
        private int cantidad, min, max;
        public int getIdInventario(){return idInventario;}
        public int getIdBodega(){return idBodega;}
        public String getBodega(){return bodega;}
        public String getProducto(){return producto;}
        public int getCantidad(){return cantidad;}
        public int getMin(){return min;}
        public int getMax(){return max;}
    }
    public static class MovRow {
        private int id, cantidad;
        private String producto, bodega, observacion;
        private Date fecha;
        public int getId(){return id;}
        public int getCantidad(){return cantidad;}
        public String getProducto(){return producto;}
        public String getBodega(){return bodega;}
        public String getObservacion(){return observacion;}
        public Date getFecha(){return fecha;}
    }
    // ========================================

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession ses = req.getSession(false);
        if (ses == null || !"empleado".equals(ses.getAttribute("rol"))) {
            resp.sendRedirect(ctx(req,"login.jsp?error=permisos"));
            return;
        }
        int empleadoId = (int) ses.getAttribute("usuarioId");

        try (Connection cn = getDataSource().getConnection()) {
            try (Statement st = cn.createStatement()) { st.execute("USE " + SCHEMA); }

            // Inventario (join producto + bodega)
            List<InvRow> inventario = new ArrayList<>();
            String invSql = """
                SELECT i.id_inventario, i.id_bodega, b.nombre AS bodega,
                       p.nombre AS producto, i.cantidad_disponible,
                       i.stock_minimo, i.stock_maximo
                  FROM inventario i
                  JOIN bodega  b ON b.id_bodega  = i.id_bodega
                  JOIN producto p ON p.id_producto = i.id_producto
                 ORDER BY b.nombre, producto
              """;

            // Nota: si tu relación de inventario->producto es distinta, ajusta la subconsulta.
            try (PreparedStatement ps = cn.prepareStatement(invSql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    InvRow r = new InvRow();
                    r.idInventario = rs.getInt("id_inventario");
                    r.idBodega     = rs.getInt("id_bodega");
                    r.bodega       = rs.getString("bodega");
                    r.producto     = rs.getString("producto");
                    r.cantidad     = rs.getInt("cantidad_disponible");
                    r.min          = rs.getInt("stock_minimo");
                    r.max          = rs.getInt("stock_maximo");
                    inventario.add(r);
                }
            }

            // Últimos ingresos
            List<MovRow> ingresos = new ArrayList<>();
            String inSql = """
                SELECT i.id_ingreso, i.cantidad, i.fecha_ingreso, i.observacion,
                       inv.id_inventario, b.nombre AS bodega,
                       p.nombre AS producto
                  FROM ingresos i
                  JOIN inventario inv ON inv.id_inventario = i.id_inventario
                  JOIN bodega b       ON b.id_bodega       = inv.id_bodega
                  JOIN producto p     ON p.id_producto     = inv.id_producto
                 ORDER BY i.id_ingreso DESC
                 LIMIT 10
              """;

            try (PreparedStatement ps = cn.prepareStatement(inSql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    MovRow m = new MovRow();
                    m.id         = rs.getInt("id_ingreso");
                    m.cantidad   = rs.getInt("cantidad");
                    m.fecha      = rs.getDate("fecha_ingreso");
                    m.observacion= rs.getString("observacion");
                    m.bodega     = rs.getString("bodega");
                    m.producto   = rs.getString("producto");
                    ingresos.add(m);
                }
            }

            // Últimos egresos
            List<MovRow> egresos = new ArrayList<>();
            String egSql = """
                SELECT e.id_egreso, e.cantidad, e.fecha_egreso, e.observacion,
                       inv.id_inventario, b.nombre AS bodega,
                       p.nombre AS producto
                  FROM egresos e
                  JOIN inventario inv ON inv.id_inventario = e.id_inventario
                  JOIN bodega b       ON b.id_bodega       = inv.id_bodega
                  JOIN producto p     ON p.id_producto     = inv.id_producto
                 ORDER BY e.id_egreso DESC
                 LIMIT 10
              """;

            try (PreparedStatement ps = cn.prepareStatement(egSql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    MovRow m = new MovRow();
                    m.id         = rs.getInt("id_egreso");
                    m.cantidad   = rs.getInt("cantidad");
                    m.fecha      = rs.getDate("fecha_egreso");
                    m.observacion= rs.getString("observacion");
                    m.bodega     = rs.getString("bodega");
                    m.producto   = rs.getString("producto");
                    egresos.add(m);
                }
            }

            req.setAttribute("inventario", inventario);
            req.setAttribute("ingresos", ingresos);
            req.setAttribute("egresos", egresos);
            req.getRequestDispatcher("/empleado.jsp").forward(req, resp);

        } catch (Exception e) {
            e.printStackTrace();
            resp.sendRedirect(ctx(req,"login.jsp?error=excepcion"));
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession ses = req.getSession(false);
        if (ses == null || !"empleado".equals(ses.getAttribute("rol"))) {
            resp.sendRedirect(ctx(req,"login.jsp?error=permisos"));
            return;
        }
        int empleadoId = (int) ses.getAttribute("usuarioId");

        String accion = req.getParameter("accion");
        if (accion == null) accion = "ingreso";

        try (Connection cn = getDataSource().getConnection()) {
            try (Statement st = cn.createStatement()) { st.execute("USE " + SCHEMA); }
            cn.setAutoCommit(false);

            int idInventario = Integer.parseInt(req.getParameter("id_inventario"));
            int cantidad     = Integer.parseInt(req.getParameter("cantidad"));
            String obs       = req.getParameter("observacion");

            if ("ingreso".equals(accion)) {
                try (PreparedStatement ps = cn.prepareStatement(
                        "INSERT INTO ingresos (id_inventario, cantidad, fecha_ingreso, id_empleado, observacion) VALUES (?,?,CURDATE(),?,?)")) {
                    ps.setInt(1, idInventario);
                    ps.setInt(2, cantidad);
                    ps.setInt(3, empleadoId);
                    ps.setString(4, obs);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = cn.prepareStatement(
                        "UPDATE inventario SET cantidad_disponible = cantidad_disponible + ?, fecha_actualizacion = CURDATE() WHERE id_inventario = ?")) {
                    ps.setInt(1, cantidad);
                    ps.setInt(2, idInventario);
                    ps.executeUpdate();
                }
                cn.commit();
                resp.sendRedirect(ctx(req,"EmpleadoMovimientosServlet?msg=ingreso_ok"));
                return;
            }

            if ("egreso".equals(accion)) {
                // validar stock
                int stockActual = 0;
                try (PreparedStatement ps = cn.prepareStatement(
                        "SELECT cantidad_disponible FROM inventario WHERE id_inventario = ? FOR UPDATE")) {
                    ps.setInt(1, idInventario);
                    try (ResultSet rs = ps.executeQuery()) { if (rs.next()) stockActual = rs.getInt(1); }
                }
                if (cantidad > stockActual) {
                    cn.rollback();
                    resp.sendRedirect(ctx(req,"EmpleadoMovimientosServlet?error=stock_insuficiente"));
                    return;
                }

                try (PreparedStatement ps = cn.prepareStatement(
                        "INSERT INTO egresos (id_inventario, cantidad, fecha_egreso, id_empleado, observacion) VALUES (?,?,CURDATE(),?,?)")) {
                    ps.setInt(1, idInventario);
                    ps.setInt(2, cantidad);
                    ps.setInt(3, empleadoId);
                    ps.setString(4, obs);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = cn.prepareStatement(
                        "UPDATE inventario SET cantidad_disponible = cantidad_disponible - ?, fecha_actualizacion = CURDATE() WHERE id_inventario = ?")) {
                    ps.setInt(1, cantidad);
                    ps.setInt(2, idInventario);
                    ps.executeUpdate();
                }
                cn.commit();
                resp.sendRedirect(ctx(req,"EmpleadoMovimientosServlet?msg=egreso_ok"));
                return;
            }

            cn.rollback();
            resp.sendRedirect(ctx(req,"EmpleadoMovimientosServlet?error=accion"));

        } catch (Exception e) {
            e.printStackTrace();
            resp.sendRedirect(ctx(req,"EmpleadoMovimientosServlet?error=excepcion"));
        }
    }
}
