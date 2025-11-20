package com.upec.proyecto.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.*;

/** Procesa "Confirmar y Pagar" y genera pedidoActual en sesión */
@WebServlet(name = "PagoServlet", urlPatterns = {"/PagoServlet"})
public class PagoServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");
        if (!"procesarPago".equalsIgnoreCase(action)) {
            response.sendRedirect(request.getContextPath() + "/ShopServlet?action=verCarrito");
            return;
        }

        HttpSession session = request.getSession();

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> carrito = (List<Map<String, Object>>) session.getAttribute("carrito");
        if (carrito == null || carrito.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/ShopServlet?action=verCarrito");
            return;
        }

        // Productos y totales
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
            p.put("imagen_url", it.getOrDefault("imagen_url", null));
            productos.add(p);
            subtotal += sub;
        }
        double iva = subtotal * 0.15;
        double costoEnvio = subtotal >= 100 ? 0.0 : 5.0;
        double total = subtotal + iva + costoEnvio;

        // Cliente / dirección
        Map<String, Object> cliente = new HashMap<>();
        cliente.put("nombre", request.getParameter("nombre"));
        cliente.put("email", request.getParameter("email"));
        cliente.put("telefono", request.getParameter("telefono"));
        cliente.put("ciudad", request.getParameter("ciudad"));
        cliente.put("direccion", request.getParameter("direccion"));
        cliente.put("tipoDocumento", Optional.ofNullable(request.getParameter("tipoDocumento")).orElse("Cédula"));
        cliente.put("numeroDocumento", Optional.ofNullable(request.getParameter("numeroDocumento")).orElse(""));

        Map<String, Object> direccion = new HashMap<>();
        direccion.put("direccion", request.getParameter("direccion"));
        direccion.put("ciudad", request.getParameter("ciudad"));
        direccion.put("pais", "Ecuador");
        direccion.put("codigo_postal", request.getParameter("codigo_postal"));
        direccion.put("referencia", request.getParameter("referencia"));

        // Método de pago
        String metodoPago = request.getParameter("metodoPago");
        if (metodoPago == null || metodoPago.isBlank()) metodoPago = "efectivo";

        // Número de factura
        String numeroFactura = new SimpleDateFormat("yyyyMMddHHmmss").format(new Date())
                + "-" + (int)(Math.random()*900 + 100);

        // Pedido
        Map<String, Object> pedido = new HashMap<>();
        pedido.put("numero_factura", numeroFactura);
        pedido.put("fecha", new SimpleDateFormat("dd/MM/yyyy HH:mm").format(new Date()));
        pedido.put("fecha_objeto", new Date());
        pedido.put("metodo_pago", metodoPago);
        pedido.put("estado", "PAGADO");
        pedido.put("productos", productos);
        pedido.put("subtotal", subtotal);
        pedido.put("iva", iva);
        pedido.put("costo_envio", costoEnvio);
        pedido.put("total", total);
        pedido.put("cliente", cliente);
        pedido.put("direccion", direccion);

        // Guardar en sesión
        session.setAttribute("pedidoActual", pedido);
        session.removeAttribute("carrito"); // opcional: vaciar

        // Ir a factura con bandera de pagado
        response.sendRedirect(request.getContextPath() + "/FacturaServlet?action=ver&pagado=1");
    }
}
