/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.upec.proyecto.controllers;

import com.upec.proyecto.controllers.exceptions.NonexistentEntityException;
import com.upec.proyecto.controllers.exceptions.RollbackFailureException;
import com.upec.proyecto.model.Carrito;
import java.io.Serializable;
import jakarta.persistence.Query;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import com.upec.proyecto.model.Cliente;
import com.upec.proyecto.model.Pago;
import java.util.ArrayList;
import java.util.List;
import com.upec.proyecto.model.Detalle;
import com.upec.proyecto.model.Envio;
import com.upec.proyecto.model.Factura;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.transaction.UserTransaction;

/**
 *
 * @author User
 */
public class CarritoJpaController implements Serializable {

    public CarritoJpaController(UserTransaction utx, EntityManagerFactory emf) {
        this.utx = utx;
        this.emf = emf;
    }
    private UserTransaction utx = null;
    private EntityManagerFactory emf = null;

    public EntityManager getEntityManager() {
        return emf.createEntityManager();
    }

    public void create(Carrito carrito) throws RollbackFailureException, Exception {
        if (carrito.getPagoList() == null) {
            carrito.setPagoList(new ArrayList<Pago>());
        }
        if (carrito.getDetalleList() == null) {
            carrito.setDetalleList(new ArrayList<Detalle>());
        }
        if (carrito.getEnvioList() == null) {
            carrito.setEnvioList(new ArrayList<Envio>());
        }
        if (carrito.getFacturaList() == null) {
            carrito.setFacturaList(new ArrayList<Factura>());
        }
        EntityManager em = null;
        try {
            utx.begin();
            em = getEntityManager();
            Cliente idCliente = carrito.getIdCliente();
            if (idCliente != null) {
                idCliente = em.getReference(idCliente.getClass(), idCliente.getIdCliente());
                carrito.setIdCliente(idCliente);
            }
            List<Pago> attachedPagoList = new ArrayList<Pago>();
            for (Pago pagoListPagoToAttach : carrito.getPagoList()) {
                pagoListPagoToAttach = em.getReference(pagoListPagoToAttach.getClass(), pagoListPagoToAttach.getIdPago());
                attachedPagoList.add(pagoListPagoToAttach);
            }
            carrito.setPagoList(attachedPagoList);
            List<Detalle> attachedDetalleList = new ArrayList<Detalle>();
            for (Detalle detalleListDetalleToAttach : carrito.getDetalleList()) {
                detalleListDetalleToAttach = em.getReference(detalleListDetalleToAttach.getClass(), detalleListDetalleToAttach.getIdDetalle());
                attachedDetalleList.add(detalleListDetalleToAttach);
            }
            carrito.setDetalleList(attachedDetalleList);
            List<Envio> attachedEnvioList = new ArrayList<Envio>();
            for (Envio envioListEnvioToAttach : carrito.getEnvioList()) {
                envioListEnvioToAttach = em.getReference(envioListEnvioToAttach.getClass(), envioListEnvioToAttach.getIdEnvio());
                attachedEnvioList.add(envioListEnvioToAttach);
            }
            carrito.setEnvioList(attachedEnvioList);
            List<Factura> attachedFacturaList = new ArrayList<Factura>();
            for (Factura facturaListFacturaToAttach : carrito.getFacturaList()) {
                facturaListFacturaToAttach = em.getReference(facturaListFacturaToAttach.getClass(), facturaListFacturaToAttach.getIdFactura());
                attachedFacturaList.add(facturaListFacturaToAttach);
            }
            carrito.setFacturaList(attachedFacturaList);
            em.persist(carrito);
            if (idCliente != null) {
                idCliente.getCarritoList().add(carrito);
                idCliente = em.merge(idCliente);
            }
            for (Pago pagoListPago : carrito.getPagoList()) {
                Carrito oldIdCarritoOfPagoListPago = pagoListPago.getIdCarrito();
                pagoListPago.setIdCarrito(carrito);
                pagoListPago = em.merge(pagoListPago);
                if (oldIdCarritoOfPagoListPago != null) {
                    oldIdCarritoOfPagoListPago.getPagoList().remove(pagoListPago);
                    oldIdCarritoOfPagoListPago = em.merge(oldIdCarritoOfPagoListPago);
                }
            }
            for (Detalle detalleListDetalle : carrito.getDetalleList()) {
                Carrito oldIdCarritoOfDetalleListDetalle = detalleListDetalle.getIdCarrito();
                detalleListDetalle.setIdCarrito(carrito);
                detalleListDetalle = em.merge(detalleListDetalle);
                if (oldIdCarritoOfDetalleListDetalle != null) {
                    oldIdCarritoOfDetalleListDetalle.getDetalleList().remove(detalleListDetalle);
                    oldIdCarritoOfDetalleListDetalle = em.merge(oldIdCarritoOfDetalleListDetalle);
                }
            }
            for (Envio envioListEnvio : carrito.getEnvioList()) {
                Carrito oldIdCarritoOfEnvioListEnvio = envioListEnvio.getIdCarrito();
                envioListEnvio.setIdCarrito(carrito);
                envioListEnvio = em.merge(envioListEnvio);
                if (oldIdCarritoOfEnvioListEnvio != null) {
                    oldIdCarritoOfEnvioListEnvio.getEnvioList().remove(envioListEnvio);
                    oldIdCarritoOfEnvioListEnvio = em.merge(oldIdCarritoOfEnvioListEnvio);
                }
            }
            for (Factura facturaListFactura : carrito.getFacturaList()) {
                Carrito oldIdCarritoOfFacturaListFactura = facturaListFactura.getIdCarrito();
                facturaListFactura.setIdCarrito(carrito);
                facturaListFactura = em.merge(facturaListFactura);
                if (oldIdCarritoOfFacturaListFactura != null) {
                    oldIdCarritoOfFacturaListFactura.getFacturaList().remove(facturaListFactura);
                    oldIdCarritoOfFacturaListFactura = em.merge(oldIdCarritoOfFacturaListFactura);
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

    public void edit(Carrito carrito) throws NonexistentEntityException, RollbackFailureException, Exception {
        EntityManager em = null;
        try {
            utx.begin();
            em = getEntityManager();
            Carrito persistentCarrito = em.find(Carrito.class, carrito.getIdCarrito());
            Cliente idClienteOld = persistentCarrito.getIdCliente();
            Cliente idClienteNew = carrito.getIdCliente();
            List<Pago> pagoListOld = persistentCarrito.getPagoList();
            List<Pago> pagoListNew = carrito.getPagoList();
            List<Detalle> detalleListOld = persistentCarrito.getDetalleList();
            List<Detalle> detalleListNew = carrito.getDetalleList();
            List<Envio> envioListOld = persistentCarrito.getEnvioList();
            List<Envio> envioListNew = carrito.getEnvioList();
            List<Factura> facturaListOld = persistentCarrito.getFacturaList();
            List<Factura> facturaListNew = carrito.getFacturaList();
            if (idClienteNew != null) {
                idClienteNew = em.getReference(idClienteNew.getClass(), idClienteNew.getIdCliente());
                carrito.setIdCliente(idClienteNew);
            }
            List<Pago> attachedPagoListNew = new ArrayList<Pago>();
            for (Pago pagoListNewPagoToAttach : pagoListNew) {
                pagoListNewPagoToAttach = em.getReference(pagoListNewPagoToAttach.getClass(), pagoListNewPagoToAttach.getIdPago());
                attachedPagoListNew.add(pagoListNewPagoToAttach);
            }
            pagoListNew = attachedPagoListNew;
            carrito.setPagoList(pagoListNew);
            List<Detalle> attachedDetalleListNew = new ArrayList<Detalle>();
            for (Detalle detalleListNewDetalleToAttach : detalleListNew) {
                detalleListNewDetalleToAttach = em.getReference(detalleListNewDetalleToAttach.getClass(), detalleListNewDetalleToAttach.getIdDetalle());
                attachedDetalleListNew.add(detalleListNewDetalleToAttach);
            }
            detalleListNew = attachedDetalleListNew;
            carrito.setDetalleList(detalleListNew);
            List<Envio> attachedEnvioListNew = new ArrayList<Envio>();
            for (Envio envioListNewEnvioToAttach : envioListNew) {
                envioListNewEnvioToAttach = em.getReference(envioListNewEnvioToAttach.getClass(), envioListNewEnvioToAttach.getIdEnvio());
                attachedEnvioListNew.add(envioListNewEnvioToAttach);
            }
            envioListNew = attachedEnvioListNew;
            carrito.setEnvioList(envioListNew);
            List<Factura> attachedFacturaListNew = new ArrayList<Factura>();
            for (Factura facturaListNewFacturaToAttach : facturaListNew) {
                facturaListNewFacturaToAttach = em.getReference(facturaListNewFacturaToAttach.getClass(), facturaListNewFacturaToAttach.getIdFactura());
                attachedFacturaListNew.add(facturaListNewFacturaToAttach);
            }
            facturaListNew = attachedFacturaListNew;
            carrito.setFacturaList(facturaListNew);
            carrito = em.merge(carrito);
            if (idClienteOld != null && !idClienteOld.equals(idClienteNew)) {
                idClienteOld.getCarritoList().remove(carrito);
                idClienteOld = em.merge(idClienteOld);
            }
            if (idClienteNew != null && !idClienteNew.equals(idClienteOld)) {
                idClienteNew.getCarritoList().add(carrito);
                idClienteNew = em.merge(idClienteNew);
            }
            for (Pago pagoListOldPago : pagoListOld) {
                if (!pagoListNew.contains(pagoListOldPago)) {
                    pagoListOldPago.setIdCarrito(null);
                    pagoListOldPago = em.merge(pagoListOldPago);
                }
            }
            for (Pago pagoListNewPago : pagoListNew) {
                if (!pagoListOld.contains(pagoListNewPago)) {
                    Carrito oldIdCarritoOfPagoListNewPago = pagoListNewPago.getIdCarrito();
                    pagoListNewPago.setIdCarrito(carrito);
                    pagoListNewPago = em.merge(pagoListNewPago);
                    if (oldIdCarritoOfPagoListNewPago != null && !oldIdCarritoOfPagoListNewPago.equals(carrito)) {
                        oldIdCarritoOfPagoListNewPago.getPagoList().remove(pagoListNewPago);
                        oldIdCarritoOfPagoListNewPago = em.merge(oldIdCarritoOfPagoListNewPago);
                    }
                }
            }
            for (Detalle detalleListOldDetalle : detalleListOld) {
                if (!detalleListNew.contains(detalleListOldDetalle)) {
                    detalleListOldDetalle.setIdCarrito(null);
                    detalleListOldDetalle = em.merge(detalleListOldDetalle);
                }
            }
            for (Detalle detalleListNewDetalle : detalleListNew) {
                if (!detalleListOld.contains(detalleListNewDetalle)) {
                    Carrito oldIdCarritoOfDetalleListNewDetalle = detalleListNewDetalle.getIdCarrito();
                    detalleListNewDetalle.setIdCarrito(carrito);
                    detalleListNewDetalle = em.merge(detalleListNewDetalle);
                    if (oldIdCarritoOfDetalleListNewDetalle != null && !oldIdCarritoOfDetalleListNewDetalle.equals(carrito)) {
                        oldIdCarritoOfDetalleListNewDetalle.getDetalleList().remove(detalleListNewDetalle);
                        oldIdCarritoOfDetalleListNewDetalle = em.merge(oldIdCarritoOfDetalleListNewDetalle);
                    }
                }
            }
            for (Envio envioListOldEnvio : envioListOld) {
                if (!envioListNew.contains(envioListOldEnvio)) {
                    envioListOldEnvio.setIdCarrito(null);
                    envioListOldEnvio = em.merge(envioListOldEnvio);
                }
            }
            for (Envio envioListNewEnvio : envioListNew) {
                if (!envioListOld.contains(envioListNewEnvio)) {
                    Carrito oldIdCarritoOfEnvioListNewEnvio = envioListNewEnvio.getIdCarrito();
                    envioListNewEnvio.setIdCarrito(carrito);
                    envioListNewEnvio = em.merge(envioListNewEnvio);
                    if (oldIdCarritoOfEnvioListNewEnvio != null && !oldIdCarritoOfEnvioListNewEnvio.equals(carrito)) {
                        oldIdCarritoOfEnvioListNewEnvio.getEnvioList().remove(envioListNewEnvio);
                        oldIdCarritoOfEnvioListNewEnvio = em.merge(oldIdCarritoOfEnvioListNewEnvio);
                    }
                }
            }
            for (Factura facturaListOldFactura : facturaListOld) {
                if (!facturaListNew.contains(facturaListOldFactura)) {
                    facturaListOldFactura.setIdCarrito(null);
                    facturaListOldFactura = em.merge(facturaListOldFactura);
                }
            }
            for (Factura facturaListNewFactura : facturaListNew) {
                if (!facturaListOld.contains(facturaListNewFactura)) {
                    Carrito oldIdCarritoOfFacturaListNewFactura = facturaListNewFactura.getIdCarrito();
                    facturaListNewFactura.setIdCarrito(carrito);
                    facturaListNewFactura = em.merge(facturaListNewFactura);
                    if (oldIdCarritoOfFacturaListNewFactura != null && !oldIdCarritoOfFacturaListNewFactura.equals(carrito)) {
                        oldIdCarritoOfFacturaListNewFactura.getFacturaList().remove(facturaListNewFactura);
                        oldIdCarritoOfFacturaListNewFactura = em.merge(oldIdCarritoOfFacturaListNewFactura);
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
                Integer id = carrito.getIdCarrito();
                if (findCarrito(id) == null) {
                    throw new NonexistentEntityException("The carrito with id " + id + " no longer exists.");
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
            Carrito carrito;
            try {
                carrito = em.getReference(Carrito.class, id);
                carrito.getIdCarrito();
            } catch (EntityNotFoundException enfe) {
                throw new NonexistentEntityException("The carrito with id " + id + " no longer exists.", enfe);
            }
            Cliente idCliente = carrito.getIdCliente();
            if (idCliente != null) {
                idCliente.getCarritoList().remove(carrito);
                idCliente = em.merge(idCliente);
            }
            List<Pago> pagoList = carrito.getPagoList();
            for (Pago pagoListPago : pagoList) {
                pagoListPago.setIdCarrito(null);
                pagoListPago = em.merge(pagoListPago);
            }
            List<Detalle> detalleList = carrito.getDetalleList();
            for (Detalle detalleListDetalle : detalleList) {
                detalleListDetalle.setIdCarrito(null);
                detalleListDetalle = em.merge(detalleListDetalle);
            }
            List<Envio> envioList = carrito.getEnvioList();
            for (Envio envioListEnvio : envioList) {
                envioListEnvio.setIdCarrito(null);
                envioListEnvio = em.merge(envioListEnvio);
            }
            List<Factura> facturaList = carrito.getFacturaList();
            for (Factura facturaListFactura : facturaList) {
                facturaListFactura.setIdCarrito(null);
                facturaListFactura = em.merge(facturaListFactura);
            }
            em.remove(carrito);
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

    public List<Carrito> findCarritoEntities() {
        return findCarritoEntities(true, -1, -1);
    }

    public List<Carrito> findCarritoEntities(int maxResults, int firstResult) {
        return findCarritoEntities(false, maxResults, firstResult);
    }

    private List<Carrito> findCarritoEntities(boolean all, int maxResults, int firstResult) {
        EntityManager em = getEntityManager();
        try {
            CriteriaQuery cq = em.getCriteriaBuilder().createQuery();
            cq.select(cq.from(Carrito.class));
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

    public Carrito findCarrito(Integer id) {
        EntityManager em = getEntityManager();
        try {
            return em.find(Carrito.class, id);
        } finally {
            em.close();
        }
    }

    public int getCarritoCount() {
        EntityManager em = getEntityManager();
        try {
            CriteriaQuery cq = em.getCriteriaBuilder().createQuery();
            Root<Carrito> rt = cq.from(Carrito.class);
            cq.select(em.getCriteriaBuilder().count(rt));
            Query q = em.createQuery(cq);
            return ((Long) q.getSingleResult()).intValue();
        } finally {
            em.close();
        }
    }
    
}
