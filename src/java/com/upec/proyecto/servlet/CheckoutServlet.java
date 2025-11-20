package com.upec.proyecto.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import javax.naming.InitialContext;
import javax.sql.DataSource;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.*;

@WebServlet(name = "CheckoutServlet", urlPatterns = {"/CheckoutServlet"})
public class CheckoutServlet extends HttpServlet {

    private static final String JNDI = "jdbc/proyectoe";
    private static final String SCHEMA = "proyectoe";

    private DataSource ds() throws Exception {
        return (DataSource) new InitialContext().lookup(JNDI);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");

        if ("confirmar".equals(action)) {
            confirmarCompra(request, response);
        } else if ("guardarFactura".equals(action)) {
            guardarFactura(request, response);
        } else {
            response.sendRedirect("checkout.jsp");
        }
    }

    private void confirmarCompra(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> carrito = (List<Map<String, Object>>) session.getAttribute("carrito");

        if (carrito == null || carrito.isEmpty()) {
            response.sendRedirect("shop.jsp");
            return;
        }

        // Obtener datos del formulario
        String tipoEnvio = request.getParameter("tipoEnvio");
        String metodoPago = request.getParameter("metodoPago");
        String banco = request.getParameter("banco");
        String numeroReferencia = request.getParameter("numeroReferencia");
        String fechaTransferencia = request.getParameter("fechaTransferencia");

        // Calcular totales
        double subtotal = 0.0;
        for (Map<String, Object> item : carrito) {
            double precio = ((Number) item.get("precio")).doubleValue();
            int cantidad = ((Number) item.get("cantidad")).intValue();
            subtotal += precio * cantidad;
        }

        double iva = subtotal * 0.15; // 15% IVA
        double total = subtotal + iva;

        // Guardar en sesión para la factura
        Map<String, Object> datosCompra = new HashMap<>();
        datosCompra.put("subtotal", subtotal);
        datosCompra.put("iva", iva);
        datosCompra.put("total", total);
        datosCompra.put("tipoEnvio", tipoEnvio);
        datosCompra.put("metodoPago", metodoPago);
        datosCompra.put("banco", banco);
        datosCompra.put("numeroReferencia", numeroReferencia);
        datosCompra.put("fechaTransferencia", fechaTransferencia);

        session.setAttribute("datosCompra", datosCompra);

        // Redirigir a página de datos de factura
        response.sendRedirect("datos-factura.jsp");
    }

