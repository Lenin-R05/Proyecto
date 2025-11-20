package com.upec.proyecto.model;

public class CuentaPorCobrar {
    private int idCuentaCobrar;
    private int idCliente;
    private String nombreCliente;
    private double montoTotal;
    private double saldo;
    private String estado;
    
    public CuentaPorCobrar() {
    }
    
    public int getIdCuentaCobrar() { return idCuentaCobrar; }
    public void setIdCuentaCobrar(int idCuentaCobrar) { this.idCuentaCobrar = idCuentaCobrar; }
    public int getIdCliente() { return idCliente; }
    public void setIdCliente(int idCliente) { this.idCliente = idCliente; }
    public String getNombreCliente() { return nombreCliente; }
    public void setNombreCliente(String nombreCliente) { this.nombreCliente = nombreCliente; }
    public double getMontoTotal() { return montoTotal; }
    public void setMontoTotal(double montoTotal) { this.montoTotal = montoTotal; }
    public double getSaldo() { return saldo; }
    public void setSaldo(double saldo) { this.saldo = saldo; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}