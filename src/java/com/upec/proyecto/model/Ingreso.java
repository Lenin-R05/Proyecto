package com.upec.proyecto.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Ingreso {
    private int idIngreso;
    private String concepto;
    private double monto;
    private String fecha;
    private String categoria;
    private String tipoIngreso; // Venta, Servicio, Interés, Otro
    private int idCliente;
    private String metodoPago;
    private String numeroFactura;
    private String observaciones;
    
    // Constructor vacío
    public Ingreso() {
    }
    
    // Constructor con parámetros principales
    public Ingreso(String concepto, double monto, String fecha, String categoria) {
        this.concepto = concepto;
        this.monto = monto;
        this.fecha = fecha;
        this.categoria = categoria;
    }
    
    // Getters y Setters
    public int getIdIngreso() { 
        return idIngreso; 
    }
    
    public void setIdIngreso(int idIngreso) { 
        this.idIngreso = idIngreso; 
    }
    
    public String getConcepto() { 
        return concepto; 
    }
    
    public void setConcepto(String concepto) { 
        this.concepto = concepto; 
    }
    
    public double getMonto() { 
        return monto; 
    }
    
    public void setMonto(double monto) { 
        this.monto = monto; 
    }
    
    public String getFecha() { 
        return fecha; 
    }
    
    public void setFecha(String fecha) { 
        this.fecha = fecha; 
    }
    
    public String getCategoria() { 
        return categoria; 
    }
    
    public void setCategoria(String categoria) { 
        this.categoria = categoria; 
    }
    
    public String getTipoIngreso() { 
        return tipoIngreso; 
    }
    
    public void setTipoIngreso(String tipoIngreso) { 
        this.tipoIngreso = tipoIngreso; 
    }
    
    public int getIdCliente() { 
        return idCliente; 
    }
    
    public void setIdCliente(int idCliente) { 
        this.idCliente = idCliente; 
    }
    
    public String getMetodoPago() { 
        return metodoPago; 
    }
    
    public void setMetodoPago(String metodoPago) { 
        this.metodoPago = metodoPago; 
    }
    
    public String getNumeroFactura() { 
        return numeroFactura; 
    }
    
    public void setNumeroFactura(String numeroFactura) { 
        this.numeroFactura = numeroFactura; 
    }
    
    public String getObservaciones() { 
        return observaciones; 
    }
    
    public void setObservaciones(String observaciones) { 
        this.observaciones = observaciones; 
    }
    
    @Override
    public String toString() {
        return "Ingreso{" +
                "idIngreso=" + idIngreso +
                ", concepto='" + concepto + '\'' +
                ", monto=" + monto +
                ", fecha='" + fecha + '\'' +
                ", categoria='" + categoria + '\'' +
                '}';
    }
}