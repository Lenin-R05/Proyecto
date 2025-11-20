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
import com.upec.proyecto.model.Ingresos;
import java.util.ArrayList;
import java.util.List;
import com.upec.proyecto.model.Egresos;
import com.upec.proyecto.model.Empleado;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.transaction.UserTransaction;

/**
 *
 * @author User
 */
public class EmpleadoJpaController implements Serializable {

    public EmpleadoJpaController(UserTransaction utx, EntityManagerFactory emf) {
        this.utx = utx;
        this.emf = emf;
    }
    private UserTransaction utx = null;
    private EntityManagerFactory emf = null;

    public EntityManager getEntityManager() {
        return emf.createEntityManager();
    }

    public void create(Empleado empleado) throws RollbackFailureException, Exception {
        if (empleado.getIngresosList() == null) {
            empleado.setIngresosList(new ArrayList<Ingresos>());
        }
        if (empleado.getEgresosList() == null) {
            empleado.setEgresosList(new ArrayList<Egresos>());
        }
        EntityManager em = null;
        try {
            utx.begin();
            em = getEntityManager();
            List<Ingresos> attachedIngresosList = new ArrayList<Ingresos>();
            for (Ingresos ingresosListIngresosToAttach : empleado.getIngresosList()) {
                ingresosListIngresosToAttach = em.getReference(ingresosListIngresosToAttach.getClass(), ingresosListIngresosToAttach.getIdIngreso());
                attachedIngresosList.add(ingresosListIngresosToAttach);
            }
            empleado.setIngresosList(attachedIngresosList);
            List<Egresos> attachedEgresosList = new ArrayList<Egresos>();
            for (Egresos egresosListEgresosToAttach : empleado.getEgresosList()) {
                egresosListEgresosToAttach = em.getReference(egresosListEgresosToAttach.getClass(), egresosListEgresosToAttach.getIdEgreso());
                attachedEgresosList.add(egresosListEgresosToAttach);
            }
            empleado.setEgresosList(attachedEgresosList);
            em.persist(empleado);
            for (Ingresos ingresosListIngresos : empleado.getIngresosList()) {
                Empleado oldIdEmpleadoOfIngresosListIngresos = ingresosListIngresos.getIdEmpleado();
                ingresosListIngresos.setIdEmpleado(empleado);
                ingresosListIngresos = em.merge(ingresosListIngresos);
                if (oldIdEmpleadoOfIngresosListIngresos != null) {
                    oldIdEmpleadoOfIngresosListIngresos.getIngresosList().remove(ingresosListIngresos);
                    oldIdEmpleadoOfIngresosListIngresos = em.merge(oldIdEmpleadoOfIngresosListIngresos);
                }
            }
            for (Egresos egresosListEgresos : empleado.getEgresosList()) {
                Empleado oldIdEmpleadoOfEgresosListEgresos = egresosListEgresos.getIdEmpleado();
                egresosListEgresos.setIdEmpleado(empleado);
                egresosListEgresos = em.merge(egresosListEgresos);
                if (oldIdEmpleadoOfEgresosListEgresos != null) {
                    oldIdEmpleadoOfEgresosListEgresos.getEgresosList().remove(egresosListEgresos);
                    oldIdEmpleadoOfEgresosListEgresos = em.merge(oldIdEmpleadoOfEgresosListEgresos);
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

    public void edit(Empleado empleado) throws NonexistentEntityException, RollbackFailureException, Exception {
        EntityManager em = null;
        try {
            utx.begin();
            em = getEntityManager();
            Empleado persistentEmpleado = em.find(Empleado.class, empleado.getIdEmpleado());
            List<Ingresos> ingresosListOld = persistentEmpleado.getIngresosList();
            List<Ingresos> ingresosListNew = empleado.getIngresosList();
            List<Egresos> egresosListOld = persistentEmpleado.getEgresosList();
            List<Egresos> egresosListNew = empleado.getEgresosList();
            List<Ingresos> attachedIngresosListNew = new ArrayList<Ingresos>();
            for (Ingresos ingresosListNewIngresosToAttach : ingresosListNew) {
                ingresosListNewIngresosToAttach = em.getReference(ingresosListNewIngresosToAttach.getClass(), ingresosListNewIngresosToAttach.getIdIngreso());
                attachedIngresosListNew.add(ingresosListNewIngresosToAttach);
            }
            ingresosListNew = attachedIngresosListNew;
            empleado.setIngresosList(ingresosListNew);
            List<Egresos> attachedEgresosListNew = new ArrayList<Egresos>();
            for (Egresos egresosListNewEgresosToAttach : egresosListNew) {
                egresosListNewEgresosToAttach = em.getReference(egresosListNewEgresosToAttach.getClass(), egresosListNewEgresosToAttach.getIdEgreso());
                attachedEgresosListNew.add(egresosListNewEgresosToAttach);
            }
            egresosListNew = attachedEgresosListNew;
            empleado.setEgresosList(egresosListNew);
            empleado = em.merge(empleado);
            for (Ingresos ingresosListOldIngresos : ingresosListOld) {
                if (!ingresosListNew.contains(ingresosListOldIngresos)) {
                    ingresosListOldIngresos.setIdEmpleado(null);
                    ingresosListOldIngresos = em.merge(ingresosListOldIngresos);
                }
            }
            for (Ingresos ingresosListNewIngresos : ingresosListNew) {
                if (!ingresosListOld.contains(ingresosListNewIngresos)) {
                    Empleado oldIdEmpleadoOfIngresosListNewIngresos = ingresosListNewIngresos.getIdEmpleado();
                    ingresosListNewIngresos.setIdEmpleado(empleado);
                    ingresosListNewIngresos = em.merge(ingresosListNewIngresos);
                    if (oldIdEmpleadoOfIngresosListNewIngresos != null && !oldIdEmpleadoOfIngresosListNewIngresos.equals(empleado)) {
                        oldIdEmpleadoOfIngresosListNewIngresos.getIngresosList().remove(ingresosListNewIngresos);
                        oldIdEmpleadoOfIngresosListNewIngresos = em.merge(oldIdEmpleadoOfIngresosListNewIngresos);
                    }
                }
            }
            for (Egresos egresosListOldEgresos : egresosListOld) {
                if (!egresosListNew.contains(egresosListOldEgresos)) {
                    egresosListOldEgresos.setIdEmpleado(null);
                    egresosListOldEgresos = em.merge(egresosListOldEgresos);
                }
            }
            for (Egresos egresosListNewEgresos : egresosListNew) {
                if (!egresosListOld.contains(egresosListNewEgresos)) {
                    Empleado oldIdEmpleadoOfEgresosListNewEgresos = egresosListNewEgresos.getIdEmpleado();
                    egresosListNewEgresos.setIdEmpleado(empleado);
                    egresosListNewEgresos = em.merge(egresosListNewEgresos);
                    if (oldIdEmpleadoOfEgresosListNewEgresos != null && !oldIdEmpleadoOfEgresosListNewEgresos.equals(empleado)) {
                        oldIdEmpleadoOfEgresosListNewEgresos.getEgresosList().remove(egresosListNewEgresos);
                        oldIdEmpleadoOfEgresosListNewEgresos = em.merge(oldIdEmpleadoOfEgresosListNewEgresos);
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
                Integer id = empleado.getIdEmpleado();
                if (findEmpleado(id) == null) {
                    throw new NonexistentEntityException("The empleado with id " + id + " no longer exists.");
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
            Empleado empleado;
            try {
                empleado = em.getReference(Empleado.class, id);
                empleado.getIdEmpleado();
            } catch (EntityNotFoundException enfe) {
                throw new NonexistentEntityException("The empleado with id " + id + " no longer exists.", enfe);
            }
            List<Ingresos> ingresosList = empleado.getIngresosList();
            for (Ingresos ingresosListIngresos : ingresosList) {
                ingresosListIngresos.setIdEmpleado(null);
                ingresosListIngresos = em.merge(ingresosListIngresos);
            }
            List<Egresos> egresosList = empleado.getEgresosList();
            for (Egresos egresosListEgresos : egresosList) {
                egresosListEgresos.setIdEmpleado(null);
                egresosListEgresos = em.merge(egresosListEgresos);
            }
            em.remove(empleado);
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

    public List<Empleado> findEmpleadoEntities() {
        return findEmpleadoEntities(true, -1, -1);
    }

    public List<Empleado> findEmpleadoEntities(int maxResults, int firstResult) {
        return findEmpleadoEntities(false, maxResults, firstResult);
    }

    private List<Empleado> findEmpleadoEntities(boolean all, int maxResults, int firstResult) {
        EntityManager em = getEntityManager();
        try {
            CriteriaQuery cq = em.getCriteriaBuilder().createQuery();
            cq.select(cq.from(Empleado.class));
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

    public Empleado findEmpleado(Integer id) {
        EntityManager em = getEntityManager();
        try {
            return em.find(Empleado.class, id);
        } finally {
            em.close();
        }
    }

    public int getEmpleadoCount() {
        EntityManager em = getEntityManager();
        try {
            CriteriaQuery cq = em.getCriteriaBuilder().createQuery();
            Root<Empleado> rt = cq.from(Empleado.class);
            cq.select(em.getCriteriaBuilder().count(rt));
            Query q = em.createQuery(cq);
            return ((Long) q.getSingleResult()).intValue();
        } finally {
            em.close();
        }
    }
    
}
