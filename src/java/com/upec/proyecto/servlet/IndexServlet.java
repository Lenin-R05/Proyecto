package com.upec.proyecto.servlet;

import com.upec.proyecto.model.Producto;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

/**
 * Servlet que carga los productos destacados para la página principal
 */
@WebServlet(name = "IndexServlet", urlPatterns = {"/inicio"})
public class IndexServlet extends HttpServlet {

    @PersistenceContext(unitName = "ProyectoPU")
    private EntityManager em;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        try {
            // Obtener los primeros 3 productos activos de la BD
            TypedQuery<Producto> query = em.createQuery(
                "SELECT p FROM Producto p WHERE p.estado = 'activo' ORDER BY p.idProducto DESC", 
                Producto.class
            );
            query.setMaxResults(3); // Solo 3 productos para la página principal
            
            List<Producto> productosDestacados = query.getResultList();
            
            // Si no hay productos, crear algunos de ejemplo (opcional)
            if (productosDestacados.isEmpty()) {
                request.setAttribute("mensajeInfo", "No hay productos disponibles en este momento");
            }
            
            // Enviar productos al JSP
            request.setAttribute("productos", productosDestacados);
            
            // Forward a index.jsp
            request.getRequestDispatcher("/index.jsp").forward(request, response);
            
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "Error al cargar productos: " + e.getMessage());
            request.getRequestDispatcher("/index.jsp").forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }
}