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
    <title>Cuentas por Pagar - MI CONTA</title>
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
            border-bottom: 3px solid #ef4444;
        }
        .card-header-custom h3 {
            color: #334155;
            font-weight: bold;
            margin: 0;
        }
        .stats-row {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
            gap: 20px;
            margin-bottom: 30px;
        }
        .stat-card {
            background: linear-gradient(135deg, #ef4444 0%, #dc2626 100%);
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
        .table-container {
            overflow-x: auto;
            border-radius: 10px;
            box-shadow: 0 2px 10px rgba(0,0,0,0.05);
        }
        .table-custom {
            margin: 0;
        }
        .table-custom thead {
            background: linear-gradient(135deg, #ef4444 0%, #dc2626 100%);
            color: white;
        }
        .table-custom thead th {
            border: none;
            padding: 15px;
            font-weight: 600;
        }
        .table-custom tbody tr {
            transition: all 0.3s ease;
        }
        .table-custom tbody tr:hover {
            background-color: #fef2f2;
            transform: scale(1.01);
        }
        .badge-custom {
            padding: 8px 15px;
            border-radius: 20px;
            font-weight: 600;
        }
        .empty-state {
            text-align: center;
            padding: 60px 20px;
            color: #64748b;
        }
        .empty-state i {
            font-size: 4rem;
            margin-bottom: 20px;
            opacity: 0.3;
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
        .btn-action {
            background: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%);
            color: white;
            border: none;
            padding: 8px 20px;
            border-radius: 8px;
            font-weight: 600;
            transition: all 0.3s ease;
        }
        .btn-action:hover {
            transform: translateY(-2px);
            box-shadow: 0 4px 12px rgba(59, 130, 246, 0.4);
            color: white;
        }
    </style>
</head>
<body>
    <div class="header-section">
        <h1><i class="fas fa-money-check-alt me-3"></i>Cuentas por Pagar</h1>
        <p class="subtitle">Gestión de deudas y pagos pendientes</p>
    </div>

    <div class="main-card">
        <div class="card-header-custom">
            <h3><i class="fas fa-file-invoice-dollar me-2"></i>Registro de Cuentas por Pagar</h3>
            <a href="${cpath}/miconta.jsp" class="btn btn-back">
                <i class="fas fa-arrow-left me-2"></i>Volver al Dashboard
            </a>
        </div>

        <!-- Estadísticas Resumen -->
        <div class="stats-row">
            <div class="stat-card">
                <h4>
                    <c:choose>
                        <c:when test="${not empty cuentasPagar}">
                            ${cuentasPagar.size()}
                        </c:when>
                        <c:otherwise>0</c:otherwise>
                    </c:choose>
                </h4>
                <p>Total Cuentas</p>
            </div>
            <div class="stat-card">
                <h4>$0.00</h4>
                <p>Total por Pagar</p>
            </div>
            <div class="stat-card">
                <h4>$0.00</h4>
                <p>Vencidas</p>
            </div>
        </div>

        <!-- Tabla de Cuentas -->
        <div class="table-container">
            <c:choose>
                <c:when test="${not empty cuentasPagar}">
                    <table class="table table-custom table-hover">
                        <thead>
                            <tr>
                                <th>ID</th>
                                <th>Proveedor</th>
                                <th>Monto Total</th>
                                <th>Saldo Pendiente</th>
                                <th>Fecha Vencimiento</th>
                                <th>Estado</th>
                                <th>Acciones</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="cuenta" items="${cuentasPagar}">
                                <tr>
                                    <td><strong>#${cuenta.idCuenta}</strong></td>
                                    <td>${cuenta.nombreProveedor}</td>
                                    <td>
                                        <strong class="text-danger">
                                            <fmt:formatNumber value="${cuenta.montoTotal}" type="currency" currencySymbol="$"/>
                                        </strong>
                                    </td>
                                    <td>
                                        <fmt:formatNumber value="${cuenta.saldoPendiente}" type="currency" currencySymbol="$"/>
                                    </td>
                                    <td>
                                        <fmt:formatDate value="${cuenta.fechaVencimiento}" pattern="dd/MM/yyyy"/>
                                    </td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${cuenta.estado == 'PAGADA'}">
                                                <span class="badge badge-custom bg-success">Pagada</span>
                                            </c:when>
                                            <c:when test="${cuenta.estado == 'PENDIENTE'}">
                                                <span class="badge badge-custom bg-warning">Pendiente</span>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="badge badge-custom bg-danger">Vencida</span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td>
                                        <button class="btn btn-action btn-sm">
                                            <i class="fas fa-eye me-1"></i>Ver
                                        </button>
                                    </td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </c:when>
                <c:otherwise>
                    <div class="empty-state">
                        <i class="fas fa-inbox"></i>
                        <h4>No hay cuentas por pagar registradas</h4>
                        <p>Las cuentas por pagar aparecerán aquí cuando se registren</p>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>
    </div>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>