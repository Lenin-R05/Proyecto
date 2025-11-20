package com.upec.proyecto.dao;

import com.upec.proyecto.model.EgresoContable;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import javax.naming.Context;
import javax.naming.InitialContext;
import javax.sql.DataSource;

public class EgresoContableDAO {
    
    private DataSource dataSource;
    
    public EgresoContableDAO() {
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
    
    public List<EgresoContable> obtenerTodosLosEgresos() {
        List<EgresoContable> lista = new ArrayList<>();
        String sql = "SELECT * FROM egresos_contables ORDER BY fecha DESC";
        
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                EgresoContable egreso = new EgresoContable();
                egreso.setIdEgreso(rs.getInt("id_egreso"));
                egreso.setFecha(rs.getString("fecha"));
                egreso.setConcepto(rs.getString("concepto"));
                egreso.setMonto(rs.getDouble("monto"));
                egreso.setCategoria(rs.getString("categoria"));
                lista.add(egreso);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return lista;
    }
    
    public double calcularTotalEgresos() {
        String sql = "SELECT COALESCE(SUM(monto), 0) as total FROM egresos_contables";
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
    
    public boolean guardar(EgresoContable egreso) {
        String sql = "INSERT INTO egresos_contables (fecha, concepto, monto, categoria, metodo_pago, observaciones) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, egreso.getFecha());
            pstmt.setString(2, egreso.getConcepto());
            pstmt.setDouble(3, egreso.getMonto());
            pstmt.setString(4, egreso.getCategoria());
            pstmt.setString(5, "Efectivo");
            pstmt.setString(6, egreso.getObservaciones());
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}