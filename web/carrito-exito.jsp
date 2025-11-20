<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<% 
    String cpath = request.getContextPath(); 
    String idFactura = request.getParameter("idFactura"); 
%>
<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Compra Exitosa - Zay</title>
  <link rel="stylesheet" href="<%=cpath%>/assets/css/bootstrap.min.css">
  <style>
    body {
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      min-height: 100vh;
      display: flex;
      align-items: center;
      justify-content: center;
      padding: 40px 20px;
    }
    
    .exito-container {
      background: white;
      border-radius: 30px;
      box-shadow: 0 20px 60px rgba(0,0,0,0.3);
      padding: 60px 40px;
      max-width: 600px;
      text-align: center;
      animation: slideUp 0.5s ease-out;
    }
    
    @keyframes slideUp {
      from {
        opacity: 0;
        transform: translateY(30px);
      }
      to {
        opacity: 1;
        transform: translateY(0);
      }
    }
    
    .icono-exito {
      width: 120px;
      height: 120px;
      background: linear-gradient(135deg, #28a745 0%, #20c997 100%);
      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;
      margin: 0 auto 30px;
      animation: pulse 2s infinite;
    }
    
    @keyframes pulse {
      0%, 100% {
        transform: scale(1);
        box-shadow: 0 0 0 0 rgba(40, 167, 69, 0.7);
      }
      50% {
        transform: scale(1.05);
        box-shadow: 0 0 0 20px rgba(40, 167, 69, 0);
      }
    }
    
    .icono-exito svg {
      width: 60px;
      height: 60px;
      color: white;
    }
    
    h1 {
      color: #333;
      font-weight: bold;
      margin-bottom: 20px;
    }
    
    .numero-factura {
      background: #f8f9fa;
      padding: 20px;
      border-radius: 15px;
      margin: 30px 0;
      border-left: 5px solid #667eea;
    }
    
    .numero-factura strong {
      color: #667eea;
      font-size: 24px;
    }
    
    .btn-group-exito {
      display: flex;
      gap: 15px;
      justify-content: center;
      margin-top: 30px;
      flex-wrap: wrap;
    }
    
    .btn-custom {
      padding: 15px 30px;
      border-radius: 10px;
      font-weight: bold;
      text-decoration: none;
      transition: all 0.3s;
      border: none;
    }
    
    .btn-ver-factura {
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      color: white;
    }
    
    .btn-ver-factura:hover {
      transform: translateY(-3px);
      box-shadow: 0 10px 30px rgba(102, 126, 234, 0.4);
      color: white;
    }
    
    .btn-seguir-comprando {
      background: #28a745;
      color: white;
    }
    
    .btn-seguir-comprando:hover {
      background: #218838;
      transform: translateY(-3px);
      box-shadow: 0 10px 30px rgba(40, 167, 69, 0.4);
      color: white;
    }
    
    .mensaje-adicional {
      color: #6c757d;
      margin-top: 30px;
      font-size: 14px;
    }
  </style>
</head>
<body>
  <div class="exito-container">
    <!-- Icono de éxito -->
    <div class="icono-exito">
      <svg xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24" stroke="currentColor">
        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="3" d="M5 13l4 4L19 7" />
      </svg>
    </div>
    
    <!-- Título -->
    <h1>¡Compra Realizada con Éxito! 🎉</h1>
    <p class="lead">Tu pedido ha sido procesado correctamente</p>
    
    <!-- Número de Factura -->
    <div class="numero-factura">
      <p class="mb-2">Número de Factura</p>
      <strong><%= idFactura != null ? idFactura : "N/A" %></strong>
    </div>
    
    <p class="text-muted">
      Recibirás un correo electrónico con los detalles de tu compra.<br>
      Puedes ver e imprimir tu factura en cualquier momento.
    </p>
    
    <!-- Botones -->
    <div class="btn-group-exito">
      <% if (idFactura != null) { %>
        <a href="<%=cpath%>/FacturaServlet?idFactura=<%=idFactura%>" 
           class="btn btn-custom btn-ver-factura">
          📄 Ver Factura
        </a>
      <% } %>
      <a href="<%=cpath%>/ShopServlet" 
         class="btn btn-custom btn-seguir-comprando">
        🛍️ Seguir Comprando
      </a>
    </div>
    
    <!-- Mensaje adicional -->
    <div class="mensaje-adicional">
      <p>¿Necesitas ayuda? <a href="<%=cpath%>/contact.jsp">Contáctanos</a></p>
    </div>
  </div>

  <script src="<%=cpath%>/assets/js/bootstrap.bundle.min.js"></script>
</body>
</html>