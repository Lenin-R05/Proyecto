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
import com.upec.proyecto.model.Ciudad;
import com.upec.proyecto.model.Cliente;
import com.upec.proyecto.model.Direccion;
import com.upec.proyecto.model.Envio;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.transaction.UserTransaction;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author User
 */
public class DireccionJpaController implements Serializable {

    public DireccionJpaController(UserTransaction utx, EntityManagerFactory emf) {
        this.utx = utx;
        this.emf = emf;
    }
    private UserTransaction utx = null;
    private EntityManagerFactory emf = null;

    public EntityManager getEntityManager() {
        return emf.createEntityManager();
    }

    public void create(Direccion direccion) throws RollbackFailureException, Exception {
        if (direccion.getEnvioList() == null) {
            direccion.setEnvioList(new ArrayList<Envio>());
        }
        EntityManager em = null;
        try {
            utx.begin();
            em = getEntityManager();
            Ciudad idCiudad = direccion.getIdCiudad();
            if (idCiudad != null) {
                idCiudad = em.getReference(idCiudad.getClass(), idCiudad.getIdCiudad());
                direccion.setIdCiudad(idCiudad);
            }
            Cliente idCliente = direccion.getIdCliente();
            if (idCliente != null) {
                idCliente = em.getReference(idCliente.getClass(), idCliente.getIdCliente());
                direccion.setIdCliente(idCliente);
            }
            List<Envio> attachedEnvioList = new ArrayList<Envio>();
            for (Envio envioListEnvioToAttach : direccion.getEnvioList()) {
                envioListEnvioToAttach = em.getReference(envioListEnvioToAttach.getClass(), envioListEnvioToAttach.getIdEnvio());
                attachedEnvioList.add(envioListEnvioToAttach);
            }
            direccion.setEnvioList(attachedEnvioList);
            em.persist(direccion);
            if (idCiudad != null) {
                idCiudad.getDireccionList().add(direccion);
                idCiudad = em.merge(idCiudad);
            }
            if (idCliente != null) {
                idCliente.getDireccionList().add(direccion);
                idCliente = em.merge(idCliente);
            }
            for (Envio envioListEnvio : direccion.getEnvioList()) {
                Direccion oldIdDireccionOfEnvioListEnvio = envioListEnvio.getIdDireccion();
                envioListEnvio.setIdDireccion(direccion);
                envioListEnvio = em.merge(envioListEnvio);
                if (oldIdDireccionOfEnvioListEnvio != null) {
                    oldIdDireccionOfEnvioListEnvio.getEnvioList().remove(envioListEnvio);
                    oldIdDireccionOfEnvioListEnvio = em.merge(oldIdDireccionOfEnvioListEnvio);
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

    public void edit(Direccion direccion) throws NonexistentEntityException, RollbackFailureException, Exception {
        EntityManager em = null;
        try {
            utx.begin();
            em = getEntityManager();
            Direccion persistentDireccion = em.find(Direccion.class, direccion.getIdDireccion());
            Ciudad idCiudadOld = persistentDireccion.getIdCiudad();
            Ciudad idCiudadNew = direccion.getIdCiudad();
            Cliente idClienteOld = persistentDireccion.getIdCliente();
            Cliente idClienteNew = direccion.getIdCliente();
            List<Envio> envioListOld = persistentDireccion.getEnvioList();
            List<Envio> envioListNew = direccion.getEnvioList();
            if (idCiudadNew != null) {
                idCiudadNew = em.getReference(idCiudadNew.getClass(), idCiudadNew.getIdCiudad());
                direccion.setIdCiudad(idCiudadNew);
            }
            if (idClienteNew != null) {
                idClienteNew = em.getReference(idClienteNew.getClass(), idClienteNew.getIdCliente());
                direccion.setIdCliente(idClienteNew);
            }
            List<Envio> attachedEnvioListNew = new ArrayList<Envio>();
            for (Envio envioListNewEnvioToAttach : envioListNew) {
                envioListNewEnvioToAttach = em.getReference(envioListNewEnvioToAttach.getClass(), envioListNewEnvioToAttach.getIdEnvio());
                attachedEnvioListNew.add(envioListNewEnvioToAttach);
            }
            envioListNew = attachedEnvioListNew;
            direccion.setEnvioList(envioListNew);
            direccion = em.merge(direccion);
            if (idCiudadOld != null && !idCiudadOld.equals(idCiudadNew)) {
                idCiudadOld.getDireccionList().remove(direccion);
                idCiudadOld = em.merge(idCiudadOld);
            }
            if (idCiudadNew != null && !idCiudadNew.equals(idCiudadOld)) {
                idCiudadNew.getDireccionList().add(direccion);
                idCiudadNew = em.merge(idCiudadNew);
            }
            if (idClienteOld != null && !idClienteOld.equals(idClienteNew)) {
                idClienteOld.getDireccionList().remove(direccion);
                idClienteOld = em.merge(idClienteOld);
            }
            if (idClienteNew != null && !idClienteNew.equals(idClienteOld)) {
                idClienteNew.getDireccionList().add(direccion);
                idClienteNew = em.merge(idClienteNew);
            }
            for (Envio envioListOldEnvio : envioListOld) {
                if (!envioListNew.contains(envioListOldEnvio)) {
                    envioListOldEnvio.setIdDireccion(null);
                    envioListOldEnvio = em.merge(envioListOldEnvio);
                }
            }
            for (Envio envioListNewEnvio : envioListNew) {
                if (!envioListOld.contains(envioListNewEnvio)) {
                    Direccion oldIdDireccionOfEnvioListNewEnvio = envioListNewEnvio.getIdDireccion();
                    envioListNewEnvio.setIdDireccion(direccion);
                    envioListNewEnvio = em.merge(envioListNewEnvio);
                    if (oldIdDireccionOfEnvioListNewEnvio != null && !oldIdDireccionOfEnvioListNewEnvio.equals(direccion)) {
                        oldIdDireccionOfEnvioListNewEnvio.getEnvioList().remove(envioListNewEnvio);
                        oldIdDireccionOfEnvioListNewEnvio = em.merge(oldIdDireccionOfEnvioListNewEnvio);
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
                Integer id = direccion.getIdDireccion();
                if (findDireccion(id) == null) {
                    throw new NonexistentEntityException("The direccion with id " + id + " no longer exists.");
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
            Direccion direccion;
            try {
                direccion = em.getReference(Direccion.class, id);
                direccion.getIdDireccion();
            } catch (EntityNotFoundException enfe) {
                throw new NonexistentEntityException("The direccion with id " + id + " no longer exists.", enfe);
            }
            Ciudad idCiudad = direccion.getIdCiudad();
            if (idCiudad != null) {
                idCiudad.getDireccionList().remove(direccion);
                idCiudad = em.merge(idCiudad);
            }
            Cliente idCliente = direccion.getIdCliente();
            if (idCliente != null) {
                idCliente.getDireccionList().remove(direccion);
                idCliente = em.merge(idCliente);
            }
            List<Envio> envioList = direccion.getEnvioList();
            for (Envio envioListEnvio : envioList) {
                envioListEnvio.setIdDireccion(null);
                envioListEnvio = em.merge(envioListEnvio);
            }
            em.remove(direccion);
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

    public List<Direccion> findDireccionEntities() {
        return findDireccionEntities(true, -1, -1);
    }

    public List<Direccion> findDireccionEntities(int maxResults, int firstResult) {
        return findDireccionEntities(false, maxResults, firstResult);
    }

    private List<Direccion> findDireccionEntities(boolean all, int maxResults, int firstResult) {
        EntityManager em = getEntityManager();
        try {
            CriteriaQuery cq = em.getCriteriaBuilder().createQuery();
            cq.select(cq.from(Direccion.class));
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

    public Direccion findDireccion(Integer id) {
        EntityManager em = getEntityManager();
        try {
            return em.find(Direccion.class, id);
        } finally {
            em.close();
        }
    }

    public int getDireccionCount() {
        EntityManager em = getEntityManager();
        try {
            CriteriaQuery cq = em.getCriteriaBuilder().createQuery();
            Root<Direccion> rt = cq.from(Direccion.class);
            cq.select(em.getCriteriaBuilder().count(rt));
            Query q = em.createQuery(cq);
            return ((Long) q.getSingleResult()).intValue();
        } finally {
            em.close();
        }
    }
    
}
