<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%
  // Verificar sesión de empleado
  String usuarioTipo = (String) session.getAttribute("usuarioTipo");
  if (usuarioTipo == null || !"empleado".equals(usuarioTipo)) {
      response.sendRedirect(request.getContextPath() + "/login.jsp");
      return;
  }
%>
<c:set var="cpath" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Inventario Contable - MI CONTA</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
    <style>
        body {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            min-height: 100vh;
            padding: 20px;
            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
        }
        .header-section {
            text-align: center;
            margin-bottom: 30px;
        }
        .header-section h1 {
            color: white;
            font-size: 2.5rem;
            font-weight: bold;
            text-shadow: 0 2px 10px rgba(0,0,0,0.3);
        }
        .header-section .subtitle {
            color: rgba(255,255,255,0.9);
            font-size: 1.1rem;
        }
        .main-card {
            background: white;
            border-radius: 20px;
            box-shadow: 0 10px 40px rgba(0,0,0,0.2);
            padding: 30px;
            margin: 0 auto;
            max-width: 1200px;
        }
        .card-header-custom {
            display: flex;
            justify-content: space-between;
            align-items: center;
            margin-bottom: 25px;
            padding-bottom: 15px;
            border-bottom: 3px solid #3b82f6;
        }
        .card-header-custom h3 {
            color: #334155;
            font-weight: bold;
            margin: 0;
        }
        .alert-custom {
            background: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%);
            color: white;
            border: none;
            border-radius: 15px;
            padding: 20px;
            margin-bottom: 25px;
        }
        .alert-custom i {
            font-size: 1.5rem;
            margin-right: 15px;
        }
        .method-card {
            background: #f8fafc;
            border-radius: 15px;
            padding: 25px;
            margin-bottom: 20px;
            border-left: 5px solid #3b82f6;
            transition: all 0.3s ease;
        }
        .method-card:hover {
            transform: translateX(10px);
            box-shadow: 0 5px 20px rgba(59, 130, 246, 0.2);
        }
        .method-card h5 {
            color: #1e293b;
            font-weight: bold;
            margin-bottom: 10px;
        }
        .method-card p {
            color: #64748b;
            margin: 0;
        }
        .stats-row {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
            gap: 20px;
            margin-bottom: 30px;
        }
        .stat-card {
            background: linear-gradient(135deg, #8b5cf6 0%, #7c3aed 100%);
            padding: 20px;
            border-radius: 15px;
            color: white;
            text-align: center;
        }
        .stat-card h4 {
            font-size: 2rem;
            font-weight: bold;
            margin: 0;
        }
        .stat-card p {
            margin: 5px 0 0 0;
            opacity: 0.9;
        }
        .empty-state {
            text-align: center;
            padding: 60px 20px;
            color: #64748b;
        }
        .empty-state i {
            font-size: 5rem;
            margin-bottom: 25px;
            opacity: 0.2;
        }
        .btn-back {
            background: linear-gradient(135deg, #64748b 0%, #475569 100%);
            color: white;
            border: none;
            padding: 10px 25px;
            border-radius: 10px;
            font-weight: 600;
            transition: all 0.3s ease;
        }
        .btn-back:hover {
            transform: translateY(-2px);
            box-shadow: 0 5px 15px rgba(0,0,0,0.2);
            color: white;
        }
    </style>
</head>
<body>
    <div class="header-section">
        <h1><i class="fas fa-boxes me-3"></i>Inventario Contable</h1>
        <p class="subtitle">Valorización y control de existencias</p>
    </div>

    <div class="main-card">
        <div class="card-header-custom">
            <h3><i class="fas fa-warehouse me-2"></i>Control de Stock y Valorización</h3>
            <a href="${cpath}/miconta" class="btn btn-back">
                <i class="fas fa-arrow-left me-2"></i>Volver al Dashboard
            </a>
        </div>

        <!-- Alerta informativa -->
        <div class="alert-custom">
            <i class="fas fa-info-circle"></i>
            <strong>Vista Contable del Inventario</strong>
            <p class="mb-0 mt-2">Sistema de valorización según métodos: PEPS (Primero en Entrar, Primero en Salir), 
            UEPS (Último en Entrar, Primero en Salir) o Promedio Ponderado</p>
        </div>

        <!-- Estadísticas -->
        <div class="stats-row">
            <div class="stat-card">
                <h4>0</h4>
                <p>Productos en Stock</p>
            </div>
            <div class="stat-card">
                <h4>$0.00</h4>
                <p>Valor Total Inventario</p>
            </div>
            <div class="stat-card">
                <h4>$0.00</h4>
                <p>Costo Promedio</p>
            </div>
        </div>

        <!-- Métodos de Valorización -->
        <h5 class="mb-3"><i class="fas fa-calculator me-2 text-primary"></i>Métodos de Valorización</h5>
        
        <div class="method-card">
            <h5><i class="fas fa-arrow-right me-2"></i>PEPS (FIFO)</h5>
            <p><strong>Primero en Entrar, Primero en Salir:</strong> Los primeros productos comprados 
            son los primeros en venderse. Útil en épocas inflacionarias.</p>
        </div>

        <div class="method-card">
            <h5><i class="fas fa-arrow-left me-2"></i>UEPS (LIFO)</h5>
            <p><strong>Último en Entrar, Primero en Salir:</strong> Los últimos productos comprados 
            son los primeros en venderse. Refleja mejor el costo actual.</p>
        </div>

        <div class="method-card">
            <h5><i class="fas fa-equals me-2"></i>Promedio Ponderado</h5>
            <p><strong>Costo Promedio:</strong> Se calcula un costo promedio de todas las unidades 
            disponibles para la venta.</p>
        </div>

        <!-- Estado vacío -->
        <div class="empty-state">
            <i class="fas fa-box-open"></i>
            <h4>Conecta con tu módulo de Inventario</h4>
            <p>Los datos del inventario aparecerán aquí cuando se integren con el sistema contable</p>
            <small class="text-muted">Asegúrate de tener la tabla <code>inventario</code> configurada en tu base de datos</small>
        </div>
    </div>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>