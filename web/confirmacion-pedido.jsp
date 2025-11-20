<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.sql.*, javax.naming.*, javax.sql.DataSource" %>
<%
    String idPedidoStr = request.getParameter("pedido");
    
    if (idPedidoStr == null) {
        response.sendRedirect("ShopServlet");
        return;
    }
    
    int idPedido = Integer.parseInt(idPedidoStr);
    
    // Conectar a base de datos para obtener detalles
    String JNDI = "jdbc/proyectoe";
    String SCHEMA = "proyectoe";
    
    DataSource ds = (DataSource) new InitialContext().lookup(JNDI);
    
    String numeroPedido = "";
    String fechaPedido = "";
    String estado = "";
    double total = 0.0;
    String metodoPago = "";
    String direccion = "";
    String ciudad = "";
    
    try (Connection conn = ds.getConnection()) {
        String sql = "SELECT p.id_pedido, p.fecha_pedido, p.estado, p.total, "
                + "f.metodo_pago, d.direccion, c.nombre as ciudad "
                + "FROM " + SCHEMA + ".pedido p "
                + "LEFT JOIN " + SCHEMA + ".factura f ON f.id_pedido = p.id_pedido "
                + "LEFT JOIN " + SCHEMA + ".direccion d ON d.id_direccion = p.id_direccion "
                + "LEFT JOIN " + SCHEMA + ".ciudad c ON c.id_ciudad = d.id_ciudad "
                + "WHERE p.id_pedido = ?";
        
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPedido);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    numeroPedido = String.format("%06d", rs.getInt("id_pedido"));
                    fechaPedido = rs.getDate("fecha_pedido").toString();
                    estado = rs.getString("estado");
                    total = rs.getDouble("total");
                    metodoPago = rs.getString("metodo_pago");
                    direccion = rs.getString("direccion");
                    ciudad = rs.getString("ciudad");
                }
            }
        }
    } catch (Exception e) {
        e.printStackTrace();
    }
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>¡Pedido Confirmado!</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
    <style>
        body {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            min-height: 100vh;
            padding: 40px 0;
            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
        }
        
        .confirmacion-container {
            max-width: 700px;
            margin: 0 auto;
            background: white;
            border-radius: 20px;
            box-shadow: 0 10px 50px rgba(0,0,0,0.3);
            padding: 50px;
            text-align: center;
        }
        
        .check-animation {
            width: 120px;
            height: 120px;
            margin: 0 auto 30px;
            background: linear-gradient(135deg, #28a745 0%, #20c997 100%);
            border-radius: 50%;
            display: flex;
            align-items: center;
            justify-content: center;
            animation: scaleIn 0.5s ease-out;
        }
        
        .check-animation i {
            font-size: 60px;
            color: white;
            animation: checkmark 0.8s ease-in-out 0.3s both;
        }
        
        @keyframes scaleIn {
            from {
                transform: scale(0);
                opacity: 0;
            }
            to {
                transform: scale(1);
                opacity: 1;
            }
        }
        
        @keyframes checkmark {
            0% {
                transform: scale(0) rotate(-45deg);
                opacity: 0;
            }
            50% {
                transform: scale(1.2) rotate(0deg);
            }
            100% {
                transform: scale(1) rotate(0deg);
                opacity: 1;
            }
        }
        
        h1 {
            color: #28a745;
            font-weight: bold;
            margin-bottom: 15px;
            font-size: 32px;
        }
        
        .numero-pedido {
            font-size: 24px;
            color: #667eea;
            font-weight: bold;
            margin: 20px 0;
            padding: 15px;
            background: #f0f3ff;
            border-radius: 10px;
        }
        
        .info-pedido {
            background: #f8f9fa;
            padding: 30px;
            border-radius: 15px;
            margin: 30px 0;
            text-align: left;
        }
        
        .info-item {
            display: flex;
            justify-content: space-between;
            padding: 12px 0;
            border-bottom: 1px solid #e9ecef;
        }
        
        .info-item:last-child {
            border-bottom: none;
        }
        
        .info-item strong {
            color: #667eea;
        }
        
        .total-final {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            color: white;
            padding: 20px;
            border-radius: 10px;
            font-size: 24px;
            margin: 20px 0;
        }
        
        .btn-action {
            padding: 15px 40px;
            font-size: 16px;
            font-weight: bold;
            border-radius: 10px;
            margin: 10px;
            transition: all 0.3s;
        }
        
        .btn-action:hover {
            transform: translateY(-2px);
            box-shadow: 0 5px 20px rgba(0,0,0,0.2);
        }
        
        .alert-info-custom {
            background: #d1ecf1;
            border: 2px solid #bee5eb;
            border-radius: 10px;
            padding: 20px;
            margin: 20px 0;
        }
        
        .estado-badge {
            display: inline-block;
            padding: 8px 20px;
            border-radius: 20px;
            font-weight: bold;
            font-size: 14px;
        }
        
        .estado-pendiente {
            background: #ffc107;
            color: #856404;
        }
        
        .estado-confirmado {
            background: #28a745;
            color: white;
        }
    </style>
</head>
<body>
    <div class="container">
        <div class="confirmacion-container">
            <!-- Animación de check -->
            <div class="check-animation">
                <i class="fas fa-check"></i>
            </div>
            
            <!-- Título principal -->
            <h1>¡Pedido Confirmado!</h1>
            <p class="text-muted">Tu pedido ha sido procesado exitosamente</p>
            
            <!-- Número de pedido -->
            <div class="numero-pedido">
                <i class="fas fa-receipt"></i> Pedido #<%= numeroPedido %>
            </div>
            
            <!-- Información del pedido -->
            <div class="info-pedido">
                <h5 class="mb-3" style="color: #667eea;">
                    <i class="fas fa-info-circle"></i> Detalles del Pedido
                </h5>
                
                <div class="info-item">
                    <span><i class="fas fa-calendar"></i> Fecha:</span>
                    <strong><%= fechaPedido %></strong>
                </div>
                
                <div class="info-item">
                    <span><i class="fas fa-clock"></i> Estado:</span>
                    <span class="estado-badge estado-<%= estado.toLowerCase() %>">
                        <%= estado %>
                    </span>
                </div>
                
                <div class="info-item">
                    <span><i class="fas fa-credit-card"></i> Método de Pago:</span>
                    <strong><%= metodoPago %></strong>
                </div>
                
                <div class="info-item">
                    <span><i class="fas fa-map-marker-alt"></i> Dirección de Envío:</span>
                    <strong><%= direccion %>, <%= ciudad %></strong>
                </div>
            </div>
            
            <!-- Total -->
            <div class="total-final">
                <div class="d-flex justify-content-between align-items-center">
                    <span>Total Pagado:</span>
                    <strong style="font-size: 32px;">$<%= String.format("%.2f", total) %></strong>
                </div>
            </div>
            
            <!-- Mensaje informativo -->
            <div class="alert-info-custom">
                <i class="fas fa-envelope"></i>
                <strong>Hemos enviado un correo de confirmación</strong> con todos los detalles de tu pedido.
                <br><small class="text-muted">Revisa tu bandeja de entrada y spam.</small>
            </div>
            
            <% if ("Transferencia".equals(metodoPago)) { %>
            <div class="alert alert-warning mt-3">
                <i class="fas fa-exclamation-triangle"></i>
                <strong>Importante:</strong> Tu pedido será procesado una vez que verifiquemos la transferencia bancaria.
            </div>
            <% } %>
            
            <!-- Botones de acción -->
            <div class="mt-4">
                <a href="FacturaServlet?idPedido=<%= idPedido %>" class="btn btn-primary btn-action" target="_blank">
                    <i class="fas fa-file-invoice"></i> Ver Factura
                </a>
                <a href="ShopServlet" class="btn btn-success btn-action">
                    <i class="fas fa-shopping-bag"></i> Seguir Comprando
                </a>
            </div>
            
            <div class="mt-4">
                <a href="mis-pedidos.jsp" class="btn btn-outline-primary">
                    <i class="fas fa-box"></i> Ver Mis Pedidos
                </a>
            </div>
            
            <!-- Mensaje de agradecimiento -->
            <div class="mt-5 pt-4" style="border-top: 2px solid #e9ecef;">
                <h4 style="color: #667eea;">¡Gracias por tu compra! 🎉</h4>
                <p class="text-muted">
                    Tu pedido será procesado en las próximas 24 horas.<br>
                    Te notificaremos cuando esté en camino.
                </p>
            </div>
        </div>
    </div>
    
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>