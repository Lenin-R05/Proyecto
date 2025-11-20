/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.upec.proyecto.controllers;

import com.upec.proyecto.controllers.exceptions.NonexistentEntityException;
import com.upec.proyecto.controllers.exceptions.RollbackFailureException;
import java.io.Serializable;
import jakarta.persistence.Query;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import com.upec.proyecto.model.Bodega;
import com.upec.proyecto.model.Producto;
import com.upec.proyecto.model.ProductoPorProveedor;
import com.upec.proyecto.model.Proveedor;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.transaction.UserTransaction;
import java.util.List;

/**
 *
 * @author User
 */
public class ProductoPorProveedorJpaController implements Serializable {

    public ProductoPorProveedorJpaController(UserTransaction utx, EntityManagerFactory emf) {
        this.utx = utx;
        this.emf = emf;
    }
    private UserTransaction utx = null;
    private EntityManagerFactory emf = null;

    public EntityManager getEntityManager() {
        return emf.createEntityManager();
    }

    public void create(ProductoPorProveedor productoPorProveedor) throws RollbackFailureException, Exception {
        EntityManager em = null;
        try {
            utx.begin();
            em = getEntityManager();
            Bodega idBodega = productoPorProveedor.getIdBodega();
            if (idBodega != null) {
                idBodega = em.getReference(idBodega.getClass(), idBodega.getIdBodega());
                productoPorProveedor.setIdBodega(idBodega);
            }
            Producto idProducto = productoPorProveedor.getIdProducto();
            if (idProducto != null) {
                idProducto = em.getReference(idProducto.getClass(), idProducto.getIdProducto());
                productoPorProveedor.setIdProducto(idProducto);
            }
            Proveedor idProveedor = productoPorProveedor.getIdProveedor();
            if (idProveedor != null) {
                idProveedor = em.getReference(idProveedor.getClass(), idProveedor.getIdProveedor());
                productoPorProveedor.setIdProveedor(idProveedor);
            }
            em.persist(productoPorProveedor);
            if (idBodega != null) {
                idBodega.getProductoPorProveedorList().add(productoPorProveedor);
                idBodega = em.merge(idBodega);
            }
            if (idProducto != null) {
                idProducto.getProductoPorProveedorList().add(productoPorProveedor);
                idProducto = em.merge(idProducto);
            }
            if (idProveedor != null) {
                idProveedor.getProductoPorProveedorList().add(productoPorProveedor);
                idProveedor = em.merge(idProveedor);
            }
            utx.commit();
        } catch (Exception ex) {
            try {
                utx.rollback();
            } catch (Exception re) {
                throw new RollbackFailureException("An error occurred attempting to roll back the transaction.", re);
            }
            throw ex;
        } finally {
            if (em != null) {
                em.close();
            }
        }
    }

    public void edit(ProductoPorProveedor productoPorProveedor) throws NonexistentEntityException, RollbackFailureException, Exception {
        EntityManager em = null;
        try {
            utx.begin();
            em = getEntityManager();
            ProductoPorProveedor persistentProductoPorProveedor = em.find(ProductoPorProveedor.class, productoPorProveedor.getIdProdProv());
            Bodega idBodegaOld = persistentProductoPorProveedor.getIdBodega();
            Bodega idBodegaNew = productoPorProveedor.getIdBodega();
            Producto idProductoOld = persistentProductoPorProveedor.getIdProducto();
            Producto idProductoNew = productoPorProveedor.getIdProducto();
            Proveedor idProveedorOld = persistentProductoPorProveedor.getIdProveedor();
            Proveedor idProveedorNew = productoPorProveedor.getIdProveedor();
            if (idBodegaNew != null) {
                idBodegaNew = em.getReference(idBodegaNew.getClass(), idBodegaNew.getIdBodega());
                productoPorProveedor.setIdBodega(idBodegaNew);
            }
            if (idProductoNew != null) {
                idProductoNew = em.getReference(idProductoNew.getClass(), idProductoNew.getIdProducto());
                productoPorProveedor.setIdProducto(idProductoNew);
            }
            if (idProveedorNew != null) {
                idProveedorNew = em.getReference(idProveedorNew.getClass(), idProveedorNew.getIdProveedor());
                productoPorProveedor.setIdProveedor(idProveedorNew);
            }
            productoPorProveedor = em.merge(productoPorProveedor);
            if (idBodegaOld != null && !idBodegaOld.equals(idBodegaNew)) {
                idBodegaOld.getProductoPorProveedorList().remove(productoPorProveedor);
                idBodegaOld = em.merge(idBodegaOld);
            }
            if (idBodegaNew != null && !idBodegaNew.equals(idBodegaOld)) {
                idBodegaNew.getProductoPorProveedorList().add(productoPorProveedor);
                idBodegaNew = em.merge(idBodegaNew);
            }
            if (idProductoOld != null && !idProductoOld.equals(idProductoNew)) {
                idProductoOld.getProductoPorProveedorList().remove(productoPorProveedor);
                idProductoOld = em.merge(idProductoOld);
            }
            if (idProductoNew != null && !idProductoNew.equals(idProductoOld)) {
                idProductoNew.getProductoPorProveedorList().add(productoPorProveedor);
                idProductoNew = em.merge(idProductoNew);
            }
            if (idProveedorOld != null && !idProveedorOld.equals(idProveedorNew)) {
                idProveedorOld.getProductoPorProveedorList().remove(productoPorProveedor);
                idProveedorOld = em.merge(idProveedorOld);
            }
            if (idProveedorNew != null && !idProveedorNew.equals(idProveedorOld)) {
                idProveedorNew.getProductoPorProveedorList().add(productoPorProveedor);
                idProveedorNew = em.merge(idProveedorNew);
            }
            utx.commit();
        } catch (Exception ex) {
            try {
                utx.rollback();
            } catch (Exception re) {
                throw new RollbackFailureException("An error occurred attempting to roll back the transaction.", re);
            }
            String msg = ex.getLocalizedMessage();
            if (msg == null || msg.length() == 0) {
                Integer id = productoPorProveedor.getIdProdProv();
                if (findProductoPorProveedor(id) == null) {
                    throw new NonexistentEntityException("The productoPorProveedor with id " + id + " no longer exists.");
                }
            }
            throw ex;
        } finally {
            if (em != null) {
                em.close();
            }
        }
    }

