package com.upec.proyecto.servlet;

import com.upec.proyecto.dao.ProductoDAO;
import com.upec.proyecto.model.Producto;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

// Este servlet se ejecutará cuando alguien visite la raíz de tu sitio o /index
@WebServlet(name = "HomeServlet", urlPatterns = {"/index", ""}) 
public class HomeServlet extends HttpServlet {

    private ProductoDAO productoDAO;

    @Override
    public void init() throws ServletException {
        productoDAO = new ProductoDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        try {
            // Llama al DAO para obtener los productos
            List<Producto> productosDestacados = productoDAO.obtenerProductosDestacados();
            
            // Pone la lista de productos en el request para que el JSP pueda usarla
            request.setAttribute("productosDestacados", productosDestacados);
            
            // Redirige al JSP para que muestre la página con los datos
            request.getRequestDispatcher("/index.jsp").forward(request, response);
            
        } catch (Exception e) {
            e.printStackTrace();
            // Manejo de errores
            request.setAttribute("error", "No se pudieron cargar los productos.");
            request.getRequestDispatcher("/index.jsp").forward(request, response);
        }
    }
}