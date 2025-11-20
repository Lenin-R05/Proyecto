package com.upec.proyecto.model;

import java.math.BigDecimal;
import java.util.Date;

/**
 * Modelo para representar transacciones contables del sistema
 * Compatible con TransaccionesContables (JPA)
 */
public class TransaccionContable {
    
    private Integer idTransaccion;
    private Date fechaTransaccion;
    private String descripcion;
    private String tipo; // "ingreso", "egreso", "gasto", "costo"
    private BigDecimal monto;
    private String cuenta;
    private String referencia;
    private String categoria;
    private String tipoTransaccion;
    
    // Constructores
    public TransaccionContable() {
        this.monto = BigDecimal.ZERO;
        this.fechaTransaccion = new Date();
    }
    
    public TransaccionContable(Date fechaTransaccion, String descripcion, String tipo, 
                              BigDecimal monto, String cuenta, String referencia) {
        this.fechaTransaccion = fechaTransaccion;
        this.descripcion = descripcion;
        this.tipo = tipo;
        this.monto = monto;
        this.cuenta = cuenta;
        this.referencia = referencia;
    }
    
    // Constructor desde TransaccionesContables (JPA)
    public TransaccionContable(com.upec.proyecto.model.TransaccionesContables tc) {
        this.idTransaccion = tc.getIdTransaccion();
        this.fechaTransaccion = tc.getFechaTransaccion();
        this.descripcion = tc.getDescripcion();
        this.tipoTransaccion = tc.getTipoTransaccion();
        this.monto = tc.getMonto();
        
        // Determinar tipo basado en las cuentas
        if (tc.getIdCuentaHaber() != null && "ingreso".equals(tc.getIdCuentaHaber().getTipoCuenta())) {
            this.tipo = "ingreso";
            this.cuenta = tc.getIdCuentaHaber().getNombreCuenta();
        } else if (tc.getIdCuentaDebe() != null) {
            String tipoCuentaDebe = tc.getIdCuentaDebe().getTipoCuenta();
            this.cuenta = tc.getIdCuentaDebe().getNombreCuenta();
            
            if ("costo".equals(tipoCuentaDebe)) {
                this.tipo = "costo";
            } else if ("gasto".equals(tipoCuentaDebe)) {
                this.tipo = "gasto";
            } else {
                this.tipo = "egreso";
            }
        } else {
            this.tipo = "otros";
        }
        
        this.referencia = tc.getTipoTransaccion();
    }
    
    // Getters y Setters
    public Integer getIdTransaccion() {
        return idTransaccion;
    }
    
    public void setIdTransaccion(Integer idTransaccion) {
        this.idTransaccion = idTransaccion;
    }
    
    public Date getFechaTransaccion() {
        return fechaTransaccion;
    }
    
    public void setFechaTransaccion(Date fechaTransaccion) {
        this.fechaTransaccion = fechaTransaccion;
    }
    
    public String getDescripcion() {
        return descripcion;
    }
    
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
    
    public String getTipo() {
        return tipo;
    }
    
    public void setTipo(String tipo) {
        this.tipo = tipo;
    }
    
    public BigDecimal getMonto() {
        return monto != null ? monto : BigDecimal.ZERO;
    }
    
    public void setMonto(BigDecimal monto) {
        this.monto = monto;
    }
    
    public String getCuenta() {
        return cuenta;
    }
    
    public void setCuenta(String cuenta) {
        this.cuenta = cuenta;
    }
    
    public String getReferencia() {
        return referencia;
    }
    
    public void setReferencia(String referencia) {
        this.referencia = referencia;
    }
    
    public String getCategoria() {
        return categoria;
    }
    
    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }
    
    public String getTipoTransaccion() {
        return tipoTransaccion;
    }
    
    public void setTipoTransaccion(String tipoTransaccion) {
        this.tipoTransaccion = tipoTransaccion;
    }
    
    // Getters adicionales (compatibilidad)
    public Date getFecha() {
        return fechaTransaccion;
    }
    
    public void setFecha(Date fecha) {
        this.fechaTransaccion = fecha;
    }
    
    public Integer getId() {
        return idTransaccion;
    }
    
    public void setId(Integer id) {
        this.idTransaccion = id;
    }
    
    @Override
    public String toString() {
        return "TransaccionContable{" +
                "id=" + idTransaccion +
                ", fecha=" + fechaTransaccion +
                ", descripcion='" + descripcion + '\'' +
                ", tipo='" + tipo + '\'' +
                ", monto=" + monto +
                ", cuenta='" + cuenta + '\'' +
                ", referencia='" + referencia + '\'' +
                '}';
    }
}