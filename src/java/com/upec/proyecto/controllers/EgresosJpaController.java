/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.upec.proyecto.controllers;

import com.upec.proyecto.controllers.exceptions.NonexistentEntityException;
import com.upec.proyecto.controllers.exceptions.RollbackFailureException;
import com.upec.proyecto.model.Egresos;
import java.io.Serializable;
import jakarta.persistence.Query;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import com.upec.proyecto.model.Empleado;
import com.upec.proyecto.model.Inventario;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.transaction.UserTransaction;
import java.util.List;

/**
 *
 * @author User
 */
public class EgresosJpaController implements Serializable {

    public EgresosJpaController(UserTransaction utx, EntityManagerFactory emf) {
        this.utx = utx;
        this.emf = emf;
    }
    private UserTransaction utx = null;
    private EntityManagerFactory emf = null;

    public EntityManager getEntityManager() {
        return emf.createEntityManager();
    }

    public void create(Egresos egresos) throws RollbackFailureException, Exception {
        EntityManager em = null;
        try {
            utx.begin();
            em = getEntityManager();
            Empleado idEmpleado = egresos.getIdEmpleado();
            if (idEmpleado != null) {
                idEmpleado = em.getReference(idEmpleado.getClass(), idEmpleado.getIdEmpleado());
                egresos.setIdEmpleado(idEmpleado);
            }
            Inventario idInventario = egresos.getIdInventario();
            if (idInventario != null) {
                idInventario = em.getReference(idInventario.getClass(), idInventario.getIdInventario());
                egresos.setIdInventario(idInventario);
            }
            em.persist(egresos);
            if (idEmpleado != null) {
                idEmpleado.getEgresosList().add(egresos);
                idEmpleado = em.merge(idEmpleado);
            }
            if (idInventario != null) {
                idInventario.getEgresosList().add(egresos);
                idInventario = em.merge(idInventario);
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

    public void edit(Egresos egresos) throws NonexistentEntityException, RollbackFailureException, Exception {
        EntityManager em = null;
        try {
            utx.begin();
            em = getEntityManager();
            Egresos persistentEgresos = em.find(Egresos.class, egresos.getIdEgreso());
            Empleado idEmpleadoOld = persistentEgresos.getIdEmpleado();
            Empleado idEmpleadoNew = egresos.getIdEmpleado();
            Inventario idInventarioOld = persistentEgresos.getIdInventario();
            Inventario idInventarioNew = egresos.getIdInventario();
            if (idEmpleadoNew != null) {
                idEmpleadoNew = em.getReference(idEmpleadoNew.getClass(), idEmpleadoNew.getIdEmpleado());
                egresos.setIdEmpleado(idEmpleadoNew);
            }
            if (idInventarioNew != null) {
                idInventarioNew = em.getReference(idInventarioNew.getClass(), idInventarioNew.getIdInventario());
                egresos.setIdInventario(idInventarioNew);
            }
            egresos = em.merge(egresos);
            if (idEmpleadoOld != null && !idEmpleadoOld.equals(idEmpleadoNew)) {
                idEmpleadoOld.getEgresosList().remove(egresos);
                idEmpleadoOld = em.merge(idEmpleadoOld);
            }
            if (idEmpleadoNew != null && !idEmpleadoNew.equals(idEmpleadoOld)) {
                idEmpleadoNew.getEgresosList().add(egresos);
                idEmpleadoNew = em.merge(idEmpleadoNew);
            }
            if (idInventarioOld != null && !idInventarioOld.equals(idInventarioNew)) {
                idInventarioOld.getEgresosList().remove(egresos);
                idInventarioOld = em.merge(idInventarioOld);
            }
            if (idInventarioNew != null && !idInventarioNew.equals(idInventarioOld)) {
                idInventarioNew.getEgresosList().add(egresos);
                idInventarioNew = em.merge(idInventarioNew);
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
                Integer id = egresos.getIdEgreso();
                if (findEgresos(id) == null) {
                    throw new NonexistentEntityException("The egresos with id " + id + " no longer exists.");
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
            Egresos egresos;
            try {
                egresos = em.getReference(Egresos.class, id);
                egresos.getIdEgreso();
            } catch (EntityNotFoundException enfe) {
                throw new NonexistentEntityException("The egresos with id " + id + " no longer exists.", enfe);
            }
            Empleado idEmpleado = egresos.getIdEmpleado();
            if (idEmpleado != null) {
                idEmpleado.getEgresosList().remove(egresos);
                idEmpleado = em.merge(idEmpleado);
            }
            Inventario idInventario = egresos.getIdInventario();
            if (idInventario != null) {
                idInventario.getEgresosList().remove(egresos);
                idInventario = em.merge(idInventario);
            }
            em.remove(egresos);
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

    public List<Egresos> findEgresosEntities() {
        return findEgresosEntities(true, -1, -1);
    }

    public List<Egresos> findEgresosEntities(int maxResults, int firstResult) {
        return findEgresosEntities(false, maxResults, firstResult);
    }

    private List<Egresos> findEgresosEntities(boolean all, int maxResults, int firstResult) {
        EntityManager em = getEntityManager();
        try {
            CriteriaQuery cq = em.getCriteriaBuilder().createQuery();
            cq.select(cq.from(Egresos.class));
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

    public Egresos findEgresos(Integer id) {
        EntityManager em = getEntityManager();
        try {
            return em.find(Egresos.class, id);
        } finally {
            em.close();
        }
    }

    public int getEgresosCount() {
        EntityManager em = getEntityManager();
        try {
            CriteriaQuery cq = em.getCriteriaBuilder().createQuery();
            Root<Egresos> rt = cq.from(Egresos.class);
            cq.select(em.getCriteriaBuilder().count(rt));
            Query q = em.createQuery(cq);
            return ((Long) q.getSingleResult()).intValue();
        } finally {
            em.close();
        }
    }
    
}
