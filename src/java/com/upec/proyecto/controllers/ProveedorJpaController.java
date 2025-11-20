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
import com.upec.proyecto.model.ProductoPorProveedor;
import com.upec.proyecto.model.Proveedor;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.transaction.UserTransaction;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author User
 */
public class ProveedorJpaController implements Serializable {

    public ProveedorJpaController(UserTransaction utx, EntityManagerFactory emf) {
        this.utx = utx;
        this.emf = emf;
    }
    private UserTransaction utx = null;
    private EntityManagerFactory emf = null;

    public EntityManager getEntityManager() {
        return emf.createEntityManager();
    }

    public void create(Proveedor proveedor) throws RollbackFailureException, Exception {
        if (proveedor.getProductoPorProveedorList() == null) {
            proveedor.setProductoPorProveedorList(new ArrayList<ProductoPorProveedor>());
        }
        EntityManager em = null;
        try {
            utx.begin();
            em = getEntityManager();
            List<ProductoPorProveedor> attachedProductoPorProveedorList = new ArrayList<ProductoPorProveedor>();
            for (ProductoPorProveedor productoPorProveedorListProductoPorProveedorToAttach : proveedor.getProductoPorProveedorList()) {
                productoPorProveedorListProductoPorProveedorToAttach = em.getReference(productoPorProveedorListProductoPorProveedorToAttach.getClass(), productoPorProveedorListProductoPorProveedorToAttach.getIdProdProv());
                attachedProductoPorProveedorList.add(productoPorProveedorListProductoPorProveedorToAttach);
            }
            proveedor.setProductoPorProveedorList(attachedProductoPorProveedorList);
            em.persist(proveedor);
            for (ProductoPorProveedor productoPorProveedorListProductoPorProveedor : proveedor.getProductoPorProveedorList()) {
                Proveedor oldIdProveedorOfProductoPorProveedorListProductoPorProveedor = productoPorProveedorListProductoPorProveedor.getIdProveedor();
                productoPorProveedorListProductoPorProveedor.setIdProveedor(proveedor);
                productoPorProveedorListProductoPorProveedor = em.merge(productoPorProveedorListProductoPorProveedor);
                if (oldIdProveedorOfProductoPorProveedorListProductoPorProveedor != null) {
                    oldIdProveedorOfProductoPorProveedorListProductoPorProveedor.getProductoPorProveedorList().remove(productoPorProveedorListProductoPorProveedor);
                    oldIdProveedorOfProductoPorProveedorListProductoPorProveedor = em.merge(oldIdProveedorOfProductoPorProveedorListProductoPorProveedor);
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

    public void edit(Proveedor proveedor) throws NonexistentEntityException, RollbackFailureException, Exception {
        EntityManager em = null;
        try {
            utx.begin();
            em = getEntityManager();
            Proveedor persistentProveedor = em.find(Proveedor.class, proveedor.getIdProveedor());
            List<ProductoPorProveedor> productoPorProveedorListOld = persistentProveedor.getProductoPorProveedorList();
            List<ProductoPorProveedor> productoPorProveedorListNew = proveedor.getProductoPorProveedorList();
            List<ProductoPorProveedor> attachedProductoPorProveedorListNew = new ArrayList<ProductoPorProveedor>();
            for (ProductoPorProveedor productoPorProveedorListNewProductoPorProveedorToAttach : productoPorProveedorListNew) {
                productoPorProveedorListNewProductoPorProveedorToAttach = em.getReference(productoPorProveedorListNewProductoPorProveedorToAttach.getClass(), productoPorProveedorListNewProductoPorProveedorToAttach.getIdProdProv());
                attachedProductoPorProveedorListNew.add(productoPorProveedorListNewProductoPorProveedorToAttach);
            }
            productoPorProveedorListNew = attachedProductoPorProveedorListNew;
            proveedor.setProductoPorProveedorList(productoPorProveedorListNew);
            proveedor = em.merge(proveedor);
            for (ProductoPorProveedor productoPorProveedorListOldProductoPorProveedor : productoPorProveedorListOld) {
                if (!productoPorProveedorListNew.contains(productoPorProveedorListOldProductoPorProveedor)) {
                    productoPorProveedorListOldProductoPorProveedor.setIdProveedor(null);
                    productoPorProveedorListOldProductoPorProveedor = em.merge(productoPorProveedorListOldProductoPorProveedor);
                }
            }
            for (ProductoPorProveedor productoPorProveedorListNewProductoPorProveedor : productoPorProveedorListNew) {
                if (!productoPorProveedorListOld.contains(productoPorProveedorListNewProductoPorProveedor)) {
                    Proveedor oldIdProveedorOfProductoPorProveedorListNewProductoPorProveedor = productoPorProveedorListNewProductoPorProveedor.getIdProveedor();
                    productoPorProveedorListNewProductoPorProveedor.setIdProveedor(proveedor);
                    productoPorProveedorListNewProductoPorProveedor = em.merge(productoPorProveedorListNewProductoPorProveedor);
                    if (oldIdProveedorOfProductoPorProveedorListNewProductoPorProveedor != null && !oldIdProveedorOfProductoPorProveedorListNewProductoPorProveedor.equals(proveedor)) {
                        oldIdProveedorOfProductoPorProveedorListNewProductoPorProveedor.getProductoPorProveedorList().remove(productoPorProveedorListNewProductoPorProveedor);
                        oldIdProveedorOfProductoPorProveedorListNewProductoPorProveedor = em.merge(oldIdProveedorOfProductoPorProveedorListNewProductoPorProveedor);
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
                Integer id = proveedor.getIdProveedor();
                if (findProveedor(id) == null) {
                    throw new NonexistentEntityException("The proveedor with id " + id + " no longer exists.");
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
            Proveedor proveedor;
            try {
                proveedor = em.getReference(Proveedor.class, id);
                proveedor.getIdProveedor();
            } catch (EntityNotFoundException enfe) {
                throw new NonexistentEntityException("The proveedor with id " + id + " no longer exists.", enfe);
            }
            List<ProductoPorProveedor> productoPorProveedorList = proveedor.getProductoPorProveedorList();
            for (ProductoPorProveedor productoPorProveedorListProductoPorProveedor : productoPorProveedorList) {
                productoPorProveedorListProductoPorProveedor.setIdProveedor(null);
                productoPorProveedorListProductoPorProveedor = em.merge(productoPorProveedorListProductoPorProveedor);
            }
            em.remove(proveedor);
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

    public List<Proveedor> findProveedorEntities() {
        return findProveedorEntities(true, -1, -1);
    }

    public List<Proveedor> findProveedorEntities(int maxResults, int firstResult) {
        return findProveedorEntities(false, maxResults, firstResult);
    }

    private List<Proveedor> findProveedorEntities(boolean all, int maxResults, int firstResult) {
        EntityManager em = getEntityManager();
        try {
            CriteriaQuery cq = em.getCriteriaBuilder().createQuery();
            cq.select(cq.from(Proveedor.class));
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

    public Proveedor findProveedor(Integer id) {
        EntityManager em = getEntityManager();
        try {
            return em.find(Proveedor.class, id);
        } finally {
            em.close();
        }
    }

    public int getProveedorCount() {
        EntityManager em = getEntityManager();
        try {
            CriteriaQuery cq = em.getCriteriaBuilder().createQuery();
            Root<Proveedor> rt = cq.from(Proveedor.class);
            cq.select(em.getCriteriaBuilder().count(rt));
            Query q = em.createQuery(cq);
            return ((Long) q.getSingleResult()).intValue();
        } finally {
            em.close();
        }
    }
    
}
