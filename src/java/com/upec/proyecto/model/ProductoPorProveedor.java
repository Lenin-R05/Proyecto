/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.upec.proyecto.model;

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
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.xml.bind.annotation.XmlRootElement;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 *
 * @author User
 */
@Entity
@Table(name = "producto_por_proveedor")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "ProductoPorProveedor.findAll", query = "SELECT p FROM ProductoPorProveedor p"),
    @NamedQuery(name = "ProductoPorProveedor.findByIdProdProv", query = "SELECT p FROM ProductoPorProveedor p WHERE p.idProdProv = :idProdProv"),
    @NamedQuery(name = "ProductoPorProveedor.findByPrecioCompra", query = "SELECT p FROM ProductoPorProveedor p WHERE p.precioCompra = :precioCompra"),
    @NamedQuery(name = "ProductoPorProveedor.findByTiempoEntregaEstimado", query = "SELECT p FROM ProductoPorProveedor p WHERE p.tiempoEntregaEstimado = :tiempoEntregaEstimado"),
    @NamedQuery(name = "ProductoPorProveedor.findByFechaRegistro", query = "SELECT p FROM ProductoPorProveedor p WHERE p.fechaRegistro = :fechaRegistro"),
    @NamedQuery(name = "ProductoPorProveedor.findByEstadoProdProv", query = "SELECT p FROM ProductoPorProveedor p WHERE p.estadoProdProv = :estadoProdProv")})
public class ProductoPorProveedor implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "id_prod_prov")
    private Integer idProdProv;
    // @Max(value=?)  @Min(value=?)//if you know range of your decimal fields consider using these annotations to enforce field validation
    @Basic(optional = false)
    @NotNull
    @Column(name = "precio_compra")
    private BigDecimal precioCompra;
    @Column(name = "tiempo_entrega_estimado")
    private Integer tiempoEntregaEstimado;
    @Column(name = "fecha_registro")
    @Temporal(TemporalType.DATE)
    private Date fechaRegistro;
    @Size(max = 8)
    @Column(name = "estado_prod_prov")
    private String estadoProdProv;
    @JoinColumn(name = "id_bodega", referencedColumnName = "id_bodega")
    @ManyToOne
    private Bodega idBodega;
    @JoinColumn(name = "id_producto", referencedColumnName = "id_producto")
    @ManyToOne
    private Producto idProducto;
    @JoinColumn(name = "id_proveedor", referencedColumnName = "id_proveedor")
    @ManyToOne
    private Proveedor idProveedor;

    public ProductoPorProveedor() {
    }

    public ProductoPorProveedor(Integer idProdProv) {
        this.idProdProv = idProdProv;
    }

    public ProductoPorProveedor(Integer idProdProv, BigDecimal precioCompra) {
        this.idProdProv = idProdProv;
        this.precioCompra = precioCompra;
    }

    public Integer getIdProdProv() {
        return idProdProv;
    }

    public void setIdProdProv(Integer idProdProv) {
        this.idProdProv = idProdProv;
    }

    public BigDecimal getPrecioCompra() {
        return precioCompra;
    }

    public void setPrecioCompra(BigDecimal precioCompra) {
        this.precioCompra = precioCompra;
    }

    public Integer getTiempoEntregaEstimado() {
        return tiempoEntregaEstimado;
    }

    public void setTiempoEntregaEstimado(Integer tiempoEntregaEstimado) {
        this.tiempoEntregaEstimado = tiempoEntregaEstimado;
    }

    public Date getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(Date fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }

    public String getEstadoProdProv() {
        return estadoProdProv;
    }

    public void setEstadoProdProv(String estadoProdProv) {
        this.estadoProdProv = estadoProdProv;
    }

    public Bodega getIdBodega() {
        return idBodega;
    }

    public void setIdBodega(Bodega idBodega) {
        this.idBodega = idBodega;
    }

    public Producto getIdProducto() {
        return idProducto;
    }

    public void setIdProducto(Producto idProducto) {
        this.idProducto = idProducto;
    }

    public Proveedor getIdProveedor() {
        return idProveedor;
    }

    public void setIdProveedor(Proveedor idProveedor) {
        this.idProveedor = idProveedor;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (idProdProv != null ? idProdProv.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof ProductoPorProveedor)) {
            return false;
        }
        ProductoPorProveedor other = (ProductoPorProveedor) object;
        if ((this.idProdProv == null && other.idProdProv != null) || (this.idProdProv != null && !this.idProdProv.equals(other.idProdProv))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "com.upec.proyecto.model.ProductoPorProveedor[ idProdProv=" + idProdProv + " ]";
    }
    
}
