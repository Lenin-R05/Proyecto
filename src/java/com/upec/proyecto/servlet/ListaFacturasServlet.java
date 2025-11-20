package com.upec.proyecto.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import javax.naming.InitialContext;
import javax.sql.DataSource;
import java.io.IOException;
import java.sql.*;
import java.util.*;

@WebServlet(name = "ListaFacturasServlet", urlPatterns = {"/ListaFacturasServlet"})
public class ListaFacturasServlet extends HttpServlet {

    private static final String JNDI = "jdbc/proyectoe";
    private static final String SCHEMA = "proyectoe";

    private DataSource ds() throws Exception {
        return (DataSource) new InitialContext().lookup(JNDI);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        List<Map<String, Object>> facturas = new ArrayList<>();

        try (Connection conn = ds().getConnection()) {
            String sql = "SELECT f.id_factura, f.numero_factura, f.fecha_factura, f.total_factura, "
                    + "p.metodo_pago, p.estado_pago "
                    + "FROM " + SCHEMA + ".factura f "
                    + "LEFT JOIN " + SCHEMA + ".carrito c ON c.id_carrito = f.id_carrito "
                    + "LEFT JOIN " + SCHEMA + ".pago p ON p.id_carrito = c.id_carrito "
                    + "ORDER BY f.fecha_factura DESC";

            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {

                while (rs.next()) {
                    Map<String, Object> factura = new HashMap<>();
                    factura.put("id_factura", rs.getInt("id_factura"));
                    factura.put("numero_factura", rs.getString("numero_factura"));
                    factura.put("fecha_factura", rs.getDate("fecha_factura"));
                    factura.put("total_factura", rs.getBigDecimal("total_factura"));
                    factura.put("metodo_pago", rs.getString("metodo_pago"));
                    factura.put("estado_pago", rs.getString("estado_pago"));
                    facturas.add(factura);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "Error al cargar las facturas: " + e.getMessage());
        }

        request.setAttribute("facturas", facturas);
        request.getRequestDispatcher("/lista-facturas.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");
        String idFacturaStr = request.getParameter("idFactura");

        if ("anular".equals(action) && idFacturaStr != null) {
            try {
                int idFactura = Integer.parseInt(idFacturaStr);
                anularFactura(idFactura);
                response.sendRedirect("ListaFacturasServlet?success=anulada");
            } catch (Exception e) {
                e.printStackTrace();
                response.sendRedirect("ListaFacturasServlet?error=anular");
            }
        } else {
            doGet(request, response);
        }
    }

    private void anularFactura(int idFactura) throws Exception {
        try (Connection conn = ds().getConnection()) {
            String sql = "UPDATE " + SCHEMA + ".pago p "
                    + "JOIN " + SCHEMA + ".carrito c ON c.id_carrito = p.id_carrito "
                    + "JOIN " + SCHEMA + ".factura f ON f.id_carrito = c.id_carrito "
                    + "SET p.estado_pago = 'ANULADA' "
                    + "WHERE f.id_factura = ?";

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, idFactura);
                ps.executeUpdate();
            }
        }
    }
}