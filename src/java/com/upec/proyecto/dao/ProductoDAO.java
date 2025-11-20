package com.upec.proyecto.dao;

import com.upec.proyecto.model.Producto;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import jakarta.persistence.TypedQuery;
import java.util.Collections;
import java.util.List;

public class ProductoDAO {

    private final EntityManagerFactory emf;

    public ProductoDAO() {
        // Asegúrate de que "ProyectoPU" coincida con el nombre de tu persistence-unit en persistence.xml
        this.emf = Persistence.createEntityManagerFactory("ProyectoPU");
    }

    /**
     * Obtiene una lista de productos destacados.
     * Por ahora, trae los 3 primeros productos activos.
     * @return Una lista de hasta 3 productos.
     */
    public List<Producto> obtenerProductosDestacados() {
        EntityManager em = emf.createEntityManager();
        try {
            // Consulta para traer productos cuyo estado sea 'activo'
            String jpql = "SELECT p FROM Producto p WHERE p.estado = 'activo' ORDER BY p.idProducto";
            TypedQuery<Producto> query = em.createQuery(jpql, Producto.class);
            
            // Limita los resultados a 3 para la página principal
            query.setMaxResults(3); 
            
            return query.getResultList();
        } catch (Exception e) {
            e.printStackTrace();
            // Devuelve una lista vacía en caso de error para evitar que la página falle
            return Collections.emptyList(); 
        } finally {
            if (em != null) {
                em.close();
            }
        }
    }
    
    // Puedes añadir más métodos aquí en el futuro (buscarPorId, crear, etc.)
}