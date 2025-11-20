
<!-- ============================================== -->
<!-- libro-mayor.jsp -->
<!-- ============================================== -->
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="cpath" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <title>Libro Mayor - MI CONTA</title>
    <link rel="stylesheet" href="${cpath}/assets/css/bootstrap.min.css">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
    <style>
        body{background:linear-gradient(135deg,#667eea 0%,#764ba2 100%);min-height:100vh;padding:20px}
        .card{background:white;border-radius:15px;box-shadow:0 10px 30px rgba(0,0,0,0.2);padding:30px;margin:20px auto;max-width:1200px}
        h1{color:white;text-align:center;margin-bottom:30px}
    </style>
</head>
<body>
    <h1><i class="fas fa-bookmark"></i> Libro Mayor</h1>
    <div class="card">
        <div class="d-flex justify-content-between align-items-center mb-4">
            <h3>Cuentas del Plan Contable</h3>
            <a href="${cpath}/miconta.jsp" class="btn btn-secondary">Volver</a>
        </div>
        <div class="alert alert-info">
            <i class="fas fa-info-circle"></i> 
            <strong>Libro Mayor:</strong> Agrupa las transacciones por cuenta contable mostrando su saldo.
        </div>
        <div class="row">
            <div class="col-md-6">
                <div class="card bg-light">
                    <div class="card-body">
                        <h5><i class="fas fa-wallet"></i> Cuenta: Caja</h5>
                        <p><strong>Saldo:</strong> $1,500.00</p>
                        <small class="text-muted">Última actualización: 03/11/2025</small>
                    </div>
                </div>
            </div>
            <div class="col-md-6">
                <div class="card bg-light">
                    <div class="card-body">
                        <h5><i class="fas fa-shopping-cart"></i> Cuenta: Ventas</h5>
                        <p><strong>Saldo:</strong> $5,200.00</p>
                        <small class="text-muted">Última actualización: 03/11/2025</small>
                    </div>
                </div>
            </div>
        </div>
    </div>
</body>
</html>

