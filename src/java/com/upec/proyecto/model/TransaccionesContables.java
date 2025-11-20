package com.upec.proyecto.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import jakarta.persistence.Basic;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.NamedQueries;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;

@Entity
@Table(name = "transacciones_contables")
@NamedQueries({
    @NamedQuery(name = "TransaccionesContables.findAll", query = "SELECT t FROM TransaccionesContables t"),
    @NamedQuery(name = "TransaccionesContables.findByIdTransaccion", query = "SELECT t FROM TransaccionesContables t WHERE t.idTransaccion = :idTransaccion"),
    @NamedQuery(name = "TransaccionesContables.findByFechaTransaccion", query = "SELECT t FROM TransaccionesContables t WHERE t.fechaTransaccion = :fechaTransaccion"),
    @NamedQuery(name = "TransaccionesContables.findByDescripcion", query = "SELECT t FROM TransaccionesContables t WHERE t.descripcion = :descripcion"),
    @NamedQuery(name = "TransaccionesContables.findByMonto", query = "SELECT t FROM TransaccionesContables t WHERE t.monto = :monto"),
    @NamedQuery(name = "TransaccionesContables.findByTipoTransaccion", query = "SELECT t FROM TransaccionesContables t WHERE t.tipoTransaccion = :tipoTransaccion")})
public class TransaccionesContables implements Serializable {

    private static final long serialVersionUID = 1L;
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "id_transaccion")
    private Integer idTransaccion;
    
    @Basic(optional = false)
    @Column(name = "fecha_transaccion")
    @Temporal(TemporalType.DATE)
    private Date fechaTransaccion;
    
    @Basic(optional = false)
    @Column(name = "descripcion")
    private String descripcion;
    
    @Basic(optional = false)
    @Column(name = "monto")
    private BigDecimal monto;
    
    @Column(name = "tipo_transaccion")
    private String tipoTransaccion;
    
    @JoinColumn(name = "id_cuenta_debe", referencedColumnName = "id_cuenta")
    @ManyToOne(optional = false)
    private CuentasContables idCuentaDebe;
    
    @JoinColumn(name = "id_cuenta_haber", referencedColumnName = "id_cuenta")
    @ManyToOne(optional = false)
    private CuentasContables idCuentaHaber;

    public TransaccionesContables() {
    }

    public TransaccionesContables(Integer idTransaccion) {
        this.idTransaccion = idTransaccion;
    }

    public TransaccionesContables(Integer idTransaccion, Date fechaTransaccion, String descripcion, BigDecimal monto) {
        this.idTransaccion = idTransaccion;
        this.fechaTransaccion = fechaTransaccion;
        this.descripcion = descripcion;
        this.monto = monto;
    }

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

    public BigDecimal getMonto() {
        return monto;
    }

    public void setMonto(BigDecimal monto) {
        this.monto = monto;
    }

    public String getTipoTransaccion() {
        return tipoTransaccion;
    }

    public void setTipoTransaccion(String tipoTransaccion) {
        this.tipoTransaccion = tipoTransaccion;
    }

    public CuentasContables getIdCuentaDebe() {
        return idCuentaDebe;
    }

    public void setIdCuentaDebe(CuentasContables idCuentaDebe) {
        this.idCuentaDebe = idCuentaDebe;
    }

    public CuentasContables getIdCuentaHaber() {
        return idCuentaHaber;
    }

    public void setIdCuentaHaber(CuentasContables idCuentaHaber) {
        this.idCuentaHaber = idCuentaHaber;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (idTransaccion != null ? idTransaccion.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        if (!(object instanceof TransaccionesContables)) {
            return false;
        }
        TransaccionesContables other = (TransaccionesContables) object;
        if ((this.idTransaccion == null && other.idTransaccion != null) || (this.idTransaccion != null && !this.idTransaccion.equals(other.idTransaccion))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "com.upec.proyecto.model.TransaccionesContables[ idTransaccion=" + idTransaccion + " ]";
    }

    public Object getReferencia() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
}