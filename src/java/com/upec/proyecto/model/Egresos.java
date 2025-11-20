package com.upec.proyecto.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.xml.bind.annotation.XmlRootElement;
import java.io.Serializable;
import java.math.BigDecimal; // CORRECCIÓN: Importar BigDecimal
import java.util.Date;

@Entity
@Table(name = "egresos")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "Egresos.findAll", query = "SELECT e FROM Egresos e"),
    @NamedQuery(name = "Egresos.findByIdEgreso", query = "SELECT e FROM Egresos e WHERE e.idEgreso = :idEgreso"),
    @NamedQuery(name = "Egresos.findByCantidad", query = "SELECT e FROM Egresos e WHERE e.cantidad = :cantidad"), // Mantenemos el nombre 'cantidad'
    @NamedQuery(name = "Egresos.findByFechaEgreso", query = "SELECT e FROM Egresos e WHERE e.fechaEgreso = :fechaEgreso")
})
public class Egresos implements Serializable {

    private static final long serialVersionUID = 1L;
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "id_egreso")
    private Integer idEgreso;

    // CORRECCIÓN IMPORTANTE: Usar BigDecimal para dinero.
    // Mantenemos el nombre 'cantidad' para no romper tu servlet, pero el tipo es BigDecimal.
    // Asegúrate de que la columna en tu BD sea DECIMAL(10, 2) o similar.
    @Basic(optional = false)
    @NotNull
    @Column(name = "cantidad", precision = 10, scale = 2) // precision=10, scale=2 es un estándar
    private BigDecimal cantidad;

    @Basic(optional = false)
    @NotNull
    @Column(name = "fecha_egreso")
    @Temporal(TemporalType.DATE)
    private Date fechaEgreso;

    @Lob
    @Size(max = 65535)
    @Column(name = "observacion")
    private String observacion;

    @JoinColumn(name = "id_empleado", referencedColumnName = "id_empleado")
    @ManyToOne
    private Empleado idEmpleado;

    @JoinColumn(name = "id_inventario", referencedColumnName = "id_inventario")
    @ManyToOne
    private Inventario idInventario;

    public Egresos() {}

    public Egresos(Integer idEgreso) {
        this.idEgreso = idEgreso;
    }

    // Constructor actualizado
    public Egresos(Integer idEgreso, BigDecimal cantidad, Date fechaEgreso) {
        this.idEgreso = idEgreso;
        this.cantidad = cantidad;
        this.fechaEgreso = fechaEgreso;
    }

    // Getters y Setters actualizados
    public Integer getIdEgreso() { return idEgreso; }
    public void setIdEgreso(Integer idEgreso) { this.idEgreso = idEgreso; }

    public BigDecimal getCantidad() { return cantidad; }
    public void setCantidad(BigDecimal cantidad) { this.cantidad = cantidad; }

    public Date getFechaEgreso() { return fechaEgreso; }
    public void setFechaEgreso(Date fechaEgreso) { this.fechaEgreso = fechaEgreso; }

    public String getObservacion() { return observacion; }
    public void setObservacion(String observacion) { this.observacion = observacion; }

    public Empleado getIdEmpleado() { return idEmpleado; }
    public void setIdEmpleado(Empleado idEmpleado) { this.idEmpleado = idEmpleado; }

    public Inventario getIdInventario() { return idInventario; }
    public void setIdInventario(Inventario idInventario) { this.idInventario = idInventario; }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (idEgreso != null ? idEgreso.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        if (!(object instanceof Egresos)) return false;
        Egresos other = (Egresos) object;
        return !((this.idEgreso == null && other.idEgreso != null) || (this.idEgreso != null && !this.idEgreso.equals(other.idEgreso)));
    }

    @Override
    public String toString() {
        return "com.upec.proyecto.model.Egresos[ idEgreso=" + idEgreso + " ]";
    }
}