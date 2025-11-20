<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.*" %>
<%@ page import="java.text.NumberFormat" %>
<%
    @SuppressWarnings("unchecked")
    Map<Integer, Map<String, Object>> cart = (Map<Integer, Map<String, Object>>) session.getAttribute("cart");
    
    @SuppressWarnings("unchecked")
    Map<String, Object> direccion = (Map<String, Object>) session.getAttribute("direccionSeleccionada");
    
    String metodoPago = (String) session.getAttribute("metodoPago");
    
    if (cart == null || cart.isEmpty() || direccion == null || metodoPago == null) {
        response.sendRedirect("ShopServlet");
        return;
    }
    
    // Calcular totales
    double subtotal = 0.0;
    for (Map<String, Object> item : cart.values()) {
        double precio = ((Number) item.get("precio")).doubleValue();
        int cantidad = ((Number) item.get("cantidad")).intValue();
        subtotal += precio * cantidad;
    }
    
    double costoEnvio = 5.00;
    double total = subtotal + costoEnvio;
    
    NumberFormat formatoMoneda = NumberFormat.getCurrencyInstance(new Locale("es", "EC"));
    formatoMoneda.setCurrency(java.util.Currency.getInstance("USD"));
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Datos para Factura</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
    <style>
        body {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            min-height: 100vh;
            padding: 40px 0;
        }
        
        .factura-container {
            background: white;
            border-radius: 20px;
            box-shadow: 0 10px 40px rgba(0,0,0,0.2);
            padding: 40px;
            max-width: 800px;
            margin: 0 auto;
        }
        
        .header-factura {
            text-align: center;
            margin-bottom: 30px;
            padding-bottom: 20px;
            border-bottom: 3px solid #667eea;
        }
        
        .header-factura h1 {
            color: #667eea;
            font-weight: bold;
            margin-bottom: 10px;
        }
        
        .form-label {
            font-weight: 600;
            color: #333;
        }
        
        .form-control:focus, .form-select:focus {
            border-color: #667eea;
            box-shadow: 0 0 0 0.2rem rgba(102, 126, 234, 0.25);
        }
        
        .btn-guardar {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            border: none;
            padding: 15px 40px;
            font-size: 18px;
            font-weight: bold;
            border-radius: 10px;
            width: 100%;
            margin-top: 20px;
            transition: all 0.3s;
        }
        
        .btn-guardar:hover {
            transform: translateY(-2px);
            box-shadow: 0 5px 20px rgba(102, 126, 234, 0.4);
        }
        
        .resumen-compra {
            background: #f8f9fa;
            padding: 20px;
            border-radius: 10px;
            margin-bottom: 30px;
            border: 2px solid #e9ecef;
        }
        
        .resumen-compra h5 {
            color: #667eea;
            font-weight: bold;
            margin-bottom: 15px;
        }
        
        .total-final {
            font-size: 24px;
            font-weight: bold;
            color: #28a745;
            text-align: right;
            padding-top: 15px;
            margin-top: 15px;
            border-top: 3px solid #667eea;
        }
        
        .badge-metodo {
            background: #667eea;
            color: white;
            padding: 8px 20px;
            border-radius: 20px;
            font-size: 14px;
        }
    </style>
</head>
<body>
    <div class="container">
        <div class="factura-container">
            <div class="header-factura">
                <h1>📄 Datos para tu Factura</h1>
                <p class="text-muted">Completa tu información para generar la factura</p>
            </div>
            
            <!-- Resumen de compra -->
            <div class="resumen-compra">
                <h5><i class="fas fa-shopping-cart"></i> Resumen de tu compra</h5>
                <div class="row">
                    <div class="col-6">
                        <p class="mb-2"><strong>Subtotal:</strong></p>
                        <p class="mb-2"><strong>Costo de Envío:</strong></p>
                        <p class="mb-2"><strong>Método de Pago:</strong></p>
                    </div>
                    <div class="col-6 text-end">
                        <p class="mb-2"><%= formatoMoneda.format(subtotal) %></p>
                        <p class="mb-2"><%= formatoMoneda.format(costoEnvio) %></p>
                        <p class="mb-2"><span class="badge-metodo"><%= metodoPago.toUpperCase() %></span></p>
                    </div>
                </div>
                <div class="total-final">
                    TOTAL: <%= formatoMoneda.format(total) %>
                </div>
            </div>
            
            <!-- Formulario de datos del cliente -->
            <form action="FacturaServlet" method="POST" id="formFactura">
                <input type="hidden" name="action" value="generar">
                
                <h5 class="mb-3" style="color: #667eea;"><i class="fas fa-user"></i> Datos del Cliente</h5>
                
                <div class="row g-3">
                    <div class="col-md-6">
                        <label for="nombreCliente" class="form-label">Nombre Completo *</label>
                        <input type="text" class="form-control" id="nombreCliente" 
                               name="nombreCliente" required 
                               placeholder="Juan Pérez García">
                    </div>
                    
                    <div class="col-md-6">
                        <label for="tipoDocumento" class="form-label">Tipo de Documento *</label>
                        <select class="form-select" id="tipoDocumento" name="tipoDocumento" required>
                            <option value="cedula">Cédula</option>
                            <option value="ruc">RUC</option>
                            <option value="pasaporte">Pasaporte</option>
                        </select>
                    </div>
                    
                    <div class="col-md-6">
                        <label for="numeroDocumento" class="form-label">Número de Documento *</label>
                        <input type="text" class="form-control" id="numeroDocumento" 
                               name="numeroDocumento" required 
                               placeholder="1234567890">
                    </div>
                    
                    <div class="col-md-6">
                        <label for="telefonoCliente" class="form-label">Teléfono *</label>
                        <input type="tel" class="form-control" id="telefonoCliente" 
                               name="telefonoCliente" required 
                               placeholder="0987654321">
                    </div>
                    
                    <div class="col-md-6">
                        <label for="emailCliente" class="form-label">Email *</label>
                        <input type="email" class="form-control" id="emailCliente" 
                               name="emailCliente" required 
                               placeholder="correo@ejemplo.com">
                    </div>
                    
                    <div class="col-md-6">
                        <label for="ciudadCliente" class="form-label">Ciudad *</label>
                        <input type="text" class="form-control" id="ciudadCliente" 
                               name="ciudadCliente" required 
                               placeholder="Ibarra">
                    </div>
                    
                    <div class="col-12">
                        <label for="direccionCliente" class="form-label">Dirección Completa *</label>
                        <textarea class="form-control" id="direccionCliente" 
                                  name="direccionCliente" rows="2" required 
                                  placeholder="Calle Principal #123 y Secundaria"></textarea>
                    </div>
                    
                    <div class="col-12">
                        <div class="form-check">
                            <input class="form-check-input" type="checkbox" id="aceptoTerminos" required>
                            <label class="form-check-label" for="aceptoTerminos">
                                Acepto los <a href="#" style="color: #667eea;">términos y condiciones</a> 
                                y la