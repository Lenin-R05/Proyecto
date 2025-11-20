package com.upec.proyecto.model;

public class EgresoContable {
    private int idEgreso;
    private String concepto;
    private double monto;
    private String fecha;
    private String categoria;
    
    public EgresoContable() {
    }
    
    public int getIdEgreso() { return idEgreso; }
    public void setIdEgreso(int idEgreso) { this.idEgreso = idEgreso; }
    public String getConcepto() { return concepto; }
    public void setConcepto(String concepto) { this.concepto = concepto; }
    public double getMonto() { return monto; }
    public void setMonto(double monto) { this.monto = monto; }
    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }
    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    public String getObservaciones() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
}