    public void destroy(Integer id) throws NonexistentEntityException, RollbackFailureException, Exception {
        EntityManager em = null;
        try {
            utx.begin();
            em = getEntityManager();
            ProductoPorProveedor productoPorProveedor;
            try {
                productoPorProveedor = em.getReference(ProductoPorProveedor.class, id);
                productoPorProveedor.getIdProdProv();
            } catch (EntityNotFoundException enfe) {
                throw new NonexistentEntityException("The productoPorProveedor with id " + id + " no longer exists.", enfe);
            }
            Bodega idBodega = productoPorProveedor.getIdBodega();
            if (idBodega != null) {
                idBodega.getProductoPorProveedorList().remove(productoPorProveedor);
                idBodega = em.merge(idBodega);
            }
            Producto idProducto = productoPorProveedor.getIdProducto();
            if (idProducto != null) {
                idProducto.getProductoPorProveedorList().remove(productoPorProveedor);
                idProducto = em.merge(idProducto);
            }
            Proveedor idProveedor = productoPorProveedor.getIdProveedor();
            if (idProveedor != null) {
                idProveedor.getProductoPorProveedorList().remove(productoPorProveedor);
                idProveedor = em.merge(idProveedor);
            }
            em.remove(productoPorProveedor);
            utx.commit();
        } catch (Exception ex) {
            try {
                utx.rollback();
            } catch (Exception re) {
                throw new RollbackFailureException("An error occurred attempting to roll back the transaction.", re);
            }
            throw ex;
        } finally {
            if (em != null) {
                em.close();
            }
        }
    }

    public List<ProductoPorProveedor> findProductoPorProveedorEntities() {
        return findProductoPorProveedorEntities(true, -1, -1);
    }

    public List<ProductoPorProveedor> findProductoPorProveedorEntities(int maxResults, int firstResult) {
        return findProductoPorProveedorEntities(false, maxResults, firstResult);
    }

    private List<ProductoPorProveedor> findProductoPorProveedorEntities(boolean all, int maxResults, int firstResult) {
        EntityManager em = getEntityManager();
        try {
            CriteriaQuery cq = em.getCriteriaBuilder().createQuery();
            cq.select(cq.from(ProductoPorProveedor.class));
            Query q = em.createQuery(cq);
            if (!all) {
                q.setMaxResults(maxResults);
                q.setFirstResult(firstResult);
            }
            return q.getResultList();
        } finally {
            em.close();
        }
    }

    public ProductoPorProveedor findProductoPorProveedor(Integer id) {
        EntityManager em = getEntityManager();
        try {
            return em.find(ProductoPorProveedor.class, id);
        } finally {
            em.close();
        }
    }

    public int getProductoPorProveedorCount() {
        EntityManager em = getEntityManager();
        try {
            CriteriaQuery cq = em.getCriteriaBuilder().createQuery();
            Root<ProductoPorProveedor> rt = cq.from(ProductoPorProveedor.class);
            cq.select(em.getCriteriaBuilder().count(rt));
            Query q = em.createQuery(cq);
            return ((Long) q.getSingleResult()).intValue();
        } finally {
            em.close();
        }
    }
    
}
