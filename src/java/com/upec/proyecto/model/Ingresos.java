package com.upec.proyecto.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.io.Serializable;
import java.util.Date;

@Entity
@Table(name = "ingresos")
@NamedQueries({
    @NamedQuery(name = "Ingresos.findAll", query = "SELECT i FROM Ingresos i"),
    @NamedQuery(name = "Ingresos.findByIdIngreso", query = "SELECT i FROM Ingresos i WHERE i.idIngreso = :idIngreso"),
    @NamedQuery(name = "Ingresos.findByCantidad", query = "SELECT i FROM Ingresos i WHERE i.cantidad = :cantidad"),
    @NamedQuery(name = "Ingresos.findByFechaIngreso", query = "SELECT i FROM Ingresos i WHERE i.fechaIngreso = :fechaIngreso")
})
public class Ingresos implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "id_ingreso")
    private Integer idIngreso;

    @Basic(optional = false) @NotNull
    @Column(name = "cantidad")
    private int cantidad;

    @Basic(optional = false) @NotNull
    @Temporal(TemporalType.DATE)
    @Column(name = "fecha_ingreso")
    private Date fechaIngreso;

    @Lob
    @Size(max = 65535)
    @Column(name = "observacion")
    private String observacion;

    // === LADO DUEÑO HACIA Empleado ===
    // OJO: el nombre del atributo es EXACTAMENTE "idEmpleado"
    @JoinColumn(name = "id_empleado", referencedColumnName = "id_empleado")
    @ManyToOne(optional = false)
    private Empleado idEmpleado;

    // === Relación (opcional) con Inventario, si existe en tu tabla ===
    @JoinColumn(name = "id_inventario", referencedColumnName = "id_inventario")
    @ManyToOne(optional = false)
    private Inventario idInventario;

    public Ingresos() {}

    public Integer getIdIngreso() { return idIngreso; }
    public void setIdIngreso(Integer idIngreso) { this.idIngreso = idIngreso; }

    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }

    public Date getFechaIngreso() { return fechaIngreso; }
    public void setFechaIngreso(Date fechaIngreso) { this.fechaIngreso = fechaIngreso; }

    public String getObservacion() { return observacion; }
    public void setObservacion(String observacion) { this.observacion = observacion; }

    public Empleado getIdEmpleado() { return idEmpleado; }
    public void setIdEmpleado(Empleado idEmpleado) { this.idEmpleado = idEmpleado; }

    public Inventario getIdInventario() { return idInventario; }
    public void setIdInventario(Inventario idInventario) { this.idInventario = idInventario; }

    @Override public int hashCode() { return (idIngreso != null ? idIngreso.hashCode() : 0); }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof Ingresos)) return false;
        Ingresos other = (Ingresos) obj;
        return (this.idIngreso != null && this.idIngreso.equals(other.idIngreso));
    }

    @Override
    public String toString() { return "com.upec.proyecto.model.Ingresos[ idIngreso=" + idIngreso + " ]"; }
}
