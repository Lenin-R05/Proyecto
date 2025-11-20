package com.upec.proyecto.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.*;

@WebServlet(name = "CarritoServlet", urlPatterns = {"/CarritoServlet"})
public class CarritoServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        String accion = request.getParameter("accion");
        HttpSession session = request.getSession();
        
        // Obtener carrito de sesión (usando Map)
        @SuppressWarnings("unchecked")
        Map<Integer, Map<String, Object>> cart = (Map<Integer, Map<String, Object>>) session.getAttribute("cart");
        
        if (cart == null) {
            cart = new HashMap<>();
            session.setAttribute("cart", cart);
        }
        
        if ("agregar".equals(accion)) {
            agregarProducto(request, cart);
            response.sendRedirect("CarritoServlet?accion=ver");
            
        } else if ("eliminar".equals(accion)) {
            eliminarProducto(request, cart);
            response.sendRedirect("CarritoServlet?accion=ver");
            
        } else if ("actualizar".equals(accion)) {
            actualizarCantidad(request, cart);
            response.sendRedirect("CarritoServlet?accion=ver");
            
        } else if ("vaciar".equals(accion)) {
            cart.clear();
            session.setAttribute("cart", cart);
            response.sendRedirect("CarritoServlet?accion=ver");
            
        } else {
            // Ver carrito
            request.setAttribute("cart", cart);
            request.getRequestDispatcher("/carrito.jsp").forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }

    private void agregarProducto(HttpServletRequest request, Map<Integer, Map<String, Object>> cart) {
        try {
            int idProducto = Integer.parseInt(request.getParameter("id"));
            String nombre = request.getParameter("nombre");
            String precioStr = request.getParameter("precio");
            String imagen = request.getParameter("imagen");
            
            if (nombre == null || precioStr == null) {
                System.err.println("❌ Error: Faltan parámetros para agregar producto");
                return;
            }
            
            double precio = Double.parseDouble(precioStr);
            
            if (cart.containsKey(idProducto)) {
                // Si ya existe, aumentar cantidad
                Map<String, Object> item = cart.get(idProducto);
                int cantidadActual = ((Number) item.get("cantidad")).intValue();
                item.put("cantidad", cantidadActual + 1);
                System.out.println("✅ Cantidad actualizada: " + nombre + " (Cantidad: " + (cantidadActual + 1) + ")");
            } else {
                // Si no existe, crear nuevo item
                Map<String, Object> nuevoItem = new HashMap<>();
                nuevoItem.put("id_producto", idProducto);
                nuevoItem.put("nombre", nombre);
                nuevoItem.put("precio", precio);
                nuevoItem.put("cantidad", 1);
                nuevoItem.put("imagen", imagen != null ? imagen : "img/default.jpg");
                
                cart.put(idProducto, nuevoItem);
                System.out.println("✅ Producto agregado: " + nombre + " - $" + precio);
            }
            
        } catch (NumberFormatException e) {
            System.err.println("❌ Error al agregar producto: " + e.getMessage());
        }
    }

    private void eliminarProducto(HttpServletRequest request, Map<Integer, Map<String, Object>> cart) {
        try {
            int idProducto = Integer.parseInt(request.getParameter("id"));
            
            if (cart.containsKey(idProducto)) {
                Map<String, Object> item = cart.remove(idProducto);
                System.out.println("✅ Producto eliminado: " + item.get("nombre"));
            }
            
        } catch (NumberFormatException e) {
            System.err.println("❌ Error al eliminar producto: " + e.getMessage());
        }
    }

    private void actualizarCantidad(HttpServletRequest request, Map<Integer, Map<String, Object>> cart) {
        try {
            int idProducto = Integer.parseInt(request.getParameter("id"));
            int nuevaCantidad = Integer.parseInt(request.getParameter("cantidad"));
            
            if (nuevaCantidad <= 0) {
                eliminarProducto(request, cart);
                return;
            }
            
            if (cart.containsKey(idProducto)) {
                Map<String, Object> item = cart.get(idProducto);
                item.put("cantidad", nuevaCantidad);
                System.out.println("✅ Cantidad actualizada: " + item.get("nombre") + " -> " + nuevaCantidad);
            }
            
        } catch (NumberFormatException e) {
            System.err.println("❌ Error al actualizar cantidad: " + e.getMessage());
        }
    }
}