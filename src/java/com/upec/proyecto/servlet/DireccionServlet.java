package com.upec.proyecto.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.*;

@WebServlet(name = "DireccionServlet", urlPatterns = {"/DireccionServlet"})
public class DireccionServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();
        
        // Verificar que hay carrito
        @SuppressWarnings("unchecked")
        Map<Integer, ?> cart = (Map<Integer, ?>) session.getAttribute("cart");
        if (cart == null || cart.isEmpty()) {
            response.sendRedirect("ShopServlet");
            return;
        }

        // Obtener direcciones guardadas en sesión
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> direcciones = (List<Map<String, Object>>) session.getAttribute("direccionesGuardadas");
        if (direcciones == null) {
            direcciones = new ArrayList<>();
        }

        // Ciudades hardcodeadas (temporalmente)
        List<Map<String, Object>> ciudades = new ArrayList<>();
        String[] nombresCiudades = {"Ibarra", "Quito", "Guayaquil", "Cuenca", "Otavalo"};
        for (int i = 0; i < nombresCiudades.length; i++) {
            Map<String, Object> ciudad = new HashMap<>();
            ciudad.put("id_ciudad", i + 1);
            ciudad.put("nombre", nombresCiudades[i]);
            ciudad.put("pais", "Ecuador");
            ciudades.add(ciudad);
        }

        request.setAttribute("direcciones", direcciones);
        request.setAttribute("ciudades", ciudades);
        
        String mensaje = request.getParameter("msg");
        if ("guardada".equals(mensaje)) {
            request.setAttribute("mensajeExito", "¡Dirección guardada exitosamente!");
        }
        
        request.getRequestDispatcher("/direcciones.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();
        String action = request.getParameter("action");

        if ("guardar".equals(action)) {
            System.out.println("\n========================================");
            System.out.println("GUARDANDO DIRECCIÓN (MODO TEMPORAL)");
            System.out.println("========================================");
            
            String direccion = request.getParameter("direccion");
            String codigoPostal = request.getParameter("codigoPostal");
            String referencia = request.getParameter("referencia");
            String idCiudadStr = request.getParameter("idCiudad");

            System.out.println("Dirección: " + direccion);
            System.out.println("Código Postal: " + codigoPostal);
            System.out.println("Referencia: " + referencia);
            System.out.println("ID Ciudad: " + idCiudadStr);

            // Validaciones
            if (direccion == null || direccion.trim().isEmpty()) {
                System.err.println("ERROR: Dirección vacía");
                response.sendRedirect("DireccionServlet?error=direccion_vacia");
                return;
            }

            if (idCiudadStr == null || idCiudadStr.trim().isEmpty()) {
                System.err.println("ERROR: Ciudad no seleccionada");
                response.sendRedirect("DireccionServlet?error=ciudad_vacia");
                return;
            }

            // Obtener nombre de ciudad
            String[] nombresCiudades = {"Ibarra", "Quito", "Guayaquil", "Cuenca", "Otavalo"};
            int idCiudad = Integer.parseInt(idCiudadStr);
            String nombreCiudad = (idCiudad > 0 && idCiudad <= nombresCiudades.length) 
                                   ? nombresCiudades[idCiudad - 1] 
                                   : "Desconocida";

            // Crear objeto dirección
            Map<String, Object> nuevaDireccion = new HashMap<>();
            nuevaDireccion.put("id_direccion", System.currentTimeMillis()); // ID temporal
            nuevaDireccion.put("direccion", direccion.trim());
            nuevaDireccion.put("codigo_postal", codigoPostal != null ? codigoPostal.trim() : null);
            nuevaDireccion.put("referencia", referencia != null ? referencia.trim() : null);
            nuevaDireccion.put("id_ciudad", idCiudad);
            nuevaDireccion.put("ciudad", nombreCiudad);
            nuevaDireccion.put("pais", "Ecuador");

            // Obtener lista de direcciones de sesión
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> direcciones = (List<Map<String, Object>>) session.getAttribute("direccionesGuardadas");
            if (direcciones == null) {
                direcciones = new ArrayList<>();
            }

            // Agregar nueva dirección
            direcciones.add(nuevaDireccion);
            session.setAttribute("direccionesGuardadas", direcciones);

            // Seleccionar automáticamente esta dirección
            session.setAttribute("idDireccionSeleccionada", nuevaDireccion.get("id_direccion"));
            session.setAttribute("direccionSeleccionada", nuevaDireccion);

            System.out.println("✅ Dirección guardada en sesión");
            System.out.println("✅ ID: " + nuevaDireccion.get("id_direccion"));
            System.out.println("========================================");
            System.out.println("REDIRIGIENDO A checkout-confirm.jsp");
            System.out.println("========================================\n");

            // Redirigir directo al checkout
            response.sendRedirect("checkout-confirm.jsp");
            
        } else if ("seleccionar".equals(action)) {
            String idDireccionStr = request.getParameter("idDireccion");
            System.out.println("Seleccionando dirección: " + idDireccionStr);
            
            if (idDireccionStr != null && !idDireccionStr.isEmpty()) {
                long idDireccion = Long.parseLong(idDireccionStr);
                
                // Buscar la dirección en la lista
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> direcciones = (List<Map<String, Object>>) session.getAttribute("direccionesGuardadas");
                
                if (direcciones != null) {
                    for (Map<String, Object> dir : direcciones) {
                        if (dir.get("id_direccion").equals(idDireccion)) {
                            session.setAttribute("idDireccionSeleccionada", idDireccion);
                            session.setAttribute("direccionSeleccionada", dir);
                            System.out.println("✅ Dirección seleccionada: " + dir.get("direccion"));
                            break;
                        }
                    }
                }
                
                response.sendRedirect("checkout-confirm.jsp");
            } else {
                response.sendRedirect("DireccionServlet?error=no_seleccionada");
            }
            
        } else if ("eliminar".equals(action)) {
            String idDireccionStr = request.getParameter("idDireccion");
            System.out.println("Eliminando dirección: " + idDireccionStr);
            
            if (idDireccionStr != null) {
                long idDireccion = Long.parseLong(idDireccionStr);
                
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> direcciones = (List<Map<String, Object>>) session.getAttribute("direccionesGuardadas");
                
                if (direcciones != null) {
                    direcciones.removeIf(dir -> dir.get("id_direccion").equals(idDireccion));
                    session.setAttribute("direccionesGuardadas", direcciones);
                    
                    // Si se eliminó la dirección seleccionada, limpiar sesión
                    Object idSeleccionada = session.getAttribute("idDireccionSeleccionada");
                    if (idSeleccionada != null && idSeleccionada.equals(idDireccion)) {
                        session.removeAttribute("idDireccionSeleccionada");
                        session.removeAttribute("direccionSeleccionada");
                    }
                    
                    System.out.println("✅ Dirección eliminada");
                }
            }
            
            response.sendRedirect("DireccionServlet");
        }
    }
}