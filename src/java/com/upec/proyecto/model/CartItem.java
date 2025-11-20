package com.upec.proyecto.model;

import java.math.BigDecimal;

public class CartItem {
    private int idProducto;
    private String nombre;
    private String imagenUrl;
    private BigDecimal precioUnit;   // precio_unitario
    private int cantidad;

    public CartItem(int idProducto, String nombre, String imagenUrl,
                    BigDecimal precioUnit, int cantidad) {
        this.idProducto = idProducto;
        this.nombre = nombre;
        this.imagenUrl = imagenUrl;
        this.precioUnit = precioUnit;
        this.cantidad = cantidad;
    }

    public int getIdProducto() { return idProducto; }
    public String getNombre() { return nombre; }
    public String getImagenUrl() { return imagenUrl; }
    public BigDecimal getPrecioUnit() { return precioUnit; }
    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = Math.max(1, cantidad); }

    public BigDecimal getSubtotal() { return precioUnit.multiply(BigDecimal.valueOf(cantidad)); }
}
