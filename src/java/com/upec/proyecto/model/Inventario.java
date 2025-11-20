package com.upec.proyecto.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// CAMBIO CLAVE: usar jakarta.persistence en lugar de javax.persistence
import jakarta.persistence.*;

@Entity
@Table(name = "inventario")
public class Inventario implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_inventario")
    private Integer idInventario;
    
    @Column(name = "id_producto")
    private Integer idProducto;
    
    @Column(name = "nombre_producto")
    private String nombreProducto;
    
    @Column(name = "cantidad")
    private int cantidad;
    
    @Column(name = "costo_unitario")
    private double costoUnitario;
    
    @Column(name = "precio_venta")
    private double precioVenta;
    
    @Column(name = "fecha_ingreso")
    private LocalDate fechaIngreso;
    
    @Column(name = "ubicacion")
    private String ubicacion;
    
    @Column(name = "stock_minimo")
    private int stockMinimo;
    
    @Column(name = "stock_maximo")
    private int stockMaximo;
    
    @Column(name = "estado")
    private String estado;
    
    // Relación con Bodega
    @ManyToOne
    @JoinColumn(name = "id_bodega")
    private Bodega idBodega;
    
    // Relación con Ingresos (mappedBy debe coincidir con el nombre del campo en Ingresos)
    @OneToMany(mappedBy = "idInventario", cascade = CascadeType.ALL)
    private List<Ingresos> ingresosList;
    
    // Relación con Egresos (mappedBy debe coincidir con el nombre del campo en Egresos)
    @OneToMany(mappedBy = "idInventario", cascade = CascadeType.ALL)
    private List<Egresos> egresosList;
    
    // Constructor vacío
    public Inventario() {
        this.estado = "Disponible";
        this.fechaIngreso = LocalDate.now();
        this.ingresosList = new ArrayList<>();
        this.egresosList = new ArrayList<>();
    }
    
    // Constructor con parámetros principales
    public Inventario(Integer idProducto, String nombreProducto, int cantidad, double costoUnitario) {
        this();
        this.idProducto = idProducto;
        this.nombreProducto = nombreProducto;
        this.cantidad = cantidad;
        this.costoUnitario = costoUnitario;
    }
    
    // Getters y Setters
    public Integer getIdInventario() { return idInventario; }
    public void setIdInventario(Integer idInventario) { this.idInventario = idInventario; }
    
    public Integer getIdProducto() { return idProducto; }
    public void setIdProducto(Integer idProducto) { this.idProducto = idProducto; }
    
    public String getNombreProducto() { return nombreProducto; }
    public void setNombreProducto(String nombreProducto) { this.nombreProducto = nombreProducto; }
    
    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; actualizarEstado(); }
    
    public double getCostoUnitario() { return costoUnitario; }
    public void setCostoUnitario(double costoUnitario) { this.costoUnitario = costoUnitario; }
    
    public double getPrecioVenta() { return precioVenta; }
    public void setPrecioVenta(double precioVenta) { this.precioVenta = precioVenta; }
    
    public LocalDate getFechaIngreso() { return fechaIngreso; }
    public void setFechaIngreso(LocalDate fechaIngreso) { this.fechaIngreso = fechaIngreso; }
    
    public String getUbicacion() { return ubicacion; }
    public void setUbicacion(String ubicacion) { this.ubicacion = ubicacion; }
    
    public int getStockMinimo() { return stockMinimo; }
    public void setStockMinimo(int stockMinimo) { this.stockMinimo = stockMinimo; }
    
    public int getStockMaximo() { return stockMaximo; }
    public void setStockMaximo(int stockMaximo) { this.stockMaximo = stockMaximo; }
    
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    
    public Bodega getIdBodega() { return idBodega; }
    public void setIdBodega(Bodega idBodega) { this.idBodega = idBodega; }
    
    public List<Ingresos> getIngresosList() { return ingresosList; }
    public void setIngresosList(List<Ingresos> ingresosList) { this.ingresosList = ingresosList; }
    
    public List<Egresos> getEgresosList() { return egresosList; }
    public void setEgresosList(List<Egresos> egresosList) { this.egresosList = egresosList; }
    
    // Métodos auxiliares
    private void actualizarEstado() {
        if (cantidad == 0) {
            this.estado = "Agotado";
        } else if (cantidad <= stockMinimo) {
            this.estado = "Bajo Stock";
        } else {
            this.estado = "Disponible";
        }
    }
    
    public double getValorTotal() {
        return cantidad * costoUnitario;
    }
    
    public double getMargenGanancia() {
        if (costoUnitario > 0) {
            return ((precioVenta - costoUnitario) / costoUnitario) * 100;
        }
        return 0;
    }
    
    @Override
    public int hashCode() {
        int hash = 0;
        hash += (idInventario != null ? idInventario.hashCode() : 0);
        return hash;
    }
    
    @Override
    public boolean equals(Object object) {
        if (!(object instanceof Inventario)) {
            return false;
        }
        Inventario other = (Inventario) object;
        if ((this.idInventario == null && other.idInventario != null) || 
            (this.idInventario != null && !this.idInventario.equals(other.idInventario))) {
            return false;
        }
        return true;
    }
    
    @Override
    public String toString() {
        return "Inventario{" +
                "idInventario=" + idInventario +
                ", nombreProducto='" + nombreProducto + '\'' +
                ", cantidad=" + cantidad +
                ", costoUnitario=" + costoUnitario +
                ", estado='" + estado + '\'' +
                '}';
    }
}
