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
import com.upec.proyecto.model.Direccion;
import java.util.ArrayList;
import java.util.List;
import com.upec.proyecto.model.Carrito;
import com.upec.proyecto.model.Cliente;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.transaction.UserTransaction;

/**
 *
 * @author User
 */
public class ClienteJpaController implements Serializable {

    public ClienteJpaController(UserTransaction utx, EntityManagerFactory emf) {
        this.utx = utx;
        this.emf = emf;
    }
    private UserTransaction utx = null;
    private EntityManagerFactory emf = null;

    public EntityManager getEntityManager() {
        return emf.createEntityManager();
    }

    public void create(Cliente cliente) throws RollbackFailureException, Exception {
        if (cliente.getDireccionList() == null) {
            cliente.setDireccionList(new ArrayList<Direccion>());
        }
        if (cliente.getCarritoList() == null) {
            cliente.setCarritoList(new ArrayList<Carrito>());
        }
        EntityManager em = null;
        try {
            utx.begin();
            em = getEntityManager();
            List<Direccion> attachedDireccionList = new ArrayList<Direccion>();
            for (Direccion direccionListDireccionToAttach : cliente.getDireccionList()) {
                direccionListDireccionToAttach = em.getReference(direccionListDireccionToAttach.getClass(), direccionListDireccionToAttach.getIdDireccion());
                attachedDireccionList.add(direccionListDireccionToAttach);
            }
            cliente.setDireccionList(attachedDireccionList);
            List<Carrito> attachedCarritoList = new ArrayList<Carrito>();
            for (Carrito carritoListCarritoToAttach : cliente.getCarritoList()) {
                carritoListCarritoToAttach = em.getReference(carritoListCarritoToAttach.getClass(), carritoListCarritoToAttach.getIdCarrito());
                attachedCarritoList.add(carritoListCarritoToAttach);
            }
            cliente.setCarritoList(attachedCarritoList);
            em.persist(cliente);
            for (Direccion direccionListDireccion : cliente.getDireccionList()) {
                Cliente oldIdClienteOfDireccionListDireccion = direccionListDireccion.getIdCliente();
                direccionListDireccion.setIdCliente(cliente);
                direccionListDireccion = em.merge(direccionListDireccion);
                if (oldIdClienteOfDireccionListDireccion != null) {
                    oldIdClienteOfDireccionListDireccion.getDireccionList().remove(direccionListDireccion);
                    oldIdClienteOfDireccionListDireccion = em.merge(oldIdClienteOfDireccionListDireccion);
                }
            }
            for (Carrito carritoListCarrito : cliente.getCarritoList()) {
                Cliente oldIdClienteOfCarritoListCarrito = carritoListCarrito.getIdCliente();
                carritoListCarrito.setIdCliente(cliente);
                carritoListCarrito = em.merge(carritoListCarrito);
                if (oldIdClienteOfCarritoListCarrito != null) {
                    oldIdClienteOfCarritoListCarrito.getCarritoList().remove(carritoListCarrito);
                    oldIdClienteOfCarritoListCarrito = em.merge(oldIdClienteOfCarritoListCarrito);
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

    public void edit(Cliente cliente) throws NonexistentEntityException, RollbackFailureException, Exception {
        EntityManager em = null;
        try {
            utx.begin();
            em = getEntityManager();
            Cliente persistentCliente = em.find(Cliente.class, cliente.getIdCliente());
            List<Direccion> direccionListOld = persistentCliente.getDireccionList();
            List<Direccion> direccionListNew = cliente.getDireccionList();
            List<Carrito> carritoListOld = persistentCliente.getCarritoList();
            List<Carrito> carritoListNew = cliente.getCarritoList();
            List<Direccion> attachedDireccionListNew = new ArrayList<Direccion>();
            for (Direccion direccionListNewDireccionToAttach : direccionListNew) {
                direccionListNewDireccionToAttach = em.getReference(direccionListNewDireccionToAttach.getClass(), direccionListNewDireccionToAttach.getIdDireccion());
                attachedDireccionListNew.add(direccionListNewDireccionToAttach);
            }
            direccionListNew = attachedDireccionListNew;
            cliente.setDireccionList(direccionListNew);
            List<Carrito> attachedCarritoListNew = new ArrayList<Carrito>();
            for (Carrito carritoListNewCarritoToAttach : carritoListNew) {
                carritoListNewCarritoToAttach = em.getReference(carritoListNewCarritoToAttach.getClass(), carritoListNewCarritoToAttach.getIdCarrito());
                attachedCarritoListNew.add(carritoListNewCarritoToAttach);
            }
            carritoListNew = attachedCarritoListNew;
            cliente.setCarritoList(carritoListNew);
            cliente = em.merge(cliente);
            for (Direccion direccionListOldDireccion : direccionListOld) {
                if (!direccionListNew.contains(direccionListOldDireccion)) {
                    direccionListOldDireccion.setIdCliente(null);
                    direccionListOldDireccion = em.merge(direccionListOldDireccion);
                }
            }
            for (Direccion direccionListNewDireccion : direccionListNew) {
                if (!direccionListOld.contains(direccionListNewDireccion)) {
                    Cliente oldIdClienteOfDireccionListNewDireccion = direccionListNewDireccion.getIdCliente();
                    direccionListNewDireccion.setIdCliente(cliente);
                    direccionListNewDireccion = em.merge(direccionListNewDireccion);
                    if (oldIdClienteOfDireccionListNewDireccion != null && !oldIdClienteOfDireccionListNewDireccion.equals(cliente)) {
                        oldIdClienteOfDireccionListNewDireccion.getDireccionList().remove(direccionListNewDireccion);
                        oldIdClienteOfDireccionListNewDireccion = em.merge(oldIdClienteOfDireccionListNewDireccion);
                    }
                }
            }
            for (Carrito carritoListOldCarrito : carritoListOld) {
                if (!carritoListNew.contains(carritoListOldCarrito)) {
                    carritoListOldCarrito.setIdCliente(null);
                    carritoListOldCarrito = em.merge(carritoListOldCarrito);
                }
            }
            for (Carrito carritoListNewCarrito : carritoListNew) {
                if (!carritoListOld.contains(carritoListNewCarrito)) {
                    Cliente oldIdClienteOfCarritoListNewCarrito = carritoListNewCarrito.getIdCliente();
                    carritoListNewCarrito.setIdCliente(cliente);
                    carritoListNewCarrito = em.merge(carritoListNewCarrito);
                    if (oldIdClienteOfCarritoListNewCarrito != null && !oldIdClienteOfCarritoListNewCarrito.equals(cliente)) {
                        oldIdClienteOfCarritoListNewCarrito.getCarritoList().remove(carritoListNewCarrito);
                        oldIdClienteOfCarritoListNewCarrito = em.merge(oldIdClienteOfCarritoListNewCarrito);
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
                Integer id = cliente.getIdCliente();
                if (findCliente(id) == null) {
                    throw new NonexistentEntityException("The cliente with id " + id + " no longer exists.");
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
            Cliente cliente;
            try {
                cliente = em.getReference(Cliente.class, id);
                cliente.getIdCliente();
            } catch (EntityNotFoundException enfe) {
                throw new NonexistentEntityException("The cliente with id " + id + " no longer exists.", enfe);
            }
            List<Direccion> direccionList = cliente.getDireccionList();
            for (Direccion direccionListDireccion : direccionList) {
                direccionListDireccion.setIdCliente(null);
                direccionListDireccion = em.merge(direccionListDireccion);
            }
            List<Carrito> carritoList = cliente.getCarritoList();
            for (Carrito carritoListCarrito : carritoList) {
                carritoListCarrito.setIdCliente(null);
                carritoListCarrito = em.merge(carritoListCarrito);
            }
            em.remove(cliente);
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

    public List<Cliente> findClienteEntities() {
        return findClienteEntities(true, -1, -1);
    }

    public List<Cliente> findClienteEntities(int maxResults, int firstResult) {
        return findClienteEntities(false, maxResults, firstResult);
    }

    private List<Cliente> findClienteEntities(boolean all, int maxResults, int firstResult) {
        EntityManager em = getEntityManager();
        try {
            CriteriaQuery cq = em.getCriteriaBuilder().createQuery();
            cq.select(cq.from(Cliente.class));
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

    public Cliente findCliente(Integer id) {
        EntityManager em = getEntityManager();
        try {
            return em.find(Cliente.class, id);
        } finally {
            em.close();
        }
    }

    public int getClienteCount() {
        EntityManager em = getEntityManager();
        try {
            CriteriaQuery cq = em.getCriteriaBuilder().createQuery();
            Root<Cliente> rt = cq.from(Cliente.class);
            cq.select(em.getCriteriaBuilder().count(rt));
            Query q = em.createQuery(cq);
            return ((Long) q.getSingleResult()).intValue();
        } finally {
            em.close();
        }
    }
    
}
