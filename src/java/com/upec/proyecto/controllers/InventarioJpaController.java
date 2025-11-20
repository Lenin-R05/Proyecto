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
import com.upec.proyecto.model.Ingresos;
import java.util.ArrayList;
import java.util.List;
import com.upec.proyecto.model.Egresos;
import com.upec.proyecto.model.Inventario;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.transaction.UserTransaction;

/**
 *
 * @author User
 */
public class InventarioJpaController implements Serializable {

    public InventarioJpaController(UserTransaction utx, EntityManagerFactory emf) {
        this.utx = utx;
        this.emf = emf;
    }
    private UserTransaction utx = null;
    private EntityManagerFactory emf = null;

    public EntityManager getEntityManager() {
        return emf.createEntityManager();
    }

    public void create(Inventario inventario) throws RollbackFailureException, Exception {
        if (inventario.getIngresosList() == null) {
            inventario.setIngresosList(new ArrayList<Ingresos>());
        }
        if (inventario.getEgresosList() == null) {
            inventario.setEgresosList(new ArrayList<Egresos>());
        }
        EntityManager em = null;
        try {
            utx.begin();
            em = getEntityManager();
            Bodega idBodega = inventario.getIdBodega();
            if (idBodega != null) {
                idBodega = em.getReference(idBodega.getClass(), idBodega.getIdBodega());
                inventario.setIdBodega(idBodega);
            }
            List<Ingresos> attachedIngresosList = new ArrayList<Ingresos>();
            for (Ingresos ingresosListIngresosToAttach : inventario.getIngresosList()) {
                ingresosListIngresosToAttach = em.getReference(ingresosListIngresosToAttach.getClass(), ingresosListIngresosToAttach.getIdIngreso());
                attachedIngresosList.add(ingresosListIngresosToAttach);
            }
            inventario.setIngresosList(attachedIngresosList);
            List<Egresos> attachedEgresosList = new ArrayList<Egresos>();
            for (Egresos egresosListEgresosToAttach : inventario.getEgresosList()) {
                egresosListEgresosToAttach = em.getReference(egresosListEgresosToAttach.getClass(), egresosListEgresosToAttach.getIdEgreso());
                attachedEgresosList.add(egresosListEgresosToAttach);
            }
            inventario.setEgresosList(attachedEgresosList);
            em.persist(inventario);
            if (idBodega != null) {
                idBodega.getInventarioList().add(inventario);
                idBodega = em.merge(idBodega);
            }
            for (Ingresos ingresosListIngresos : inventario.getIngresosList()) {
                Inventario oldIdInventarioOfIngresosListIngresos = ingresosListIngresos.getIdInventario();
                ingresosListIngresos.setIdInventario(inventario);
                ingresosListIngresos = em.merge(ingresosListIngresos);
                if (oldIdInventarioOfIngresosListIngresos != null) {
                    oldIdInventarioOfIngresosListIngresos.getIngresosList().remove(ingresosListIngresos);
                    oldIdInventarioOfIngresosListIngresos = em.merge(oldIdInventarioOfIngresosListIngresos);
                }
            }
            for (Egresos egresosListEgresos : inventario.getEgresosList()) {
                Inventario oldIdInventarioOfEgresosListEgresos = egresosListEgresos.getIdInventario();
                egresosListEgresos.setIdInventario(inventario);
                egresosListEgresos = em.merge(egresosListEgresos);
                if (oldIdInventarioOfEgresosListEgresos != null) {
                    oldIdInventarioOfEgresosListEgresos.getEgresosList().remove(egresosListEgresos);
                    oldIdInventarioOfEgresosListEgresos = em.merge(oldIdInventarioOfEgresosListEgresos);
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

    public void edit(Inventario inventario) throws NonexistentEntityException, RollbackFailureException, Exception {
        EntityManager em = null;
        try {
            utx.begin();
            em = getEntityManager();
            Inventario persistentInventario = em.find(Inventario.class, inventario.getIdInventario());
            Bodega idBodegaOld = persistentInventario.getIdBodega();
            Bodega idBodegaNew = inventario.getIdBodega();
            List<Ingresos> ingresosListOld = persistentInventario.getIngresosList();
            List<Ingresos> ingresosListNew = inventario.getIngresosList();
            List<Egresos> egresosListOld = persistentInventario.getEgresosList();
            List<Egresos> egresosListNew = inventario.getEgresosList();
            if (idBodegaNew != null) {
                idBodegaNew = em.getReference(idBodegaNew.getClass(), idBodegaNew.getIdBodega());
                inventario.setIdBodega(idBodegaNew);
            }
            List<Ingresos> attachedIngresosListNew = new ArrayList<Ingresos>();
            for (Ingresos ingresosListNewIngresosToAttach : ingresosListNew) {
                ingresosListNewIngresosToAttach = em.getReference(ingresosListNewIngresosToAttach.getClass(), ingresosListNewIngresosToAttach.getIdIngreso());
                attachedIngresosListNew.add(ingresosListNewIngresosToAttach);
            }
            ingresosListNew = attachedIngresosListNew;
            inventario.setIngresosList(ingresosListNew);
            List<Egresos> attachedEgresosListNew = new ArrayList<Egresos>();
            for (Egresos egresosListNewEgresosToAttach : egresosListNew) {
                egresosListNewEgresosToAttach = em.getReference(egresosListNewEgresosToAttach.getClass(), egresosListNewEgresosToAttach.getIdEgreso());
                attachedEgresosListNew.add(egresosListNewEgresosToAttach);
            }
            egresosListNew = attachedEgresosListNew;
            inventario.setEgresosList(egresosListNew);
            inventario = em.merge(inventario);
            if (idBodegaOld != null && !idBodegaOld.equals(idBodegaNew)) {
                idBodegaOld.getInventarioList().remove(inventario);
                idBodegaOld = em.merge(idBodegaOld);
            }
            if (idBodegaNew != null && !idBodegaNew.equals(idBodegaOld)) {
                idBodegaNew.getInventarioList().add(inventario);
                idBodegaNew = em.merge(idBodegaNew);
            }
            for (Ingresos ingresosListOldIngresos : ingresosListOld) {
                if (!ingresosListNew.contains(ingresosListOldIngresos)) {
                    ingresosListOldIngresos.setIdInventario(null);
                    ingresosListOldIngresos = em.merge(ingresosListOldIngresos);
                }
            }
            for (Ingresos ingresosListNewIngresos : ingresosListNew) {
                if (!ingresosListOld.contains(ingresosListNewIngresos)) {
                    Inventario oldIdInventarioOfIngresosListNewIngresos = ingresosListNewIngresos.getIdInventario();
                    ingresosListNewIngresos.setIdInventario(inventario);
                    ingresosListNewIngresos = em.merge(ingresosListNewIngresos);
                    if (oldIdInventarioOfIngresosListNewIngresos != null && !oldIdInventarioOfIngresosListNewIngresos.equals(inventario)) {
                        oldIdInventarioOfIngresosListNewIngresos.getIngresosList().remove(ingresosListNewIngresos);
                        oldIdInventarioOfIngresosListNewIngresos = em.merge(oldIdInventarioOfIngresosListNewIngresos);
                    }
                }
            }
            for (Egresos egresosListOldEgresos : egresosListOld) {
                if (!egresosListNew.contains(egresosListOldEgresos)) {
                    egresosListOldEgresos.setIdInventario(null);
                    egresosListOldEgresos = em.merge(egresosListOldEgresos);
                }
            }
            for (Egresos egresosListNewEgresos : egresosListNew) {
                if (!egresosListOld.contains(egresosListNewEgresos)) {
                    Inventario oldIdInventarioOfEgresosListNewEgresos = egresosListNewEgresos.getIdInventario();
                    egresosListNewEgresos.setIdInventario(inventario);
                    egresosListNewEgresos = em.merge(egresosListNewEgresos);
                    if (oldIdInventarioOfEgresosListNewEgresos != null && !oldIdInventarioOfEgresosListNewEgresos.equals(inventario)) {
                        oldIdInventarioOfEgresosListNewEgresos.getEgresosList().remove(egresosListNewEgresos);
                        oldIdInventarioOfEgresosListNewEgresos = em.merge(oldIdInventarioOfEgresosListNewEgresos);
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
                Integer id = inventario.getIdInventario();
                if (findInventario(id) == null) {
                    throw new NonexistentEntityException("The inventario with id " + id + " no longer exists.");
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
            Inventario inventario;
            try {
                inventario = em.getReference(Inventario.class, id);
                inventario.getIdInventario();
            } catch (EntityNotFoundException enfe) {
                throw new NonexistentEntityException("The inventario with id " + id + " no longer exists.", enfe);
            }
            Bodega idBodega = inventario.getIdBodega();
            if (idBodega != null) {
                idBodega.getInventarioList().remove(inventario);
                idBodega = em.merge(idBodega);
            }
            List<Ingresos> ingresosList = inventario.getIngresosList();
            for (Ingresos ingresosListIngresos : ingresosList) {
                ingresosListIngresos.setIdInventario(null);
                ingresosListIngresos = em.merge(ingresosListIngresos);
            }
            List<Egresos> egresosList = inventario.getEgresosList();
            for (Egresos egresosListEgresos : egresosList) {
                egresosListEgresos.setIdInventario(null);
                egresosListEgresos = em.merge(egresosListEgresos);
            }
            em.remove(inventario);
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

    public List<Inventario> findInventarioEntities() {
        return findInventarioEntities(true, -1, -1);
    }

    public List<Inventario> findInventarioEntities(int maxResults, int firstResult) {
        return findInventarioEntities(false, maxResults, firstResult);
    }

    private List<Inventario> findInventarioEntities(boolean all, int maxResults, int firstResult) {
        EntityManager em = getEntityManager();
        try {
            CriteriaQuery cq = em.getCriteriaBuilder().createQuery();
            cq.select(cq.from(Inventario.class));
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

    public Inventario findInventario(Integer id) {
        EntityManager em = getEntityManager();
        try {
            return em.find(Inventario.class, id);
        } finally {
            em.close();
        }
    }

    public int getInventarioCount() {
        EntityManager em = getEntityManager();
        try {
            CriteriaQuery cq = em.getCriteriaBuilder().createQuery();
            Root<Inventario> rt = cq.from(Inventario.class);
            cq.select(em.getCriteriaBuilder().count(rt));
            Query q = em.createQuery(cq);
            return ((Long) q.getSingleResult()).intValue();
        } finally {
            em.close();
        }
    }
    
}
