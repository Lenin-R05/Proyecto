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

@WebServlet(name = "ProveedorProductoServlet", urlPatterns = {"/ProveedorProductoServlet"})
public class ProveedorProductoServlet extends HttpServlet {

    // ajusta si fuera necesario
    private static final String SCHEMA = "proyectoe";

    private DataSource getDataSource() throws NamingException {
        InitialContext ic = new InitialContext();
        for (String jndi : new String[]{"jdbc/proyectoe", "java:comp/env/jdbc/proyectoDB"}) {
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

    // ======= MODELOS sencillos (con GETTERS para EL/JSP) =======
    public static class PppRow {
        private int idProdProv;
        private int idProducto;
        private String producto;
        private int idBodega;
        private String bodega;
        private double precioCompra;
        private int tiempoEntrega;
        private Date fechaRegistro;
        private String estado;

        public int getIdProdProv() { return idProdProv; }
        public int getIdProducto() { return idProducto; }
        public String getProducto() { return producto; }
        public int getIdBodega() { return idBodega; }
        public String getBodega() { return bodega; }
        public double getPrecioCompra() { return precioCompra; }
        public int getTiempoEntrega() { return tiempoEntrega; }
        public Date getFechaRegistro() { return fechaRegistro; }
        public String getEstado() { return estado; }
    }

    public static class Opcion {
        private final int id;
        private final String nombre;
        public Opcion(int id, String nombre) { this.id = id; this.nombre = nombre; }
        public int getId() { return id; }          // <-- usados en JSP: ${p.id}
        public String getNombre() { return nombre; } // <-- ${p.nombre}
    }
    // ==========================================================

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        // Solo proveedores
        HttpSession ses = req.getSession(false);
        if (ses == null || !"proveedor".equals(ses.getAttribute("rol"))) {
            resp.sendRedirect(ctx(req, "login.jsp?error=permisos"));
            return;
        }
        int proveedorId = (int) ses.getAttribute("usuarioId");

        try (Connection cn = getDataSource().getConnection()) {
            try (Statement st = cn.createStatement()) { st.execute("USE " + SCHEMA); }

            // Listado propio del proveedor
            List<PppRow> items = new ArrayList<>();
            String sql = """
                SELECT ppp.id_prod_prov,
                       ppp.id_producto, pr.nombre AS producto,
                       ppp.id_bodega,  b.nombre  AS bodega,
                       ppp.precio_compra, ppp.tiempo_entrega_estimado,
                       ppp.fecha_registro, ppp.estado_prod_prov
                  FROM producto_por_proveedor ppp
                  JOIN producto pr ON pr.id_producto = ppp.id_producto
                  JOIN bodega  b  ON b.id_bodega  = ppp.id_bodega
                 WHERE ppp.id_proveedor = ?
                 ORDER BY ppp.id_prod_prov DESC
            """;
            try (PreparedStatement ps = cn.prepareStatement(sql)) {
                ps.setInt(1, proveedorId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        PppRow r = new PppRow();
                        // set por campos privados
                        r.idProdProv    = rs.getInt("id_prod_prov");
                        r.idProducto    = rs.getInt("id_producto");
                        r.producto      = rs.getString("producto");
                        r.idBodega      = rs.getInt("id_bodega");
                        r.bodega        = rs.getString("bodega");
                        r.precioCompra  = rs.getDouble("precio_compra");
                        r.tiempoEntrega = rs.getInt("tiempo_entrega_estimado");
                        r.fechaRegistro = rs.getDate("fecha_registro");
                        r.estado        = rs.getString("estado_prod_prov");
                        items.add(r);
                    }
                }
            }

            // combos: productos y bodegas
            List<Opcion> productos = new ArrayList<>();
            try (PreparedStatement ps = cn.prepareStatement(
                    "SELECT id_producto, nombre FROM producto ORDER BY nombre")) {
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) productos.add(new Opcion(rs.getInt(1), rs.getString(2)));
                }
            }
            List<Opcion> bodegas = new ArrayList<>();
            try (PreparedStatement ps = cn.prepareStatement(
                    "SELECT id_bodega, nombre FROM bodega ORDER BY nombre")) {
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) bodegas.add(new Opcion(rs.getInt(1), rs.getString(2)));
                }
            }

            req.setAttribute("items", items);
            req.setAttribute("productos", productos);
            req.setAttribute("bodegas", bodegas);
            req.getRequestDispatcher("/proveedor-productos.jsp").forward(req, resp);

        } catch (Exception e) {
            e.printStackTrace();
            resp.sendRedirect(ctx(req, "login.jsp?error=excepcion"));
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession ses = req.getSession(false);
        if (ses == null || !"proveedor".equals(ses.getAttribute("rol"))) {
            resp.sendRedirect(ctx(req, "login.jsp?error=permisos"));
            return;
        }
        int proveedorId = (int) ses.getAttribute("usuarioId");

        String accion = req.getParameter("accion");
        if (accion == null) accion = "crear";

        try (Connection cn = getDataSource().getConnection()) {
            try (Statement st = cn.createStatement()) { st.execute("USE " + SCHEMA); }

            if ("crear".equals(accion)) {
                int idProducto = Integer.parseInt(req.getParameter("id_producto"));
                int idBodega   = Integer.parseInt(req.getParameter("id_bodega"));
                double precio  = Double.parseDouble(req.getParameter("precio_compra"));
                int dias       = Integer.parseInt(req.getParameter("tiempo_entrega"));
                String estado  = req.getParameter("estado"); // p.ej. 'activo'/'inactivo'

                String sql = """
                    INSERT INTO producto_por_proveedor
                      (id_producto, id_proveedor, id_bodega, precio_compra,
                       tiempo_entrega_estimado, fecha_registro, estado_prod_prov)
                    VALUES (?,?,?,?,?, CURDATE(), ?)
                """;
                try (PreparedStatement ps = cn.prepareStatement(sql)) {
                    ps.setInt(1, idProducto);
                    ps.setInt(2, proveedorId);
                    ps.setInt(3, idBodega);
                    ps.setDouble(4, precio);
                    ps.setInt(5, dias);
                    ps.setString(6, estado);
                    ps.executeUpdate();
                }
                resp.sendRedirect(ctx(req, "ProveedorProductoServlet?msg=creado"));
                return;
            }

            if ("eliminar".equals(accion)) {
                int id = Integer.parseInt(req.getParameter("id_prod_prov"));
                try (PreparedStatement ps = cn.prepareStatement(
                        "DELETE FROM producto_por_proveedor WHERE id_prod_prov = ? AND id_proveedor = ?")) {
                    ps.setInt(1, id);
                    ps.setInt(2, proveedorId);
                    ps.executeUpdate();
                }
                resp.sendRedirect(ctx(req, "ProveedorProductoServlet?msg=eliminado"));
                return;
            }

            // Si acción desconocida
            resp.sendRedirect(ctx(req, "ProveedorProductoServlet?error=accion"));

        } catch (Exception e) {
            e.printStackTrace();
            resp.sendRedirect(ctx(req, "ProveedorProductoServlet?error=excepcion"));
        }
    }
}
