<!-- ============================================== -->
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="cpath" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <title>Libro Diario - MI CONTA</title>
    <link rel="stylesheet" href="${cpath}/assets/css/bootstrap.min.css">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
    <style>
        body{background:linear-gradient(135deg,#667eea 0%,#764ba2 100%);min-height:100vh;padding:20px}
        .card{background:white;border-radius:15px;box-shadow:0 10px 30px rgba(0,0,0,0.2);padding:30px;margin:20px auto;max-width:1200px}
        h1{color:white;text-align:center;margin-bottom:30px}
    </style>
</head>
<body>
    <h1><i class="fas fa-book-open"></i> Libro Diario</h1>
    <div class="card">
        <div class="d-flex justify-content-between align-items-center mb-4">
            <h3>Registro Cronológico de Transacciones</h3>
            <a href="${cpath}/miconta.jsp" class="btn btn-secondary">Volver</a>
        </div>
        <div class="alert alert-info">
            <i class="fas fa-info-circle"></i> 
            <strong>Libro Diario:</strong> Registra todas las transacciones contables en orden cronológico con el método de partida doble (Debe = Haber).
        </div>
        <table class="table table-striped">
            <thead class="table-primary">
                <tr>
                    <th>Fecha</th>
                    <th>Cuenta</th>
                    <th>Debe</th>
                    <th>Haber</th>
                    <th>Descripción</th>
                </tr>
            </thead>
            <tbody>
                <tr>
                    <td>03/11/2025</td>
                    <td>Caja</td>
                    <td>$500.00</td>
                    <td>-</td>
                    <td>Venta de producto</td>
                </tr>
                <tr>
                    <td>03/11/2025</td>
                    <td>Ventas</td>
                    <td>-</td>
                    <td>$500.00</td>
                    <td>Venta de producto</td>
                </tr>
            </tbody>
        </table>
        <p class="text-muted text-center">Integra con TransaccionesContables para datos reales</p>
    </div>
</body>
</html>

