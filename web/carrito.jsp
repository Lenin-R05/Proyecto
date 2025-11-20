<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.*" %>
<%@ page import="java.text.NumberFormat" %>
<%
    @SuppressWarnings("unchecked")
    List<Map<String, Object>> carrito = (List<Map<String, Object>>) request.getAttribute("carrito");
    
    if (carrito == null) {
        carrito = new ArrayList<>();
    }
    
    Double subtotal = (Double) request.getAttribute("subtotal");
    Double iva = (Double) request.getAttribute("iva");
    Double costoEnvio = (Double) request.getAttribute("costoEnvio");
    Double total = (Double) request.getAttribute("total");
    
    if (subtotal == null) subtotal = 0.0;
    if (iva == null) iva = 0.0;
    if (costoEnvio == null) costoEnvio = 0.0;
    if (total == null) total = 0.0;
    
    NumberFormat formatoMoneda = NumberFormat.getCurrencyInstance(new Locale("es", "EC"));
    formatoMoneda.setCurrency(java.util.Currency.getInstance("USD"));
    String cpath = request.getContextPath();
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Carrito de Compras</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css" rel="stylesheet">
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            min-height: 100vh; padding: 20px;
            font-family: 'Segoe UI', sans-serif;
        }
        .container-carrito {
            max-width: 1200px; margin: 0 auto;
            background: #fff; border-radius: 20px;
            padding: 40px; box-shadow: 0 15px 60px rgba(0,0,0,.3);
        }
        .header-carrito {
            display: flex; justify-content: space-between;
            align-items: center; margin-bottom: 30px;
            padding-bottom: 20px; border-bottom: 3px solid #667eea;
        }
        .header-carrito h1 {
            color: #667eea; font-weight: 800;
            display: flex; align-items: center; gap: 15px;
        }
        .btn-volver {
            background: linear-gradient(135deg, #6c757d, #5a6268);
            color: #fff; padding: 12px 25px; border-radius: 10px;
            text-decoration: none; font-weight: 600;
            display: flex; align-items: center; gap: 10px;
            transition: all .3s;
        }
        .btn-volver:hover {
            transform: translateY(-2px);
            box-shadow: 0 5px 20px rgba(0,0,0,.3);
            color: #fff;
        }
        .carrito-vacio {
            text-align: center; padding: 60px 20px;
        }
        .carrito-vacio i {
            font-size: 100px; color: #ccc; margin-bottom: 20px;
        }
        .carrito-vacio h3 { color: #666; margin-bottom: 15px; }
        .tabla-carrito {
            margin: 30px 0; overflow-x: auto;
        }
        .tabla-carrito table {
            width: 100%; border-collapse: separate;
            border-spacing: 0; border-radius: 12px; overflow: hidden;
        }
        .tabla-carrito thead {
            background: linear-gradient(135deg, #667eea, #764ba2);
            color: #fff;
        }
        .tabla-carrito th {
            padding: 15px; text-align: left; font-weight: 700;
        }
        .tabla-carrito td {
            padding: 20px 15px; border-bottom: 1px solid #e9ecef;
            vertical-align: middle;
        }
        .tabla-carrito tbody tr:hover {
            background: #f8f9fa;
        }
        .producto-img {
            width: 80px; height: 80px; object-fit: cover;
            border-radius: 10px;
        }
        .producto-nombre {
            font-weight: 600; color: #333;
        }
        .input-cantidad {
            width: 70px; padding: 8px; text-align: center;
            border: 2px solid #e9ecef; border-radius: 8px;
        }
        .btn-accion {
            padding: 8px 15px; border: none; border-radius: 8px;
            cursor: pointer; font-weight: 600; transition: all .3s;
        }
        .btn-eliminar {
            background: #dc3545; color: #fff;
        }
        .btn-eliminar:hover {
            background: #c82333;
        }
        .btn-actualizar {
            background: #17a2b8; color: #fff;
        }
        .btn-actualizar:hover {
            background: #138496;
        }
        .resumen-compra {
            background: linear-gradient(135deg, #f8f9fa, #e9ecef);
            padding: 30px; border-radius: 15px; margin-top: 30px;
        }
        .resumen-row {
            display: flex; justify-content: space-between;
            padding: 12px 0; border-bottom: 1px solid #ddd;
        }
        .resumen-row.total {
            border-top: 3px solid #667eea; margin-top: 15px;
            padding-top: 20px; font-size: 24px; font-weight: 800;
            color: #667eea;
        }
        .btn-checkout {
            width: 100%; background: linear-gradient(135deg, #28a745, #20c997);
            color: #fff; border: none; padding: 20px;
            border-radius: 12px; font-weight: 700; font-size: 18px;
            margin-top: 20px; cursor: pointer; transition: all .3s;
        }
        .btn-checkout:hover {
            background: linear-gradient(135deg, #20c997, #28a745);
            transform: scale(1.02);
        }
        .btn-vaciar {
            background: #dc3545; color: #fff; padding: 10px 20px;
            border: none; border-radius: 8px; font-weight: 600;
            cursor: pointer; transition: all .3s;
        }
        .btn-vaciar:hover {
            background: #c82333;
        }
        @media (max-width: 768px) {
            .container-carrito { padding: 20px; }
            .tabla-carrito th, .tabla-carrito td { padding: 10px 8px; font-size: 14px; }
            .producto-img { width: 60px; height: 60px; }
        }
    </style>
</head>
<body>
    <div class="container-carrito">
        <div class="header-carrito">
            <h1>
                <i class="fas fa-shopping-cart"></i>
                Carrito de Compras
            </h1>
            <div>
                <a href="<%= cpath %>/ShopServlet" class="btn-volver">
                    <i class="fas fa-arrow-left"></i>
                    Seguir Comprando
                </a>
            </div>
        </div>
        
        <% if (carrito.isEmpty()) { %>
            <div class="carrito-vacio">
                <i class="fas fa-shopping-cart"></i>
                <h3>Tu carrito está vacío</h3>
                <p>Agrega productos para comenzar tu compra</p>
                <a href="<%= cpath %>/ShopServlet" class="btn-checkout" style="max-width: 300px; margin: 20px auto;">
                    <i class="fas fa-shopping-bag"></i> Ir a la Tienda
                </a>
            </div>
        <% } else { %>
            <div class="d-flex justify-content-end mb-3">
                <form action="<%= cpath %>/ShopServlet" method="post" style="display:inline;">
                    <input type="hidden" name="action" value="vaciar">
                    <button type="submit" class="btn-vaciar" onclick="return confirm('¿Vaciar todo el carrito?')">
                        <i class="fas fa-trash"></i> Vaciar Carrito
                    </button>
                </form>
            </div>
            
            <div class="tabla-carrito">
                <table>
                    <thead>
                        <tr>
                            <th>Imagen</th>
                            <th>Producto</th>
                            <th>Precio</th>
                            <th>Cantidad</th>
                            <th>Subtotal</th>
                            <th>Acciones</th>
                        </tr>
                    </thead>
                    <tbody>
                        <% for (Map<String, Object> item : carrito) {
                            int id = ((Number) item.get("id")).intValue();
                            String nombre = (String) item.get("nombre");
                            double precio = ((Number) item.get("precio")).doubleValue();
                            int cantidad = ((Number) item.get("cantidad")).intValue();
                            double subtotalItem = precio * cantidad;
                            String imagenUrl = (String) item.get("imagen_url");
                        %>
                            <tr>
                                <td>
                                    <img src="<%= imagenUrl %>" alt="<%= nombre %>" class="producto-img"
                                         onerror="this.src='<%= cpath %>/assets/img/no-image.png'">
                                </td>
                                <td>
                                    <div class="producto-nombre"><%= nombre %></div>
                                    <small>ID: <%= id %></small>
                                </td>
                                <td><%= formatoMoneda.format(precio) %></td>
                                <td>
                                    <form action="<%= cpath %>/ShopServlet" method="post" style="display:inline;">
                                        <input type="hidden" name="action" value="actualizar">
                                        <input type="hidden" name="id" value="<%= id %>">
                                        <input type="number" name="cantidad" value="<%= cantidad %>" 
                                               min="1" max="99" class="input-cantidad">
                                        <button type="submit" class="btn-accion btn-actualizar">
                                            <i class="fas fa-sync"></i>
                                        </button>
                                    </form>
                                </td>
                                <td><strong><%= formatoMoneda.format(subtotalItem) %></strong></td>
                                <td>
                                    <form action="<%= cpath %>/ShopServlet" method="post" style="display:inline;">
                                        <input type="hidden" name="action" value="eliminar">
                                        <input type="hidden" name="id" value="<%= id %>">
                                        <button type="submit" class="btn-accion btn-eliminar"
                                                onclick="return confirm('¿Eliminar este producto?')">
                                            <i class="fas fa-trash"></i>
                                        </button>
                                    </form>
                                </td>
                            </tr>
                        <% } %>
                    </tbody>
                </table>
            </div>
            
            <div class="resumen-compra">
                <h4 style="color:#667eea; margin-bottom:20px;">Resumen de Compra</h4>
                <div class="resumen-row">
                    <span>Subtotal:</span>
                    <strong><%= formatoMoneda.format(subtotal) %></strong>
                </div>
                <div class="resumen-row">
                    <span>IVA (15%):</span>
                    <strong><%= formatoMoneda.format(iva) %></strong>
                </div>
                <div class="resumen-row">
                    <span>Envío:</span>
                    <strong><%= costoEnvio > 0 ? formatoMoneda.format(costoEnvio) : "GRATIS" %></strong>
                </div>
                <div class="resumen-row total">
                    <span>TOTAL:</span>
                    <span><%= formatoMoneda.format(total) %></span>
                </div>
                
                <a href="<%= cpath %>/checkout.jsp" class="btn-checkout">
                    <i class="fas fa-credit-card"></i> Proceder al Pago
                </a>
            </div>
        <% } %>
    </div>
</body>
</html>