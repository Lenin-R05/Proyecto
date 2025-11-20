<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.*" %>
<%@ page import="java.text.NumberFormat" %>
<%
    // Obtener carrito
    @SuppressWarnings("unchecked")
    Map<Integer, Map<String, Object>> cart = (Map<Integer, Map<String, Object>>) session.getAttribute("cart");
    
    // Obtener dirección seleccionada
    @SuppressWarnings("unchecked")
    Map<String, Object> direccion = (Map<String, Object>) session.getAttribute("direccionSeleccionada");
    
    // Si no hay carrito o dirección, redirigir
    if (cart == null || cart.isEmpty()) {
        response.sendRedirect("ShopServlet");
        return;
    }
    
    if (direccion == null) {
        response.sendRedirect("DireccionServlet");
        return;
    }
    
    // Calcular totales
    double subtotal = 0.0;
    for (Map<String, Object> item : cart.values()) {
        double precio = ((Number) item.get("precio")).doubleValue();
        int cantidad = ((Number) item.get("cantidad")).intValue();
        subtotal += precio * cantidad;
    }
    
    double costoEnvio = 5.00; // Costo fijo de envío
    double total = subtotal + costoEnvio;
    
    // Formatear moneda
    NumberFormat formatoMoneda = NumberFormat.getCurrencyInstance(new Locale("es", "EC"));
    formatoMoneda.setCurrency(java.util.Currency.getInstance("USD"));
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Confirmar Pedido</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
    <style>
        body {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            min-height: 100vh;
            padding: 40px 0;
        }
        
        .container-checkout {
            max-width: 1000px;
            margin: 0 auto;
            background: white;
            border-radius: 20px;
            box-shadow: 0 10px 50px rgba(0,0,0,0.3);
            padding: 40px;
        }
        
        .header-checkout {
            text-align: center;
            margin-bottom: 40px;
            padding-bottom: 20px;
            border-bottom: 3px solid #667eea;
        }
        
        .header-checkout h1 {
            color: #667eea;
            font-weight: bold;
        }
        
        .section-card {
            background: #f8f9fa;
            border-radius: 15px;
            padding: 25px;
            margin-bottom: 25px;
            border: 2px solid #e9ecef;
        }
        
        .section-title {
            color: #667eea;
            font-weight: bold;
            font-size: 20px;
            margin-bottom: 20px;
            display: flex;
            align-items: center;
            gap: 10px;
        }
        
        .producto-item {
            display: flex;
            justify-content: space-between;
            align-items: center;
            padding: 15px;
            background: white;
            border-radius: 10px;
            margin-bottom: 10px;
        }
        
        .producto-info {
            display: flex;
            align-items: center;
            gap: 15px;
        }
        
        .producto-imagen {
            width: 60px;
            height: 60px;
            object-fit: cover;
            border-radius: 8px;
            border: 2px solid #e9ecef;
        }
        
        .producto-detalles h6 {
            margin: 0;
            color: #333;
            font-weight: bold;
        }
        
        .producto-detalles small {
            color: #666;
        }
        
        .direccion-info {
            background: white;
            padding: 20px;
            border-radius: 10px;
            border-left: 4px solid #667eea;
        }
        
        .direccion-info p {
            margin: 8px 0;
            color: #333;
        }
        
        .direccion-info i {
            color: #667eea;
            margin-right: 8px;
            width: 20px;
        }
        
        .btn-cambiar {
            background: white;
            color: #667eea;
            border: 2px solid #667eea;
            padding: 8px 20px;
            border-radius: 8px;
            font-weight: 600;
            transition: all 0.3s;
            text-decoration: none;
        }
        
        .btn-cambiar:hover {
            background: #667eea;
            color: white;
        }
        
        .metodos-pago {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
            gap: 15px;
            margin-top: 20px;
        }
        
        .metodo-pago {
            background: white;
            border: 3px solid #e9ecef;
            border-radius: 12px;
            padding: 20px;
            text-align: center;
            cursor: pointer;
            transition: all 0.3s;
        }
        
        .metodo-pago:hover {
            border-color: #667eea;
            transform: translateY(-3px);
            box-shadow: 0 5px 15px rgba(102, 126, 234, 0.3);
        }
        
        .metodo-pago.selected {
            border-color: #667eea;
            background: linear-gradient(135deg, #f0f3ff 0%, #faf5ff 100%);
        }
        
        .metodo-pago input[type="radio"] {
            display: none;
        }
        
        .metodo-pago i {
            font-size: 36px;
            color: #667eea;
            margin-bottom: 10px;
        }
        
        .metodo-pago h6 {
            margin: 0;
            font-weight: bold;
            color: #333;
        }
        
        .totales {
            background: white;
            padding: 20px;
            border-radius: 10px;
        }
        
        .total-row {
            display: flex;
            justify-content: space-between;
            padding: 10px 0;
            border-bottom: 1px solid #e9ecef;
        }
        
        .total-row.final {
            border-bottom: none;
            border-top: 2px solid #667eea;
            margin-top: 10px;
            padding-top: 15px;
            font-size: 24px;
            font-weight: bold;
            color: #667eea;
        }
        
        .btn-finalizar {
            background: linear-gradient(135deg, #28a745 0%, #20c997 100%);
            color: white;
            border: none;
            padding: 18px 40px;
            border-radius: 12px;
            font-weight: bold;
            font-size: 20px;
            width: 100%;
            margin-top: 30px;
            transition: all 0.3s;
        }
        
        .btn-finalizar:hover {
            transform: translateY(-2px);
            box-shadow: 0 8px 25px rgba(40, 167, 69, 0.4);
        }
        
        .btn-finalizar:disabled {
            background: #ccc;
            cursor: not-allowed;
        }
        
        .alert-warning {
            background: #fff3cd;
            border-color: #ffc107;
            color: #856404;
            border-radius: 10px;
            padding: 15px;
        }
    </style>
</head>
<body>
    <div class="container">
        <div class="container-checkout">
            <div class="header-checkout">
                <h1>🛒 Confirmar Pedido</h1>
                <p class="text-muted">Revisa tu pedido antes de finalizar la compra</p>
            </div>

            <!-- RESUMEN DEL CARRITO -->
            <div class="section-card">
                <div class="section-title">
                    <i class="fas fa-shopping-bag"></i>
                    Productos (<%= cart.size() %>)
                </div>
                <% for (Map<String, Object> item : cart.values()) { %>
                    <div class="producto-item">
                        <div class="producto-info">
                            <% if (item.get("imagen") != null) { %>
                                <img src="<%= item.get("imagen") %>" alt="<%= item.get("nombre") %>" class="producto-imagen">
                            <% } else { %>
                                <div class="producto-imagen" style="background: #e9ecef; display: flex; align-items: center; justify-content: center;">
                                    <i class="fas fa-image" style="color: #ccc;"></i>
                                </div>
                            <% } %>
                            <div class="producto-detalles">
                                <h6><%= item.get("nombre") %></h6>
                                <small>Cantidad: <%= item.get("cantidad") %></small>
                            </div>
                        </div>
                        <div class="text-end">
                            <strong><%= formatoMoneda.format(((Number) item.get("precio")).doubleValue() * ((Number) item.get("cantidad")).intValue()) %></strong>
                        </div>
                    </div>
                <% } %>
            </div>

            <!-- DIRECCIÓN DE ENVÍO -->
            <div class="section-card">
                <div class="section-title">
                    <i class="fas fa-map-marker-alt"></i>
                    Dirección de Envío
                    <div style="margin-left: auto;">
                        <a href="DireccionServlet" class="btn-cambiar">
                            <i class="fas fa-edit"></i> Cambiar
                        </a>
                    </div>
                </div>
                <div class="direccion-info">
                    <p><i class="fas fa-home"></i> <strong><%= direccion.get("direccion") %></strong></p>
                    <p><i class="fas fa-city"></i> <%= direccion.get("ciudad") %>, <%= direccion.get("pais") %></p>
                    <% if (direccion.get("codigo_postal") != null) { %>
                        <p><i class="fas fa-mail-bulk"></i> CP: <%= direccion.get("codigo_postal") %></p>
                    <% } %>
                    <% if (direccion.get("referencia") != null && !direccion.get("referencia").toString().isEmpty()) { %>
                        <p><i class="fas fa-info-circle"></i> <em><%= direccion.get("referencia") %></em></p>
                    <% } %>
                </div>
            </div>

            <!-- MÉTODO DE PAGO -->
            <div class="section-card">
                <div class="section-title">
                    <i class="fas fa-credit-card"></i>
                    Método de Pago
                </div>
                
                <div class="alert alert-warning">
                    <i class="fas fa-info-circle"></i> <strong>Importante:</strong> Selecciona tu método de pago preferido
                </div>

                <form id="formPago" action="PagoServlet" method="POST">
                    <div class="metodos-pago">
                        <!-- EFECTIVO -->
                        <label class="metodo-pago" for="efectivo">
                            <input type="radio" name="metodoPago" id="efectivo" value="efectivo" required>
                            <i class="fas fa-money-bill-wave"></i>
                            <h6>Efectivo</h6>
                            <small class="text-muted">Pago contra entrega</small>
                        </label>

                        <!-- TARJETA -->
                        <label class="metodo-pago" for="tarjeta">
                            <input type="radio" name="metodoPago" id="tarjeta" value="tarjeta" required>
                            <i class="fas fa-credit-card"></i>
                            <h6>Tarjeta</h6>
                            <small class="text-muted">Débito o Crédito</small>
                        </label>

                        <!-- TRANSFERENCIA -->
                        <label class="metodo-pago" for="transferencia">
                            <input type="radio" name="metodoPago" id="transferencia" value="transferencia" required>
                            <i class="fas fa-exchange-alt"></i>
                            <h6>Transferencia</h6>
                            <small class="text-muted">Bancaria</small>
                        </label>
                    </div>

                    <!-- TOTALES -->
                    <div class="section-card mt-4">
                        <div class="section-title">
                            <i class="fas fa-calculator"></i>
                            Resumen del Pedido
                        </div>
                        <div class="totales">
                            <div class="total-row">
                                <span>Subtotal:</span>
                                <strong><%= formatoMoneda.format(subtotal) %></strong>
                            </div>
                            <div class="total-row">
                                <span>Costo de Envío:</span>
                                <strong><%= formatoMoneda.format(costoEnvio) %></strong>
                            </div>
                            <div class="total-row final">
                                <span>TOTAL:</span>
                                <span><%= formatoMoneda.format(total) %></span>
                            </div>
                        </div>
                    </div>

                    <!-- BOTÓN FINALIZAR -->
                    <button type="submit" class="btn btn-finalizar" id="btnFinalizar" disabled>
                        <i class="fas fa-check-circle"></i> Finalizar Pedido
                    </button>
                </form>
            </div>

            <!-- BOTÓN VOLVER -->
            <div class="text-center mt-3">
                <a href="DireccionServlet" class="btn btn-link">
                    <i class="fas fa-arrow-left"></i> Volver a Direcciones
                </a>
            </div>
        </div>
    </div>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
    <script>
        // Manejo de selección de método de pago
        const metodosPago = document.querySelectorAll('.metodo-pago');
        const btnFinalizar = document.getElementById('btnFinalizar');
        
        metodosPago.forEach(metodo => {
            metodo.addEventListener('click', function() {
                // Quitar selección de todos
                metodosPago.forEach(m => m.classList.remove('selected'));
                
                // Marcar como seleccionado
                this.classList.add('selected');
                
                // Marcar el radio button
                const radio = this.querySelector('input[type="radio"]');
                radio.checked = true;
                
                // Habilitar botón
                btnFinalizar.disabled = false;
            });
        });

        // Validar antes de enviar
        document.getElementById('formPago').addEventListener('submit', function(e) {
            const metodoPago = document.querySelector('input[name="metodoPago"]:checked');
            
            if (!metodoPago) {
                e.preventDefault();
                alert('Por favor selecciona un método de pago');
                return false;
            }
            
            // Mostrar loading
            btnFinalizar.innerHTML = '<i class="fas fa-spinner fa-spin"></i> Procesando...';
            btnFinalizar.disabled = true;
        });
    </script>
</body>
</html>