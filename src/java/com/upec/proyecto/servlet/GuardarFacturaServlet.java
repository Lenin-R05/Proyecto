// /com/upec/proyecto/servlet/GuardarFacturaServlet.java
package com.upec.proyecto.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

@WebServlet(name = "GuardarFacturaServlet", urlPatterns = {"/GuardarFacturaServlet"})
public class GuardarFacturaServlet extends HttpServlet {

    private static final String JNDI = "jdbc/proyectoe";
    private static final String SCHEMA = "proyectoe";
    
    private DataSource ds() throws NamingException {
        return (DataSource) new InitialContext().lookup(JNDI);
    }
    
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");

        // 1. Obtener los datos del formulario
        String idFacturaStr = req.getParameter("idFactura");
        if (idFacturaStr == null || idFacturaStr.isBlank()) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Falta el ID de la factura.");
            return;
        }
        
        int idFactura = Integer.parseInt(idFacturaStr);
        String ruc = req.getParameter("ruc");
        String razonSocial = req.getParameter("razon_social");
        String direccion = req.getParameter("direccion");
        String telefono = req.getParameter("telefono");

        // 2. Actualizar la factura en la base de datos
        try (Connection cn = ds().getConnection()) {
            // Asume que tu tabla 'factura' tiene estas columnas.
            String sql = "UPDATE " + SCHEMA + ".factura SET " +
                         "ruc = ?, razon_social = ?, direccion_facturacion = ?, telefono_facturacion = ? " +
                         "WHERE id_factura = ?";
            try (PreparedStatement ps = cn.prepareStatement(sql)) {
                ps.setString(1, ruc);
                ps.setString(2, razonSocial);
                ps.setString(3, direccion);
                ps.setString(4, telefono);
                ps.setInt(5, idFactura);
                
                int rowsAffected = ps.executeUpdate();
                if (rowsAffected == 0) {
                    throw new SQLException("No se pudo actualizar la factura, ID no encontrado: " + idFactura);
                }
            }
        } catch (NamingException | SQLException e) {
            e.printStackTrace();
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error al guardar los datos de la factura.");
            return;
        }

        // 3. Redirigir al usuario para que vea la factura final
        resp.sendRedirect(req.getContextPath() + "/FacturaServlet?idFactura=" + idFactura);
    }
}