    private void guardarFactura(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();
        
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> carrito = (List<Map<String, Object>>) session.getAttribute("carrito");
        
        @SuppressWarnings("unchecked")
        Map<String, Object> datosCompra = (Map<String, Object>) session.getAttribute("datosCompra");

        if (carrito == null || datosCompra == null) {
            response.sendRedirect("shop.jsp");
            return;
        }

        // Obtener datos del cliente para la factura
        String nombreCliente = request.getParameter("nombreCliente");
        String cedulaCliente = request.getParameter("cedulaCliente");
        String direccionCliente = request.getParameter("direccionCliente");
        String telefonoCliente = request.getParameter("telefonoCliente");
        String emailCliente = request.getParameter("emailCliente");

        Connection conn = null;
        try {
            conn = ds().getConnection();
            conn.setAutoCommit(false);

            // 1. Obtener o crear cliente
            Integer idCliente = obtenerOCrearCliente(conn, nombreCliente, cedulaCliente, 
                direccionCliente, telefonoCliente, emailCliente);

            // 2. Crear carrito
            int idCarrito = crearCarrito(conn, idCliente, 
                (String) datosCompra.get("tipoEnvio"));

            // 3. Insertar detalles del carrito
            for (Map<String, Object> item : carrito) {
                int idProducto = ((Number) item.get("idProducto")).intValue();
                int cantidad = ((Number) item.get("cantidad")).intValue();
                double precio = ((Number) item.get("precio")).doubleValue();
                insertarDetalle(conn, idCarrito, idProducto, cantidad, precio);
            }

            // 4. Crear pago
            crearPago(conn, idCarrito, datosCompra);

            // 5. Generar factura
            String numeroFactura = generarNumeroFactura(conn);
            int idFactura = crearFactura(conn, idCarrito, numeroFactura, 
                (Double) datosCompra.get("total"));

            conn.commit();

            // Limpiar carrito
            session.removeAttribute("carrito");
            session.removeAttribute("datosCompra");

            // Redirigir a ver factura
            response.sendRedirect("FacturaServlet?idFactura=" + idFactura);

        } catch (Exception e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            e.printStackTrace();
            request.setAttribute("error", "Error al procesar la compra: " + e.getMessage());
            request.getRequestDispatcher("checkout.jsp").forward(request, response);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    private Integer obtenerOCrearCliente(Connection conn, String nombre, String cedula,
            String direccion, String telefono, String email) throws SQLException {

        // Buscar cliente por cédula
        String sqlBuscar = "SELECT id_cliente FROM " + SCHEMA + ".cliente WHERE cedula = ?";
        try (PreparedStatement ps = conn.prepareStatement(sqlBuscar)) {
            ps.setString(1, cedula);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id_cliente");
                }
            }
        }

        // Crear nuevo cliente
        String sqlInsertar = "INSERT INTO " + SCHEMA + ".cliente (nombre, cedula, direccion, telefono, email) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sqlInsertar, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, nombre);
            ps.setString(2, cedula);
            ps.setString(3, direccion);
            ps.setString(4, telefono);
            ps.setString(5, email);
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        throw new SQLException("No se pudo crear el cliente");
    }

    private int crearCarrito(Connection conn, Integer idCliente, String tipoEnvio) 
            throws SQLException {
        
        String sql = "INSERT INTO " + SCHEMA + ".carrito (id_cliente, fecha_creacion, tipo_envio) VALUES (?, NOW(), ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, idCliente);
            ps.setString(2, tipoEnvio);
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        throw new SQLException("No se pudo crear el carrito");
    }

    private void insertarDetalle(Connection conn, int idCarrito, int idProducto, 
            int cantidad, double precio) throws SQLException {
        
        String sql = "INSERT INTO " + SCHEMA + ".detalle (id_carrito, id_producto, cantidad, precio_unitario) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idCarrito);
            ps.setInt(2, idProducto);
            ps.setInt(3, cantidad);
            ps.setBigDecimal(4, new BigDecimal(precio));
            ps.executeUpdate();
        }
    }

    private void crearPago(Connection conn, int idCarrito, Map<String, Object> datosCompra) 
            throws SQLException {
        
        String sql = "INSERT INTO " + SCHEMA + ".pago (id_carrito, metodo_pago, estado_pago, total_pagado, fecha_pago) VALUES (?, ?, ?, ?, NOW())";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idCarrito);
            ps.setString(2, (String) datosCompra.get("metodoPago"));
            ps.setString(3, "PENDIENTE");
            ps.setBigDecimal(4, new BigDecimal((Double) datosCompra.get("total")));
            ps.executeUpdate();
        }
    }

    private String generarNumeroFactura(Connection conn) throws SQLException {
        String sql = "SELECT COALESCE(MAX(CAST(SUBSTRING(numero_factura, 2) AS UNSIGNED)), 0) + 1 AS siguiente FROM " + SCHEMA + ".factura";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                int numero = rs.getInt("siguiente");
                return String.format("F%08d", numero);
            }
        }
        return "F00000001";
    }

    private int crearFactura(Connection conn, int idCarrito, String numeroFactura, double total) 
            throws SQLException {
        
        String sql = "INSERT INTO " + SCHEMA + ".factura (id_carrito, numero_factura, fecha_factura, total_factura) VALUES (?, ?, NOW(), ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, idCarrito);
            ps.setString(2, numeroFactura);
            ps.setBigDecimal(3, new BigDecimal(total));
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        throw new SQLException("No se pudo crear la factura");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.sendRedirect("checkout.jsp");
    }
}