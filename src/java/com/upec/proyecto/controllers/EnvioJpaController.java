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
import com.upec.proyecto.model.Carrito;
import com.upec.proyecto.model.Direccion;
import com.upec.proyecto.model.Envio;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.transaction.UserTransaction;
import java.util.List;

/**
 *
 * @author User
 */
public class EnvioJpaController implements Serializable {

    public EnvioJpaController(UserTransaction utx, EntityManagerFactory emf) {
        this.utx = utx;
        this.emf = emf;
    }
    private UserTransaction utx = null;
    private EntityManagerFactory emf = null;

    public EntityManager getEntityManager() {
        return emf.createEntityManager();
    }

    public void create(Envio envio) throws RollbackFailureException, Exception {
        EntityManager em = null;
        try {
            utx.begin();
            em = getEntityManager();
            Carrito idCarrito = envio.getIdCarrito();
            if (idCarrito != null) {
                idCarrito = em.getReference(idCarrito.getClass(), idCarrito.getIdCarrito());
                envio.setIdCarrito(idCarrito);
            }
            Direccion idDireccion = envio.getIdDireccion();
            if (idDireccion != null) {
                idDireccion = em.getReference(idDireccion.getClass(), idDireccion.getIdDireccion());
                envio.setIdDireccion(idDireccion);
            }
            em.persist(envio);
            if (idCarrito != null) {
                idCarrito.getEnvioList().add(envio);
                idCarrito = em.merge(idCarrito);
            }
            if (idDireccion != null) {
                idDireccion.getEnvioList().add(envio);
                idDireccion = em.merge(idDireccion);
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

    public void edit(Envio envio) throws NonexistentEntityException, RollbackFailureException, Exception {
        EntityManager em = null;
        try {
            utx.begin();
            em = getEntityManager();
            Envio persistentEnvio = em.find(Envio.class, envio.getIdEnvio());
            Carrito idCarritoOld = persistentEnvio.getIdCarrito();
            Carrito idCarritoNew = envio.getIdCarrito();
            Direccion idDireccionOld = persistentEnvio.getIdDireccion();
            Direccion idDireccionNew = envio.getIdDireccion();
            if (idCarritoNew != null) {
                idCarritoNew = em.getReference(idCarritoNew.getClass(), idCarritoNew.getIdCarrito());
                envio.setIdCarrito(idCarritoNew);
            }
            if (idDireccionNew != null) {
                idDireccionNew = em.getReference(idDireccionNew.getClass(), idDireccionNew.getIdDireccion());
                envio.setIdDireccion(idDireccionNew);
            }
            envio = em.merge(envio);
            if (idCarritoOld != null && !idCarritoOld.equals(idCarritoNew)) {
                idCarritoOld.getEnvioList().remove(envio);
                idCarritoOld = em.merge(idCarritoOld);
            }
            if (idCarritoNew != null && !idCarritoNew.equals(idCarritoOld)) {
                idCarritoNew.getEnvioList().add(envio);
                idCarritoNew = em.merge(idCarritoNew);
            }
            if (idDireccionOld != null && !idDireccionOld.equals(idDireccionNew)) {
                idDireccionOld.getEnvioList().remove(envio);
                idDireccionOld = em.merge(idDireccionOld);
            }
            if (idDireccionNew != null && !idDireccionNew.equals(idDireccionOld)) {
                idDireccionNew.getEnvioList().add(envio);
                idDireccionNew = em.merge(idDireccionNew);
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
                Integer id = envio.getIdEnvio();
                if (findEnvio(id) == null) {
                    throw new NonexistentEntityException("The envio with id " + id + " no longer exists.");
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
            Envio envio;
            try {
                envio = em.getReference(Envio.class, id);
                envio.getIdEnvio();
            } catch (EntityNotFoundException enfe) {
                throw new NonexistentEntityException("The envio with id " + id + " no longer exists.", enfe);
            }
            Carrito idCarrito = envio.getIdCarrito();
            if (idCarrito != null) {
                idCarrito.getEnvioList().remove(envio);
                idCarrito = em.merge(idCarrito);
            }
            Direccion idDireccion = envio.getIdDireccion();
            if (idDireccion != null) {
                idDireccion.getEnvioList().remove(envio);
                idDireccion = em.merge(idDireccion);
            }
            em.remove(envio);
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

    public List<Envio> findEnvioEntities() {
        return findEnvioEntities(true, -1, -1);
    }

    public List<Envio> findEnvioEntities(int maxResults, int firstResult) {
        return findEnvioEntities(false, maxResults, firstResult);
    }

    private List<Envio> findEnvioEntities(boolean all, int maxResults, int firstResult) {
        EntityManager em = getEntityManager();
        try {
            CriteriaQuery cq = em.getCriteriaBuilder().createQuery();
            cq.select(cq.from(Envio.class));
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

    public Envio findEnvio(Integer id) {
        EntityManager em = getEntityManager();
        try {
            return em.find(Envio.class, id);
        } finally {
            em.close();
        }
    }

    public int getEnvioCount() {
        EntityManager em = getEntityManager();
        try {
            CriteriaQuery cq = em.getCriteriaBuilder().createQuery();
            Root<Envio> rt = cq.from(Envio.class);
            cq.select(em.getCriteriaBuilder().count(rt));
            Query q = em.createQuery(cq);
            return ((Long) q.getSingleResult()).intValue();
        } finally {
            em.close();
        }
    }
    
}
