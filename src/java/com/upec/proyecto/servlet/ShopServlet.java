package com.upec.proyecto.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.*;

/** Servlet de la tienda - VERSIÓN FUNCIONAL */
@WebServlet(name = "ShopServlet", urlPatterns = {"/ShopServlet", "/shop"})
public class ShopServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");
        if (action == null) action = "listar";

        switch (action) {
            case "listar" -> listarProductos(request, response);
            case "agregar" -> agregarAlCarrito(request, response);
            case "verCarrito" -> verCarrito(request, response);
            case "eliminar" -> eliminarDelCarrito(request, response);
            case "actualizar" -> actualizarCantidad(request, response);
            case "vaciar" -> vaciarCarrito(request, response);
            default -> listarProductos(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }

    /** Listar todos los productos disponibles */
    private void listarProductos(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String contextPath = request.getContextPath();
        List<Map<String, Object>> productos = obtenerProductos(contextPath);
        request.setAttribute("productos", productos);
        // IMPORTANTE: enviar a la vista de tienda (no a index.jsp)
        request.getRequestDispatcher("/shop.jsp").forward(request, response);
    }

    /** Agregar producto al carrito */
    private void agregarAlCarrito(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();
        String contextPath = request.getContextPath();

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> carrito =
                (List<Map<String, Object>>) session.getAttribute("carrito");
        if (carrito == null) carrito = new ArrayList<>();

        try {
            int id = Integer.parseInt(request.getParameter("id"));
            String nombre = request.getParameter("nombre");
            double precio = Double.parseDouble(request.getParameter("precio"));
            String imagenUrl = request.getParameter("imagen_url");

            boolean encontrado = false;
            for (Map<String, Object> item : carrito) {
                if (((Number) item.get("id")).intValue() == id) {
                    int cantidadActual = ((Number) item.get("cantidad")).intValue();
                    item.put("cantidad", cantidadActual + 1);
                    encontrado = true;
                    break;
                }
            }

            if (!encontrado) {
                Map<String, Object> nuevoItem = new HashMap<>();
                nuevoItem.put("id", id);
                nuevoItem.put("nombre", nombre);
                nuevoItem.put("precio", precio);
                nuevoItem.put("cantidad", 1);
                nuevoItem.put("imagen_url",
                        (imagenUrl != null && !imagenUrl.isBlank())
                                ? imagenUrl
                                : contextPath + "/assets/img/productos/" + id + ".jpg");
                carrito.add(nuevoItem);
            }

            session.setAttribute("carrito", carrito);
        } catch (NumberFormatException e) {
            e.printStackTrace();
        }

        response.sendRedirect(contextPath + "/ShopServlet?action=verCarrito");
    }

    /** Ver contenido del carrito */
    private void verCarrito(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> carrito =
                (List<Map<String, Object>>) session.getAttribute("carrito");
        if (carrito == null) carrito = new ArrayList<>();

        double subtotal = 0.0;
        for (Map<String, Object> item : carrito) {
            double precio = ((Number) item.get("precio")).doubleValue();
            int cantidad = ((Number) item.get("cantidad")).intValue();
            subtotal += precio * cantidad;
        }

        double iva = subtotal * 0.15;
        double costoEnvio = subtotal >= 100 ? 0.0 : 5.0;
        double total = subtotal + iva + costoEnvio;

        request.setAttribute("carrito", carrito);
        request.setAttribute("subtotal", subtotal);
        request.setAttribute("iva", iva);
        request.setAttribute("costoEnvio", costoEnvio);
        request.setAttribute("total", total);

        request.getRequestDispatcher("/carrito.jsp").forward(request, response);
    }

    /** Eliminar producto del carrito */
    private void eliminarDelCarrito(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();
        try {
            int id = Integer.parseInt(request.getParameter("id"));
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> carrito =
                    (List<Map<String, Object>>) session.getAttribute("carrito");
            if (carrito != null) {
                carrito.removeIf(item -> ((Number) item.get("id")).intValue() == id);
                session.setAttribute("carrito", carrito);
            }
        } catch (NumberFormatException e) {
            e.printStackTrace();
        }
        response.sendRedirect(request.getContextPath() + "/ShopServlet?action=verCarrito");
    }

    /** Actualizar cantidad de un producto */
    private void actualizarCantidad(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();
        try {
            int id = Integer.parseInt(request.getParameter("id"));
            int nuevaCantidad = Integer.parseInt(request.getParameter("cantidad"));

            @SuppressWarnings("unchecked")
            List<Map<String, Object>> carrito =
                    (List<Map<String, Object>>) session.getAttribute("carrito");

            if (carrito != null && nuevaCantidad > 0) {
                for (Map<String, Object> item : carrito) {
                    if (((Number) item.get("id")).intValue() == id) {
                        item.put("cantidad", nuevaCantidad);
                        break;
                    }
                }
                session.setAttribute("carrito", carrito);
            }
        } catch (NumberFormatException e) {
            e.printStackTrace();
        }
        response.sendRedirect(request.getContextPath() + "/ShopServlet?action=verCarrito");
    }

    /** Vaciar todo el carrito */
    private void vaciarCarrito(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getSession().removeAttribute("carrito");
        response.sendRedirect(request.getContextPath() + "/ShopServlet?action=verCarrito");
    }

    /** Mock de productos (con imágenes). Conecta a BD aquí si quieres. */
    private List<Map<String, Object>> obtenerProductos(String contextPath) {
        List<Map<String, Object>> productos = new ArrayList<>();

        Map<String, Object> p1 = new HashMap<>();
        p1.put("id", 1);
        p1.put("nombre", "Audífonos Sony WH-1000XM4");
        p1.put("descripcion", "Inalámbricos con cancelación de ruido");
        p1.put("precio", 349.99);
        p1.put("stock", 12);
        p1.put("categoria", "Audio");
        p1.put("imagen_url", contextPath + "/assets/img/productos/1.jpg");
        productos.add(p1);

        Map<String, Object> p2 = new HashMap<>();
        p2.put("id", 2);
        p2.put("nombre", "Webcam Logitech C920");
        p2.put("descripcion", "Full HD 1080p");
        p2.put("precio", 79.99);
        p2.put("stock", 25);
        p2.put("categoria", "Accesorios");
        p2.put("imagen_url", contextPath + "/assets/img/productos/2.jpg");
        productos.add(p2);

        Map<String, Object> p3 = new HashMap<>();
        p3.put("id", 3);
        p3.put("nombre", "Teclado Mecánico RGB");
        p3.put("descripcion", "Switches mecánicos");
        p3.put("precio", 89.99);
        p3.put("stock", 15);
        p3.put("categoria", "Periféricos");
        p3.put("imagen_url", contextPath + "/assets/img/productos/3.jpg");
        productos.add(p3);

        Map<String, Object> p4 = new HashMap<>();
        p4.put("id", 4);
        p4.put("nombre", "Mouse Logitech G502");
        p4.put("descripcion", "Alta precisión");
        p4.put("precio", 59.99);
        p4.put("stock", 30);
        p4.put("categoria", "Periféricos");
        p4.put("imagen_url", contextPath + "/assets/img/productos/4.jpg");
        productos.add(p4);

        Map<String, Object> p5 = new HashMap<>();
        p5.put("id", 5);
        p5.put("nombre", "Monitor LG 27\" IPS");
        p5.put("descripcion", "Full HD");
        p5.put("precio", 199.99);
        p5.put("stock", 8);
        p5.put("categoria", "Monitores");
        p5.put("imagen_url", contextPath + "/assets/img/productos/5.jpg");
        productos.add(p5);

        return productos;
    }
}
