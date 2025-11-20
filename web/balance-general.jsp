<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%
  if (session == null || session.getAttribute("usuarioCorreo") == null) {
      response.sendRedirect(request.getContextPath() + "/login.jsp");
      return;
  }
  
  String usuarioTipo = (String) session.getAttribute("usuarioTipo");
  if (!"empleado".equals(usuarioTipo)) {
      response.sendRedirect(request.getContextPath() + "/index");
      return;
  }
%>
<c:set var="cp" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Balance General - MI CONTA</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
    <style>
        body {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            min-height: 100vh;
            padding: 20px;
        }
        .main-card {
            background: white;
            border-radius: 20px;
            box-shadow: 0 10px 40px rgba(0,0,0,0.2);
            padding: 30px;
            max-width: 1200px;
            margin: 0 auto;
        }
        .header-section h1 {
            color: white;
            text-align: center;
            margin-bottom: 30px;
            text-shadow: 0 2px 10px rgba(0,0,0,0.3);
        }
        .balance-section {
            margin-bottom: 30px;
        }
        .balance-section h3 {
            color: #334155;
            border-bottom: 3px solid #22c55e;
            padding-bottom: 10px;
            margin-bottom: 20px;
        }
        .balance-item {
            display: flex;
            justify-content: space-between;
            padding: 12px;
            border-bottom: 1px solid #e5e7eb;
        }
        .balance-item:last-child {
            border-bottom: none;
            font-weight: bold;
            background: #f0fdf4;
        }
        .btn-back {
            background: linear-gradient(135deg, #64748b 0%, #475569 100%);
            color: white;
            border: none;
            padding: 10px 25px;
            border-radius: 10px;
            font-weight: 600;
        }
    </style>
</head>
<body>
    <div class="header-section">
        <h1><i class="fas fa-balance-scale me-3"></i>Balance General</h1>
    </div>

    <div class="main-card">
        <div class="d-flex justify-content-between align-items-center mb-4">
            <h3>Estado Financiero</h3>
            <a href="${cp}/miconta.jsp" class="btn btn-back">
                <i class="fas fa-arrow-left me-2"></i>Volver
            </a>
        </div>

        <!-- ACTIVOS -->
        <div class="balance-section">
            <h3><i class="fas fa-coins me-2"></i>Activos</h3>
            <div class="balance-item">
                <span>Activo Corriente</span>
                <span class="text-success fw-bold">$0.00</span>
            </div>
            <div class="balance-item">
                <span>Activo No Corriente</span>
                <span class="text-success fw-bold">$0.00</span>
            </div>
            <div class="balance-item">
                <span>TOTAL ACTIVOS</span>
                <span class="text-success fw-bold">$0.00</span>
            </div>
        </div>

        <!-- PASIVOS -->
        <div class="balance-section">
            <h3><i class="fas fa-file-invoice-dollar me-2"></i>Pasivos</h3>
            <div class="balance-item">
                <span>Pasivo Corriente</span>
                <span class="text-danger fw-bold">$0.00</span>
            </div>
            <div class="balance-item">
                <span>Pasivo No Corriente</span>
                <span class="text-danger fw-bold">$0.00</span>
            </div>
            <div class="balance-item">
                <span>TOTAL PASIVOS</span>
                <span class="text-danger fw-bold">$0.00</span>
            </div>
        </div>

        <!-- PATRIMONIO -->
        <div class="balance-section">
            <h3><i class="fas fa-chart-pie me-2"></i>Patrimonio</h3>
            <div class="balance-item">
                <span>Capital</span>
                <span class="text-primary fw-bold">$0.00</span>
            </div>
            <div class="balance-item">
                <span>Utilidades Retenidas</span>
                <span class="text-primary fw-bold">$0.00</span>
            </div>
            <div class="balance-item">
                <span>TOTAL PATRIMONIO</span>
                <span class="text-primary fw-bold">$0.00</span>
            </div>
        </div>

        <div class="alert alert-info mt-4">
            <i class="fas fa-info-circle me-2"></i>
            <strong>Ecuación Contable:</strong> Activos = Pasivos + Patrimonio
        </div>
    </div>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>