package com.upec.proyecto.model;

/**
 * Modelo para transportar los datos del Balance General.
 * Contiene los totales y los componentes individuales.
 */
public class BalanceGeneral {

    // Componentes de Activos
    private double totalInventario;
    private double totalCuentasCobrar;
    
    // Componentes de Pasivos
    private double totalCuentasPagar;
    
    // Componentes de Patrimonio
    private double totalIngresos;
    private double totalEgresos; // Gastos

    // Totales principales
    private double totalActivo;
    private double totalPasivo;
    private double totalPatrimonio; // (Utilidad Neta)

    // --- Getters y Setters ---

    public double getTotalInventario() {
        return totalInventario;
    }

    public void setTotalInventario(double totalInventario) {
        this.totalInventario = totalInventario;
    }

    public double getTotalCuentasCobrar() {
        return totalCuentasCobrar;
    }

    public void setTotalCuentasCobrar(double totalCuentasCobrar) {
        this.totalCuentasCobrar = totalCuentasCobrar;
    }

    public double getTotalCuentasPagar() {
        return totalCuentasPagar;
    }

    public void setTotalCuentasPagar(double totalCuentasPagar) {
        this.totalCuentasPagar = totalCuentasPagar;
    }

    public double getTotalIngresos() {
        return totalIngresos;
    }

    public void setTotalIngresos(double totalIngresos) {
        this.totalIngresos = totalIngresos;
    }

    public double getTotalEgresos() {
        return totalEgresos;
    }

    public void setTotalEgresos(double totalEgresos) {
        this.totalEgresos = totalEgresos;
    }

    public double getTotalActivo() {
        return totalActivo;
    }

    public void setTotalActivo(double totalActivo) {
        this.totalActivo = totalActivo;
    }

    public double getTotalPasivo() {
        return totalPasivo;
    }

    public void setTotalPasivo(double totalPasivo) {
        this.totalPasivo = totalPasivo;
    }

    public double getTotalPatrimonio() {
        return totalPatrimonio;
    }

    public void setTotalPatrimonio(double totalPatrimonio) {
        this.totalPatrimonio = totalPatrimonio;
    }
}