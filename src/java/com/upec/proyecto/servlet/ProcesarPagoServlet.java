package com.tuapp.servlets;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * Servlet para procesar el pago y generar la factura
 */
@WebServlet("/ProcesarPagoServlet")
public class ProcesarPagoServlet extends HttpServlet {
    
    private static final long serialVersionUID = 1L;
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        // Configurar encoding
        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");
        
        HttpSession session = request.getSession();
        
        try {
            // ========================================
            // 1. OBTENER DATOS DEL FORMULARIO
            // ========================================
            String nombreCompleto = request.getParameter("nombre");
            String tipoDocumento = request.getParameter("tipoDocumento");
            String numeroDocumento = request.getParameter("numeroDocumento");
            String email = request.getParameter("email");
            String telefono = request.getParameter("telefono");
            String ciudad = request.getParameter("ciudad");
            String direccionCompleta = request.getParameter("direccion");
            String pais = request.getParameter("pais");
            String codigoPostal = request.getParameter("codigoPostal");
            String referencia = request.getParameter("referencia");
            String metodoPago = request.getParameter("metodoPago");
            
            // Validaciones básicas
            if (nombreCompleto == null || email == null || telefono == null || 
                ciudad == null || direccionCompleta == null || metodoPago == null) {
                response.sendRedirect(request.getContextPath() + "/checkout.jsp?error=datos_incompletos");
                return;
            }
            
            // ========================================
            // 2. OBTENER CARRITO DE LA SESIÓN
            // ========================================
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> carrito = (List<Map<String, Object>>) session.getAttribute("carrito");
            
            if (carrito == null || carrito.isEmpty()) {
                response.sendRedirect(request.getContextPath() + "/ShopServlet?error=carrito_vacio");
                return;
            }
            
            // ========================================
            // 3. PROCESAR PRODUCTOS Y CALCULAR TOTALES
            // ========================================
            double subtotal = 0.0;
            List<Map<String, Object>> productosFactura = new ArrayList<>();
            String contextPath = request.getContextPath();
            
            for (Map<String, Object> item : carrito) {
                Map<String, Object> producto = new HashMap<>();
                
                // Información del producto
                producto.put("id_producto", item.get("id"));
                producto.put("nombre", item.get("nombre"));
                
                // Precio y cantidad
                double precio = ((Number) item.get("precio")).doubleValue();
                int cantidad = ((Number) item.get("cantidad")).intValue();
                double subtotalProducto = precio * cantidad;
                
                producto.put("precio", precio);
                producto.put("cantidad", cantidad);
                producto.put("subtotal", subtotalProducto);
                
                // ⭐⭐⭐ CONFIGURACIÓN DE IMÁGENES ⭐⭐⭐
                // OPCIÓN 1: Si el carrito ya tiene imagen_url
                if (item.containsKey("imagen_url") && item.get("imagen_url") != null 
                    && !item.get("imagen_url").toString().trim().isEmpty()) {
                    producto.put("imagen_url", item.get("imagen_url"));
                } 
                // OPCIÓN 2: Generar ruta por ID (MÁS COMÚN)
                else {
                    String idProducto = item.get("id").toString();
                    producto.put("imagen_url", contextPath + "/assets/img/productos/" + idProducto + ".jpg");
                }
                
                productosFactura.add(producto);
                subtotal += subtotalProducto;
            }
            
            // ========================================
            // 4. CALCULAR IMPUESTOS Y ENVÍO
            // ========================================
            double iva = subtotal * 0.15; // 15% IVA Ecuador
            double costoEnvio = calcularCostoEnvio(ciudad, subtotal);
            double total = subtotal + iva + costoEnvio;
            
            // ========================================
            // 5. GENERAR NÚMERO DE FACTURA ÚNICO
            // ========================================
            String numeroFactura = generarNumeroFactura();
            
            // ========================================
            // 6. CREAR OBJETO PEDIDO COMPLETO
            // ========================================
            Map<String, Object> pedido = new HashMap<>();
            
            // Información de la factura
            pedido.put("numero_factura", numeroFactura);
            Date fechaActual = new Date();
            pedido.put("fecha_objeto", fechaActual);
            pedido.put("fecha", new SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(fechaActual));
            pedido.put("metodo_pago", metodoPago);
            pedido.put("estado", "CONFIRMADO");
            
            // Datos del cliente
            Map<String, Object> cliente = new HashMap<>();
            cliente.put("nombre", nombreCompleto);
            cliente.put("tipoDocumento", tipoDocumento != null ? tipoDocumento : "Cédula");
            cliente.put("numeroDocumento", numeroDocumento);
            cliente.put("email", email);
            cliente.put("telefono", telefono);
            cliente.put("ciudad", ciudad);
            cliente.put("direccion", direccionCompleta);
            pedido.put("cliente", cliente);
            
            // Dirección de envío
            Map<String, Object> direccion = new HashMap<>();
            direccion.put("direccion", direccionCompleta);
            direccion.put("ciudad", ciudad);
            direccion.put("pais", pais != null ? pais : "Ecuador");
            direccion.put("codigo_postal", codigoPostal != null ? codigoPostal : "");
            direccion.put("referencia", referencia != null ? referencia : "");
            pedido.put("direccion", direccion);
            
            // Productos
            pedido.put("productos", productosFactura);
            
            // Totales
            pedido.put("subtotal", subtotal);
            pedido.put("iva", iva);
            pedido.put("costo_envio", costoEnvio);
            pedido.put("total", total);
            
            // ========================================
            // 7. GUARDAR EN SESIÓN
            // ========================================
            session.setAttribute("pedidoActual", pedido);
            session.setAttribute("numeroFactura", numeroFactura);
            session.setAttribute("totalPedido", String.format("%.2f", total));
            
            // ========================================
            // 8. OPCIONAL: GUARDAR EN BASE DE DATOS
            // ========================================
            // Descomenta si tienes BD configurada
            // guardarPedidoEnBD(pedido);
            
            // ========================================
            // 9. ENVIAR EMAIL (OPCIONAL)
            // ========================================
            // enviarEmailConfirmacion(email, pedido);
            
            // ========================================
            // 10. LIMPIAR CARRITO
            // ========================================
            session.removeAttribute("carrito");
            
            // ========================================
            // 11. REDIRECCIONAR A CONFIRMACIÓN
            // ========================================
            response.sendRedirect(request.getContextPath() + "/confirmacion-pago.jsp");
            
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect(request.getContextPath() + "/checkout.jsp?error=proceso_fallido");
        }
    }
    
    /**
     * Genera un número de factura único
     */
    private String generarNumeroFactura() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
        String timestamp = sdf.format(new Date());
        int random = (int) (Math.random() * 1000);
        return "FAC-" + timestamp + "-" + String.format("%03d", random);
    }
    
    /**
     * Calcula el costo de envío según la ciudad y subtotal
     */
    private double calcularCostoEnvio(String ciudad, double subtotal) {
        // Envío gratis para compras mayores a $100
        if (subtotal >= 100.0) {
            return 0.0;
        }
        
        // Costos por ciudad (ejemplo)
        if (ciudad != null) {
            ciudad = ciudad.toLowerCase();
            if (ciudad.contains("quito") || ciudad.contains("guayaquil")) {
                return 3.00;
            } else if (ciudad.contains("cuenca") || ciudad.contains("ambato")) {
                return 4.00;
            }
        }
        
        // Costo estándar
        return 5.00;
    }
    
    /**
     * Método para guardar en base de datos (IMPLEMENTAR SEGÚN TU BD)
     */
    @SuppressWarnings("unused")
    private void guardarPedidoEnBD(Map<String, Object> pedido) {
        /*
        try {
            Connection conn = obtenerConexion();
            
            // 1. Insertar pedido principal
            String sqlPedido = "INSERT INTO pedidos (numero_factura, fecha, total, subtotal, " +
                              "iva, costo_envio, estado, metodo_pago, cliente_email, cliente_nombre) " +
                              "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
            
            PreparedStatement ps = conn.prepareStatement(sqlPedido, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, (String) pedido.get("numero_factura"));
            ps.setTimestamp(2, new Timestamp(((Date) pedido.get("fecha_objeto")).getTime()));
            ps.setDouble(3, ((Number) pedido.get("total")).doubleValue());
            ps.setDouble(4, ((Number) pedido.get("subtotal")).doubleValue());
            ps.setDouble(5, ((Number) pedido.get("iva")).doubleValue());
            ps.setDouble(6, ((Number) pedido.get("costo_envio")).doubleValue());
            ps.setString(7, (String) pedido.get("estado"));
            ps.setString(8, (String) pedido.get("metodo_pago"));
            
            Map<String, Object> cliente = (Map<String, Object>) pedido.get("cliente");
            ps.setString(9, (String) cliente.get("email"));
            ps.setString(10, (String) cliente.get("nombre"));
            
            ps.executeUpdate();
            
            // Obtener ID del pedido insertado
            ResultSet rs = ps.getGeneratedKeys();
            int idPedido = 0;
            if (rs.next()) {
                idPedido = rs.getInt(1);
            }
            
            // 2. Insertar productos del pedido
            String sqlDetalle = "INSERT INTO detalle_pedido (id_pedido, id_producto, " +
                               "nombre_producto, cantidad, precio_unitario, subtotal, imagen_url) " +
                               "VALUES (?, ?, ?, ?, ?, ?, ?)";
            
            PreparedStatement psDetalle = conn.prepareStatement(sqlDetalle);
            List<Map<String, Object>> productos = (List<Map<String, Object>>) pedido.get("productos");
            
            for (Map<String, Object> prod : productos) {
                psDetalle.setInt(1, idPedido);
                psDetalle.setObject(2, prod.get("id_producto"));
                psDetalle.setString(3, (String) prod.get("nombre"));
                psDetalle.setInt(4, ((Number) prod.get("cantidad")).intValue());
                psDetalle.setDouble(5, ((Number) prod.get("precio")).doubleValue());
                psDetalle.setDouble(6, ((Number) prod.get("subtotal")).doubleValue());
                psDetalle.setString(7, (String) prod.get("imagen_url"));
                psDetalle.addBatch();
            }
            
            psDetalle.executeBatch();
            
            conn.close();
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        */
    }
}