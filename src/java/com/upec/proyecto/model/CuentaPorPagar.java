package com.upec.proyecto.model;

public class CuentaPorPagar {
    private int idCuentaPagar;
    private int idProveedor;
    private String nombreProveedor;
    private double montoTotal;
    private double saldo;
    private String estado;
    
    public CuentaPorPagar() {
    }
    
    public int getIdCuentaPagar() { return idCuentaPagar; }
    public void setIdCuentaPagar(int idCuentaPagar) { this.idCuentaPagar = idCuentaPagar; }
    public int getIdProveedor() { return idProveedor; }
    public void setIdProveedor(int idProveedor) { this.idProveedor = idProveedor; }
    public String getNombreProveedor() { return nombreProveedor; }
    public void setNombreProveedor(String nombreProveedor) { this.nombreProveedor = nombreProveedor; }
    public double getMontoTotal() { return montoTotal; }
    public void setMontoTotal(double montoTotal) { this.montoTotal = montoTotal; }
    public double getSaldo() { return saldo; }
    public void setSaldo(double saldo) { this.saldo = saldo; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}