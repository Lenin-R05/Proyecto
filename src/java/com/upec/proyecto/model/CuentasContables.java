package com.upec.proyecto.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;
import jakarta.persistence.Basic;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.NamedQueries;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "cuentas_contables")
@NamedQueries({
    @NamedQuery(name = "CuentasContables.findAll", query = "SELECT c FROM CuentasContables c"),
    @NamedQuery(name = "CuentasContables.findByIdCuenta", query = "SELECT c FROM CuentasContables c WHERE c.idCuenta = :idCuenta"),
    @NamedQuery(name = "CuentasContables.findByCodigoCuenta", query = "SELECT c FROM CuentasContables c WHERE c.codigoCuenta = :codigoCuenta"),
    @NamedQuery(name = "CuentasContables.findByNombreCuenta", query = "SELECT c FROM CuentasContables c WHERE c.nombreCuenta = :nombreCuenta"),
    @NamedQuery(name = "CuentasContables.findByTipoCuenta", query = "SELECT c FROM CuentasContables c WHERE c.tipoCuenta = :tipoCuenta"),
    @NamedQuery(name = "CuentasContables.findByCategoria", query = "SELECT c FROM CuentasContables c WHERE c.categoria = :categoria")})
public class CuentasContables implements Serializable {

    private static final long serialVersionUID = 1L;
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "id_cuenta")
    private Integer idCuenta;
    
    @Basic(optional = false)
    @Column(name = "codigo_cuenta")
    private String codigoCuenta;
    
    @Basic(optional = false)
    @Column(name = "nombre_cuenta")
    private String nombreCuenta;
    
    @Basic(optional = false)
    @Column(name = "tipo_cuenta")
    private String tipoCuenta;
    
    @Column(name = "categoria")
    private String categoria;
    
    @Column(name = "saldo_inicial")
    private BigDecimal saldoInicial;
    
    @Column(name = "saldo_actual")
    private BigDecimal saldoActual;
    
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "idCuentaDebe")
    private List<TransaccionesContables> transaccionesContablesDebeList;
    
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "idCuentaHaber")
    private List<TransaccionesContables> transaccionesContablesHaberList;

    public CuentasContables() {
    }

    public CuentasContables(Integer idCuenta) {
        this.idCuenta = idCuenta;
    }

    public CuentasContables(Integer idCuenta, String codigoCuenta, String nombreCuenta, String tipoCuenta) {
        this.idCuenta = idCuenta;
        this.codigoCuenta = codigoCuenta;
        this.nombreCuenta = nombreCuenta;
        this.tipoCuenta = tipoCuenta;
    }

    public Integer getIdCuenta() {
        return idCuenta;
    }

    public void setIdCuenta(Integer idCuenta) {
        this.idCuenta = idCuenta;
    }

    public String getCodigoCuenta() {
        return codigoCuenta;
    }

    public void setCodigoCuenta(String codigoCuenta) {
        this.codigoCuenta = codigoCuenta;
    }

    public String getNombreCuenta() {
        return nombreCuenta;
    }

    public void setNombreCuenta(String nombreCuenta) {
        this.nombreCuenta = nombreCuenta;
    }

    public String getTipoCuenta() {
        return tipoCuenta;
    }

    public void setTipoCuenta(String tipoCuenta) {
        this.tipoCuenta = tipoCuenta;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public BigDecimal getSaldoInicial() {
        return saldoInicial;
    }

    public void setSaldoInicial(BigDecimal saldoInicial) {
        this.saldoInicial = saldoInicial;
    }

    public BigDecimal getSaldoActual() {
        return saldoActual;
    }

    public void setSaldoActual(BigDecimal saldoActual) {
        this.saldoActual = saldoActual;
    }

    public List<TransaccionesContables> getTransaccionesContablesDebeList() {
        return transaccionesContablesDebeList;
    }

    public void setTransaccionesContablesDebeList(List<TransaccionesContables> transaccionesContablesDebeList) {
        this.transaccionesContablesDebeList = transaccionesContablesDebeList;
    }

    public List<TransaccionesContables> getTransaccionesContablesHaberList() {
        return transaccionesContablesHaberList;
    }

    public void setTransaccionesContablesHaberList(List<TransaccionesContables> transaccionesContablesHaberList) {
        this.transaccionesContablesHaberList = transaccionesContablesHaberList;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (idCuenta != null ? idCuenta.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        if (!(object instanceof CuentasContables)) {
            return false;
        }
        CuentasContables other = (CuentasContables) object;
        if ((this.idCuenta == null && other.idCuenta != null) || (this.idCuenta != null && !this.idCuenta.equals(other.idCuenta))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "com.upec.proyecto.model.CuentasContables[ idCuenta=" + idCuenta + " ]";
    }
}