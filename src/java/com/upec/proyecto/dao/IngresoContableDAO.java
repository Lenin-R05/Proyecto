package com.upec.proyecto.dao;

import com.upec.proyecto.model.IngresoContable;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import javax.naming.Context;
import javax.naming.InitialContext;
import javax.sql.DataSource;

public class IngresoContableDAO {
    
    private DataSource dataSource;
    
    public IngresoContableDAO() {
        try {
            Context ctx = new InitialContext();
            dataSource = (DataSource) ctx.lookup("java:comp/env/jdbc/proyectoe");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }
    
    // Obtener todos los ingresos
    public List<IngresoContable> obtenerTodosLosIngresos() {
        List<IngresoContable> lista = new ArrayList<>();
        String sql = "SELECT * FROM ingresos_contables ORDER BY fecha DESC";
        
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                IngresoContable ingreso = new IngresoContable();
                ingreso.setIdIngreso(rs.getInt("id_ingreso"));
                ingreso.setFecha(rs.getString("fecha"));
                ingreso.setConcepto(rs.getString("concepto"));
                ingreso.setMonto(rs.getDouble("monto"));
                ingreso.setCategoria(rs.getString("categoria"));
                lista.add(ingreso);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return lista;
    }
    
    // Calcular total de ingresos
    public double calcularTotalIngresos() {
        String sql = "SELECT COALESCE(SUM(monto), 0) as total FROM ingresos_contables";
        double total = 0.0;
        
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            if (rs.next()) {
                total = rs.getDouble("total");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return total;
    }
    
    // Guardar nuevo ingreso
    public boolean guardar(IngresoContable ingreso) {
        String sql = "INSERT INTO ingresos_contables (fecha, concepto, monto, categoria, metodo_pago, observaciones) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, ingreso.getFecha());
            pstmt.setString(2, ingreso.getConcepto());
            pstmt.setDouble(3, ingreso.getMonto());
            pstmt.setString(4, ingreso.getCategoria());
            pstmt.setString(5, "Efectivo"); // Valor por defecto
            pstmt.setString(6, ingreso.getObservaciones());
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // Actualizar ingreso
    public boolean actualizar(IngresoContable ingreso) {
        String sql = "UPDATE ingresos_contables SET fecha=?, concepto=?, monto=?, categoria=? WHERE id_ingreso=?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, ingreso.getFecha());
            pstmt.setString(2, ingreso.getConcepto());
            pstmt.setDouble(3, ingreso.getMonto());
            pstmt.setString(4, ingreso.getCategoria());
            pstmt.setInt(5, ingreso.getIdIngreso());
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // Eliminar ingreso
    public boolean eliminar(int idIngreso) {
        String sql = "DELETE FROM ingresos_contables WHERE id_ingreso=?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, idIngreso);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // Obtener por ID
    public IngresoContable obtenerPorId(int idIngreso) {
        String sql = "SELECT * FROM ingresos_contables WHERE id_ingreso=?";
        IngresoContable ingreso = null;
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, idIngreso);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                ingreso = new IngresoContable();
                ingreso.setIdIngreso(rs.getInt("id_ingreso"));
                ingreso.setFecha(rs.getString("fecha"));
                ingreso.setConcepto(rs.getString("concepto"));
                ingreso.setMonto(rs.getDouble("monto"));
                ingreso.setCategoria(rs.getString("categoria"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return ingreso;
    }
}