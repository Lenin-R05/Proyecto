package com.upec.proyecto.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.*;

/** Muestra la factura; si no hay pedidoActual, crea PROFORMA con el carrito */
@WebServlet(name = "FacturaServlet", urlPatterns = {"/FacturaServlet"})
public class FacturaServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String action = req.getParameter("action");
        if (action == null) action = "ver";

        if ("ver".equalsIgnoreCase(action)) {
            mostrarFactura(req, resp);
        } else {
            resp.sendRedirect(req.getContextPath() + "/ShopServlet?action=listar");
        }
    }

    private void mostrarFactura(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();
        @SuppressWarnings("unchecked")
        Map<String, Object> pedido = (Map<String, Object>) session.getAttribute("pedidoActual");

        if (pedido == null) {
            // Generar proforma desde carrito para que "Ver Factura" siempre tenga algo
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> carrito = (List<Map<String, Object>>) session.getAttribute("carrito");
            if (carrito == null || carrito.isEmpty()) {
                response.sendRedirect(request.getContextPath() + "/ShopServlet?action=verCarrito");
                return;
            }

            double subtotal = 0.0;
            List<Map<String, Object>> productos = new ArrayList<>();
            for (Map<String, Object> it : carrito) {
                int cantidad = ((Number) it.get("cantidad")).intValue();
                double precio = ((Number) it.get("precio")).doubleValue();
                double sub = cantidad * precio;
                Map<String, Object> p = new HashMap<>();
                p.put("id_producto", it.get("id"));
                p.put("nombre", it.get("nombre"));
                p.put("precio", precio);
                p.put("cantidad", cantidad);
                p.put("subtotal", sub);
                p.put("imagen_url", it.get("imagen_url"));
                productos.add(p);
                subtotal += sub;
            }
            double iva = subtotal * 0.15;
            double costoEnvio = subtotal >= 100 ? 0.0 : 5.0;
            double total = subtotal + iva + costoEnvio;

            Map<String, Object> cliente = new HashMap<>();
            cliente.put("nombre", "Cliente");
            cliente.put("email", "");
            cliente.put("telefono", "");
            cliente.put("ciudad", "");
            cliente.put("direccion", "");
            cliente.put("tipoDocumento", "Cédula");
            cliente.put("numeroDocumento", "");

            Map<String, Object> direccion = new HashMap<>();
            direccion.put("direccion", "");
            direccion.put("ciudad", "");
            direccion.put("pais", "Ecuador");

            pedido = new HashMap<>();
            pedido.put("numero_factura", "PROFORMA-" + new SimpleDateFormat("yyyyMMddHHmmss").format(new Date()));
            pedido.put("fecha", new SimpleDateFormat("dd/MM/yyyy HH:mm").format(new Date()));
            pedido.put("fecha_objeto", new Date());
            pedido.put("metodo_pago", "pendiente");
            pedido.put("estado", "PENDIENTE");
            pedido.put("productos", productos);
            pedido.put("subtotal", subtotal);
            pedido.put("iva", iva);
            pedido.put("costo_envio", costoEnvio);
            pedido.put("total", total);
            pedido.put("cliente", cliente);
            pedido.put("direccion", direccion);

            session.setAttribute("pedidoActual", pedido);
        }

        request.getRequestDispatcher("/factura.jsp").forward(request, response);
    }
}
