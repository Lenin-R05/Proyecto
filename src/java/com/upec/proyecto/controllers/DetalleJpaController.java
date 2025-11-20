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
import com.upec.proyecto.model.Carrito;
import com.upec.proyecto.model.Detalle;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.transaction.UserTransaction;
import java.util.List;

/**
 *
 * @author User
 */
public class DetalleJpaController implements Serializable {

    public DetalleJpaController(UserTransaction utx, EntityManagerFactory emf) {
        this.utx = utx;
        this.emf = emf;
    }
    private UserTransaction utx = null;
    private EntityManagerFactory emf = null;

    public EntityManager getEntityManager() {
        return emf.createEntityManager();
    }

    public void create(Detalle detalle) throws RollbackFailureException, Exception {
        EntityManager em = null;
        try {
            utx.begin();
            em = getEntityManager();
            Bodega idBodega = detalle.getIdBodega();
            if (idBodega != null) {
                idBodega = em.getReference(idBodega.getClass(), idBodega.getIdBodega());
                detalle.setIdBodega(idBodega);
            }
            Carrito idCarrito = detalle.getIdCarrito();
            if (idCarrito != null) {
                idCarrito = em.getReference(idCarrito.getClass(), idCarrito.getIdCarrito());
                detalle.setIdCarrito(idCarrito);
            }
            em.persist(detalle);
            if (idBodega != null) {
                idBodega.getDetalleList().add(detalle);
                idBodega = em.merge(idBodega);
            }
            if (idCarrito != null) {
                idCarrito.getDetalleList().add(detalle);
                idCarrito = em.merge(idCarrito);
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

    public void edit(Detalle detalle) throws NonexistentEntityException, RollbackFailureException, Exception {
        EntityManager em = null;
        try {
            utx.begin();
            em = getEntityManager();
            Detalle persistentDetalle = em.find(Detalle.class, detalle.getIdDetalle());
            Bodega idBodegaOld = persistentDetalle.getIdBodega();
            Bodega idBodegaNew = detalle.getIdBodega();
            Carrito idCarritoOld = persistentDetalle.getIdCarrito();
            Carrito idCarritoNew = detalle.getIdCarrito();
            if (idBodegaNew != null) {
                idBodegaNew = em.getReference(idBodegaNew.getClass(), idBodegaNew.getIdBodega());
                detalle.setIdBodega(idBodegaNew);
            }
            if (idCarritoNew != null) {
                idCarritoNew = em.getReference(idCarritoNew.getClass(), idCarritoNew.getIdCarrito());
                detalle.setIdCarrito(idCarritoNew);
            }
            detalle = em.merge(detalle);
            if (idBodegaOld != null && !idBodegaOld.equals(idBodegaNew)) {
                idBodegaOld.getDetalleList().remove(detalle);
                idBodegaOld = em.merge(idBodegaOld);
            }
            if (idBodegaNew != null && !idBodegaNew.equals(idBodegaOld)) {
                idBodegaNew.getDetalleList().add(detalle);
                idBodegaNew = em.merge(idBodegaNew);
            }
            if (idCarritoOld != null && !idCarritoOld.equals(idCarritoNew)) {
                idCarritoOld.getDetalleList().remove(detalle);
                idCarritoOld = em.merge(idCarritoOld);
            }
            if (idCarritoNew != null && !idCarritoNew.equals(idCarritoOld)) {
                idCarritoNew.getDetalleList().add(detalle);
                idCarritoNew = em.merge(idCarritoNew);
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
                Integer id = detalle.getIdDetalle();
                if (findDetalle(id) == null) {
                    throw new NonexistentEntityException("The detalle with id " + id + " no longer exists.");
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
            Detalle detalle;
            try {
                detalle = em.getReference(Detalle.class, id);
                detalle.getIdDetalle();
            } catch (EntityNotFoundException enfe) {
                throw new NonexistentEntityException("The detalle with id " + id + " no longer exists.", enfe);
            }
            Bodega idBodega = detalle.getIdBodega();
            if (idBodega != null) {
                idBodega.getDetalleList().remove(detalle);
                idBodega = em.merge(idBodega);
            }
            Carrito idCarrito = detalle.getIdCarrito();
            if (idCarrito != null) {
                idCarrito.getDetalleList().remove(detalle);
                idCarrito = em.merge(idCarrito);
            }
            em.remove(detalle);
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

    public List<Detalle> findDetalleEntities() {
        return findDetalleEntities(true, -1, -1);
    }

    public List<Detalle> findDetalleEntities(int maxResults, int firstResult) {
        return findDetalleEntities(false, maxResults, firstResult);
    }

    private List<Detalle> findDetalleEntities(boolean all, int maxResults, int firstResult) {
        EntityManager em = getEntityManager();
        try {
            CriteriaQuery cq = em.getCriteriaBuilder().createQuery();
            cq.select(cq.from(Detalle.class));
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

    public Detalle findDetalle(Integer id) {
        EntityManager em = getEntityManager();
        try {
            return em.find(Detalle.class, id);
        } finally {
            em.close();
        }
    }

    public int getDetalleCount() {
        EntityManager em = getEntityManager();
        try {
            CriteriaQuery cq = em.getCriteriaBuilder().createQuery();
            Root<Detalle> rt = cq.from(Detalle.class);
            cq.select(em.getCriteriaBuilder().count(rt));
            Query q = em.createQuery(cq);
            return ((Long) q.getSingleResult()).intValue();
        } finally {
            em.close();
        }
    }
    
}
