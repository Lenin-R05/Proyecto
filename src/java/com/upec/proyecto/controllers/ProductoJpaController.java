/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.upec.proyecto.controllers;

import com.upec.proyecto.controllers.exceptions.NonexistentEntityException;
import com.upec.proyecto.controllers.exceptions.RollbackFailureException;
import com.upec.proyecto.model.Producto;
import java.io.Serializable;
import jakarta.persistence.Query;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import com.upec.proyecto.model.ProductoPorProveedor;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.transaction.UserTransaction;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author User
 */
public class ProductoJpaController implements Serializable {

    public ProductoJpaController(UserTransaction utx, EntityManagerFactory emf) {
        this.utx = utx;
        this.emf = emf;
    }
    private UserTransaction utx = null;
    private EntityManagerFactory emf = null;

    public EntityManager getEntityManager() {
        return emf.createEntityManager();
    }

    public void create(Producto producto) throws RollbackFailureException, Exception {
        if (producto.getProductoPorProveedorList() == null) {
            producto.setProductoPorProveedorList(new ArrayList<ProductoPorProveedor>());
        }
        EntityManager em = null;
        try {
            utx.begin();
            em = getEntityManager();
            List<ProductoPorProveedor> attachedProductoPorProveedorList = new ArrayList<ProductoPorProveedor>();
            for (ProductoPorProveedor productoPorProveedorListProductoPorProveedorToAttach : producto.getProductoPorProveedorList()) {
                productoPorProveedorListProductoPorProveedorToAttach = em.getReference(productoPorProveedorListProductoPorProveedorToAttach.getClass(), productoPorProveedorListProductoPorProveedorToAttach.getIdProdProv());
                attachedProductoPorProveedorList.add(productoPorProveedorListProductoPorProveedorToAttach);
            }
            producto.setProductoPorProveedorList(attachedProductoPorProveedorList);
            em.persist(producto);
            for (ProductoPorProveedor productoPorProveedorListProductoPorProveedor : producto.getProductoPorProveedorList()) {
                Producto oldIdProductoOfProductoPorProveedorListProductoPorProveedor = productoPorProveedorListProductoPorProveedor.getIdProducto();
                productoPorProveedorListProductoPorProveedor.setIdProducto(producto);
                productoPorProveedorListProductoPorProveedor = em.merge(productoPorProveedorListProductoPorProveedor);
                if (oldIdProductoOfProductoPorProveedorListProductoPorProveedor != null) {
                    oldIdProductoOfProductoPorProveedorListProductoPorProveedor.getProductoPorProveedorList().remove(productoPorProveedorListProductoPorProveedor);
                    oldIdProductoOfProductoPorProveedorListProductoPorProveedor = em.merge(oldIdProductoOfProductoPorProveedorListProductoPorProveedor);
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

    public void edit(Producto producto) throws NonexistentEntityException, RollbackFailureException, Exception {
        EntityManager em = null;
        try {
            utx.begin();
            em = getEntityManager();
            Producto persistentProducto = em.find(Producto.class, producto.getIdProducto());
            List<ProductoPorProveedor> productoPorProveedorListOld = persistentProducto.getProductoPorProveedorList();
            List<ProductoPorProveedor> productoPorProveedorListNew = producto.getProductoPorProveedorList();
            List<ProductoPorProveedor> attachedProductoPorProveedorListNew = new ArrayList<ProductoPorProveedor>();
            for (ProductoPorProveedor productoPorProveedorListNewProductoPorProveedorToAttach : productoPorProveedorListNew) {
                productoPorProveedorListNewProductoPorProveedorToAttach = em.getReference(productoPorProveedorListNewProductoPorProveedorToAttach.getClass(), productoPorProveedorListNewProductoPorProveedorToAttach.getIdProdProv());
                attachedProductoPorProveedorListNew.add(productoPorProveedorListNewProductoPorProveedorToAttach);
            }
            productoPorProveedorListNew = attachedProductoPorProveedorListNew;
            producto.setProductoPorProveedorList(productoPorProveedorListNew);
            producto = em.merge(producto);
            for (ProductoPorProveedor productoPorProveedorListOldProductoPorProveedor : productoPorProveedorListOld) {
                if (!productoPorProveedorListNew.contains(productoPorProveedorListOldProductoPorProveedor)) {
                    productoPorProveedorListOldProductoPorProveedor.setIdProducto(null);
                    productoPorProveedorListOldProductoPorProveedor = em.merge(productoPorProveedorListOldProductoPorProveedor);
                }
            }
            for (ProductoPorProveedor productoPorProveedorListNewProductoPorProveedor : productoPorProveedorListNew) {
                if (!productoPorProveedorListOld.contains(productoPorProveedorListNewProductoPorProveedor)) {
                    Producto oldIdProductoOfProductoPorProveedorListNewProductoPorProveedor = productoPorProveedorListNewProductoPorProveedor.getIdProducto();
                    productoPorProveedorListNewProductoPorProveedor.setIdProducto(producto);
                    productoPorProveedorListNewProductoPorProveedor = em.merge(productoPorProveedorListNewProductoPorProveedor);
                    if (oldIdProductoOfProductoPorProveedorListNewProductoPorProveedor != null && !oldIdProductoOfProductoPorProveedorListNewProductoPorProveedor.equals(producto)) {
                        oldIdProductoOfProductoPorProveedorListNewProductoPorProveedor.getProductoPorProveedorList().remove(productoPorProveedorListNewProductoPorProveedor);
                        oldIdProductoOfProductoPorProveedorListNewProductoPorProveedor = em.merge(oldIdProductoOfProductoPorProveedorListNewProductoPorProveedor);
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
                Integer id = producto.getIdProducto();
                if (findProducto(id) == null) {
                    throw new NonexistentEntityException("The producto with id " + id + " no longer exists.");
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
            Producto producto;
            try {
                producto = em.getReference(Producto.class, id);
                producto.getIdProducto();
            } catch (EntityNotFoundException enfe) {
                throw new NonexistentEntityException("The producto with id " + id + " no longer exists.", enfe);
            }
            List<ProductoPorProveedor> productoPorProveedorList = producto.getProductoPorProveedorList();
            for (ProductoPorProveedor productoPorProveedorListProductoPorProveedor : productoPorProveedorList) {
                productoPorProveedorListProductoPorProveedor.setIdProducto(null);
                productoPorProveedorListProductoPorProveedor = em.merge(productoPorProveedorListProductoPorProveedor);
            }
            em.remove(producto);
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

    public List<Producto> findProductoEntities() {
        return findProductoEntities(true, -1, -1);
    }

    public List<Producto> findProductoEntities(int maxResults, int firstResult) {
        return findProductoEntities(false, maxResults, firstResult);
    }

    private List<Producto> findProductoEntities(boolean all, int maxResults, int firstResult) {
        EntityManager em = getEntityManager();
        try {
            CriteriaQuery cq = em.getCriteriaBuilder().createQuery();
            cq.select(cq.from(Producto.class));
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

    public Producto findProducto(Integer id) {
        EntityManager em = getEntityManager();
        try {
            return em.find(Producto.class, id);
        } finally {
            em.close();
        }
    }

    public int getProductoCount() {
        EntityManager em = getEntityManager();
        try {
            CriteriaQuery cq = em.getCriteriaBuilder().createQuery();
            Root<Producto> rt = cq.from(Producto.class);
            cq.select(em.getCriteriaBuilder().count(rt));
            Query q = em.createQuery(cq);
            return ((Long) q.getSingleResult()).intValue();
        } finally {
            em.close();
        }
    }
    
}
