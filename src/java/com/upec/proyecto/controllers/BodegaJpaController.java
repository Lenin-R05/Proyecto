/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.upec.proyecto.controllers;

import com.upec.proyecto.controllers.exceptions.NonexistentEntityException;
import com.upec.proyecto.controllers.exceptions.RollbackFailureException;
import com.upec.proyecto.model.Bodega;
import java.io.Serializable;
import jakarta.persistence.Query;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import com.upec.proyecto.model.ProductoPorProveedor;
import java.util.ArrayList;
import java.util.List;
import com.upec.proyecto.model.Detalle;
import com.upec.proyecto.model.Inventario;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.transaction.UserTransaction;

/**
 *
 * @author User
 */
public class BodegaJpaController implements Serializable {

    public BodegaJpaController(UserTransaction utx, EntityManagerFactory emf) {
        this.utx = utx;
        this.emf = emf;
    }
    private UserTransaction utx = null;
    private EntityManagerFactory emf = null;

    public EntityManager getEntityManager() {
        return emf.createEntityManager();
    }

    public void create(Bodega bodega) throws RollbackFailureException, Exception {
        if (bodega.getProductoPorProveedorList() == null) {
            bodega.setProductoPorProveedorList(new ArrayList<ProductoPorProveedor>());
        }
        if (bodega.getDetalleList() == null) {
            bodega.setDetalleList(new ArrayList<Detalle>());
        }
        if (bodega.getInventarioList() == null) {
            bodega.setInventarioList(new ArrayList<Inventario>());
        }
        EntityManager em = null;
        try {
            utx.begin();
            em = getEntityManager();
            List<ProductoPorProveedor> attachedProductoPorProveedorList = new ArrayList<ProductoPorProveedor>();
            for (ProductoPorProveedor productoPorProveedorListProductoPorProveedorToAttach : bodega.getProductoPorProveedorList()) {
                productoPorProveedorListProductoPorProveedorToAttach = em.getReference(productoPorProveedorListProductoPorProveedorToAttach.getClass(), productoPorProveedorListProductoPorProveedorToAttach.getIdProdProv());
                attachedProductoPorProveedorList.add(productoPorProveedorListProductoPorProveedorToAttach);
            }
            bodega.setProductoPorProveedorList(attachedProductoPorProveedorList);
            List<Detalle> attachedDetalleList = new ArrayList<Detalle>();
            for (Detalle detalleListDetalleToAttach : bodega.getDetalleList()) {
                detalleListDetalleToAttach = em.getReference(detalleListDetalleToAttach.getClass(), detalleListDetalleToAttach.getIdDetalle());
                attachedDetalleList.add(detalleListDetalleToAttach);
            }
            bodega.setDetalleList(attachedDetalleList);
            List<Inventario> attachedInventarioList = new ArrayList<Inventario>();
            for (Inventario inventarioListInventarioToAttach : bodega.getInventarioList()) {
                inventarioListInventarioToAttach = em.getReference(inventarioListInventarioToAttach.getClass(), inventarioListInventarioToAttach.getIdInventario());
                attachedInventarioList.add(inventarioListInventarioToAttach);
            }
            bodega.setInventarioList(attachedInventarioList);
            em.persist(bodega);
            for (ProductoPorProveedor productoPorProveedorListProductoPorProveedor : bodega.getProductoPorProveedorList()) {
                Bodega oldIdBodegaOfProductoPorProveedorListProductoPorProveedor = productoPorProveedorListProductoPorProveedor.getIdBodega();
                productoPorProveedorListProductoPorProveedor.setIdBodega(bodega);
                productoPorProveedorListProductoPorProveedor = em.merge(productoPorProveedorListProductoPorProveedor);
                if (oldIdBodegaOfProductoPorProveedorListProductoPorProveedor != null) {
                    oldIdBodegaOfProductoPorProveedorListProductoPorProveedor.getProductoPorProveedorList().remove(productoPorProveedorListProductoPorProveedor);
                    oldIdBodegaOfProductoPorProveedorListProductoPorProveedor = em.merge(oldIdBodegaOfProductoPorProveedorListProductoPorProveedor);
                }
            }
            for (Detalle detalleListDetalle : bodega.getDetalleList()) {
                Bodega oldIdBodegaOfDetalleListDetalle = detalleListDetalle.getIdBodega();
                detalleListDetalle.setIdBodega(bodega);
                detalleListDetalle = em.merge(detalleListDetalle);
                if (oldIdBodegaOfDetalleListDetalle != null) {
                    oldIdBodegaOfDetalleListDetalle.getDetalleList().remove(detalleListDetalle);
                    oldIdBodegaOfDetalleListDetalle = em.merge(oldIdBodegaOfDetalleListDetalle);
                }
            }
            for (Inventario inventarioListInventario : bodega.getInventarioList()) {
                Bodega oldIdBodegaOfInventarioListInventario = inventarioListInventario.getIdBodega();
                inventarioListInventario.setIdBodega(bodega);
                inventarioListInventario = em.merge(inventarioListInventario);
                if (oldIdBodegaOfInventarioListInventario != null) {
                    oldIdBodegaOfInventarioListInventario.getInventarioList().remove(inventarioListInventario);
                    oldIdBodegaOfInventarioListInventario = em.merge(oldIdBodegaOfInventarioListInventario);
                }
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

    public void edit(Bodega bodega) throws NonexistentEntityException, RollbackFailureException, Exception {
        EntityManager em = null;
        try {
            utx.begin();
            em = getEntityManager();
            Bodega persistentBodega = em.find(Bodega.class, bodega.getIdBodega());
            List<ProductoPorProveedor> productoPorProveedorListOld = persistentBodega.getProductoPorProveedorList();
            List<ProductoPorProveedor> productoPorProveedorListNew = bodega.getProductoPorProveedorList();
            List<Detalle> detalleListOld = persistentBodega.getDetalleList();
            List<Detalle> detalleListNew = bodega.getDetalleList();
            List<Inventario> inventarioListOld = persistentBodega.getInventarioList();
            List<Inventario> inventarioListNew = bodega.getInventarioList();
            List<ProductoPorProveedor> attachedProductoPorProveedorListNew = new ArrayList<ProductoPorProveedor>();
            for (ProductoPorProveedor productoPorProveedorListNewProductoPorProveedorToAttach : productoPorProveedorListNew) {
                productoPorProveedorListNewProductoPorProveedorToAttach = em.getReference(productoPorProveedorListNewProductoPorProveedorToAttach.getClass(), productoPorProveedorListNewProductoPorProveedorToAttach.getIdProdProv());
                attachedProductoPorProveedorListNew.add(productoPorProveedorListNewProductoPorProveedorToAttach);
            }
            productoPorProveedorListNew = attachedProductoPorProveedorListNew;
            bodega.setProductoPorProveedorList(productoPorProveedorListNew);
            List<Detalle> attachedDetalleListNew = new ArrayList<Detalle>();
            for (Detalle detalleListNewDetalleToAttach : detalleListNew) {
                detalleListNewDetalleToAttach = em.getReference(detalleListNewDetalleToAttach.getClass(), detalleListNewDetalleToAttach.getIdDetalle());
                attachedDetalleListNew.add(detalleListNewDetalleToAttach);
            }
            detalleListNew = attachedDetalleListNew;
            bodega.setDetalleList(detalleListNew);
            List<Inventario> attachedInventarioListNew = new ArrayList<Inventario>();
            for (Inventario inventarioListNewInventarioToAttach : inventarioListNew) {
                inventarioListNewInventarioToAttach = em.getReference(inventarioListNewInventarioToAttach.getClass(), inventarioListNewInventarioToAttach.getIdInventario());
                attachedInventarioListNew.add(inventarioListNewInventarioToAttach);
            }
            inventarioListNew = attachedInventarioListNew;
            bodega.setInventarioList(inventarioListNew);
            bodega = em.merge(bodega);
            for (ProductoPorProveedor productoPorProveedorListOldProductoPorProveedor : productoPorProveedorListOld) {
                if (!productoPorProveedorListNew.contains(productoPorProveedorListOldProductoPorProveedor)) {
                    productoPorProveedorListOldProductoPorProveedor.setIdBodega(null);
                    productoPorProveedorListOldProductoPorProveedor = em.merge(productoPorProveedorListOldProductoPorProveedor);
                }
            }
            for (ProductoPorProveedor productoPorProveedorListNewProductoPorProveedor : productoPorProveedorListNew) {
                if (!productoPorProveedorListOld.contains(productoPorProveedorListNewProductoPorProveedor)) {
                    Bodega oldIdBodegaOfProductoPorProveedorListNewProductoPorProveedor = productoPorProveedorListNewProductoPorProveedor.getIdBodega();
                    productoPorProveedorListNewProductoPorProveedor.setIdBodega(bodega);
                    productoPorProveedorListNewProductoPorProveedor = em.merge(productoPorProveedorListNewProductoPorProveedor);
                    if (oldIdBodegaOfProductoPorProveedorListNewProductoPorProveedor != null && !oldIdBodegaOfProductoPorProveedorListNewProductoPorProveedor.equals(bodega)) {
                        oldIdBodegaOfProductoPorProveedorListNewProductoPorProveedor.getProductoPorProveedorList().remove(productoPorProveedorListNewProductoPorProveedor);
                        oldIdBodegaOfProductoPorProveedorListNewProductoPorProveedor = em.merge(oldIdBodegaOfProductoPorProveedorListNewProductoPorProveedor);
                    }
                }
            }
            for (Detalle detalleListOldDetalle : detalleListOld) {
                if (!detalleListNew.contains(detalleListOldDetalle)) {
                    detalleListOldDetalle.setIdBodega(null);
                    detalleListOldDetalle = em.merge(detalleListOldDetalle);
                }
            }
            for (Detalle detalleListNewDetalle : detalleListNew) {
                if (!detalleListOld.contains(detalleListNewDetalle)) {
                    Bodega oldIdBodegaOfDetalleListNewDetalle = detalleListNewDetalle.getIdBodega();
                    detalleListNewDetalle.setIdBodega(bodega);
                    detalleListNewDetalle = em.merge(detalleListNewDetalle);
                    if (oldIdBodegaOfDetalleListNewDetalle != null && !oldIdBodegaOfDetalleListNewDetalle.equals(bodega)) {
                        oldIdBodegaOfDetalleListNewDetalle.getDetalleList().remove(detalleListNewDetalle);
                        oldIdBodegaOfDetalleListNewDetalle = em.merge(oldIdBodegaOfDetalleListNewDetalle);
                    }
                }
            }
            for (Inventario inventarioListOldInventario : inventarioListOld) {
                if (!inventarioListNew.contains(inventarioListOldInventario)) {
                    inventarioListOldInventario.setIdBodega(null);
                    inventarioListOldInventario = em.merge(inventarioListOldInventario);
                }
            }
            for (Inventario inventarioListNewInventario : inventarioListNew) {
                if (!inventarioListOld.contains(inventarioListNewInventario)) {
                    Bodega oldIdBodegaOfInventarioListNewInventario = inventarioListNewInventario.getIdBodega();
                    inventarioListNewInventario.setIdBodega(bodega);
                    inventarioListNewInventario = em.merge(inventarioListNewInventario);
                    if (oldIdBodegaOfInventarioListNewInventario != null && !oldIdBodegaOfInventarioListNewInventario.equals(bodega)) {
                        oldIdBodegaOfInventarioListNewInventario.getInventarioList().remove(inventarioListNewInventario);
                        oldIdBodegaOfInventarioListNewInventario = em.merge(oldIdBodegaOfInventarioListNewInventario);
                    }
                }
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
                Integer id = bodega.getIdBodega();
                if (findBodega(id) == null) {
                    throw new NonexistentEntityException("The bodega with id " + id + " no longer exists.");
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
            Bodega bodega;
            try {
                bodega = em.getReference(Bodega.class, id);
                bodega.getIdBodega();
            } catch (EntityNotFoundException enfe) {
                throw new NonexistentEntityException("The bodega with id " + id + " no longer exists.", enfe);
            }
            List<ProductoPorProveedor> productoPorProveedorList = bodega.getProductoPorProveedorList();
            for (ProductoPorProveedor productoPorProveedorListProductoPorProveedor : productoPorProveedorList) {
                productoPorProveedorListProductoPorProveedor.setIdBodega(null);
                productoPorProveedorListProductoPorProveedor = em.merge(productoPorProveedorListProductoPorProveedor);
            }
            List<Detalle> detalleList = bodega.getDetalleList();
            for (Detalle detalleListDetalle : detalleList) {
                detalleListDetalle.setIdBodega(null);
                detalleListDetalle = em.merge(detalleListDetalle);
            }
            List<Inventario> inventarioList = bodega.getInventarioList();
            for (Inventario inventarioListInventario : inventarioList) {
                inventarioListInventario.setIdBodega(null);
                inventarioListInventario = em.merge(inventarioListInventario);
            }
            em.remove(bodega);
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

    public List<Bodega> findBodegaEntities() {
        return findBodegaEntities(true, -1, -1);
    }

    public List<Bodega> findBodegaEntities(int maxResults, int firstResult) {
        return findBodegaEntities(false, maxResults, firstResult);
    }

    private List<Bodega> findBodegaEntities(boolean all, int maxResults, int firstResult) {
        EntityManager em = getEntityManager();
        try {
            CriteriaQuery cq = em.getCriteriaBuilder().createQuery();
            cq.select(cq.from(Bodega.class));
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

    public Bodega findBodega(Integer id) {
        EntityManager em = getEntityManager();
        try {
            return em.find(Bodega.class, id);
        } finally {
            em.close();
        }
    }

    public int getBodegaCount() {
        EntityManager em = getEntityManager();
        try {
            CriteriaQuery cq = em.getCriteriaBuilder().createQuery();
            Root<Bodega> rt = cq.from(Bodega.class);
            cq.select(em.getCriteriaBuilder().count(rt));
            Query q = em.createQuery(cq);
            return ((Long) q.getSingleResult()).intValue();
        } finally {
            em.close();
        }
    }
    
}
