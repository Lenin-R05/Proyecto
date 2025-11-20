<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="cpath" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <title>Reportes - MI CONTA</title>
    <link rel="stylesheet" href="${cpath}/assets/css/bootstrap.min.css">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
    <style>
        body{background:linear-gradient(135deg,#667eea 0%,#764ba2 100%);min-height:100vh;padding:20px}
        .card{background:white;border-radius:15px;box-shadow:0 10px 30px rgba(0,0,0,0.2);padding:30px;margin:20px auto;max-width:1200px}
        h1{color:white;text-align:center;margin-bottom:30px}
        .report-card{border:2px solid #667eea;border-radius:10px;padding:20px;margin:15px 0;cursor:pointer;transition:all 0.3s}
        .report-card:hover{transform:translateY(-5px);box-shadow:0 10px 20px rgba(0,0,0,0.1)}
    </style>
</head>
<body>
    <h1><i class="fas fa-chart-bar"></i> Reportes & Gráficos</h1>
    <div class="card">
        <div class="d-flex justify-content-between align-items-center mb-4">
            <h3>Análisis Visual del Negocio</h3>
            <a href="${cpath}/miconta.jsp" class="btn btn-secondary">Volver</a>
        </div>
        <div class="row">
            <div class="col-md-6">
                <div class="report-card">
                    <h5><i class="fas fa-chart-line text-primary"></i> Ingresos vs Egresos</h5>
                    <p class="text-muted">Comparación mensual</p>
                </div>
            </div>
            <div class="col-md-6">
                <div class="report-card">
                    <h5><i class="fas fa-chart-pie text-success"></i> Distribución de Gastos</h5>
                    <p class="text-muted">Por categoría</p>
                </div>
            </div>
            <div class="col-md-6">
                <div class="report-card">
                    <h5><i class="fas fa-chart-area text-warning"></i> Tendencias</h5>
                    <p class="text-muted">Últimos 6 meses</p>
                </div>
            </div>
            <div class="col-md-6">
                <div class="report-card">
                    <h5><i class="fas fa-file-excel text-danger"></i> Exportar Excel</h5>
                    <p class="text-muted">Descarga reportes</p>
                </div>
            </div>
        </div>
    </div>
</body>
</html>