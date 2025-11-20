<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="cpath" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Egresos - MI CONTA</title>
    <link rel="stylesheet" href="${cpath}/assets/css/bootstrap.min.css">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
    <style>
        body {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            min-height: 100vh;
            padding: 20px;
        }
        .container {
            max-width: 1200px;
            margin: 0 auto;
        }
        .card {
            background: white;
            border-radius: 15px;
            box-shadow: 0 10px 30px rgba(0,0,0,0.2);
            padding: 30px;
            margin-bottom: 20px;
        }
        .page-header {
            display: flex;
            justify-content: space-between;
            align-items: center;
            margin-bottom: 30px;
        }
        .page-header h1 {
            color: white;
            margin: 0;
        }
        .btn-primary {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            border: none;
            padding: 12px 25px;
            border-radius: 25px;
            color: white;
            font-weight: 600;
        }
        .stats-card {
            background: linear-gradient(135deg, #dc3545 0%, #f85a76 100%);
            color: white;
            padding: 20px;
            border-radius: 10px;
            text-align: center;
            margin-bottom: 20px;
        }
        .stats-card h3 {
            margin: 0;
            font-size: 2em;
        }
        .table thead {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            color: white;
        }
    </style>
</head>
<body>
    <div class="container">
        <div class="page-header">
            <h1><i class="fas fa-arrow-up"></i> Gestión de Egresos</h1>
            <div>
                <a href="${cpath}/miconta.jsp" class="btn btn-secondary">
                    <i class="fas fa-arrow-left"></i> Volver
                </a>
                <a href="${cpath}/EgresosServlet?accion=nuevo" class="btn btn-primary">
                    <i class="fas fa-plus"></i> Nuevo Egreso
                </a>
            </div>
        </div>
        
        <div class="stats-card">
            <p class="mb-1">Total Egresos Registrados</p>
            <h3><fmt:formatNumber value="${totalEgresos}" type="currency"/></h3>
        </div>
        
        <div class="card">
            <h3><i class="fas fa-list"></i> Lista de Egresos</h3>
            
            <c:if test="${param.success eq 'true'}">
                <div class="alert alert-success">
                    ✅ Operación realizada exitosamente
                </div>
            </c:if>
            
            <table class="table table-hover">
                <thead>
                    <tr>
                        <th>ID</th>
                        <th>Fecha</th>
                        <th>Cantidad</th>
                        <th>Empleado</th>
                        <th>Observación</th>
                        <th>Acciones</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="egreso" items="${egresos}">
                        <tr>
                            <td>${egreso.idEgreso}</td>
                            <td><fmt:formatDate value="${egreso.fechaEgreso}" pattern="dd/MM/yyyy"/></td>
                            <td><fmt:formatNumber value="${egreso.cantidad}" type="currency"/></td>
                            <td>
                                <c:if test="${egreso.idEmpleado != null}">
                                    ${egreso.idEmpleado.nombreEmpleado} ${egreso.idEmpleado.apellidoEmpleado}
                                </c:if>
                            </td>
                            <td>${egreso.observacion}</td>
                            <td>
                                <a href="${cpath}/EgresosServlet?accion=editar&id=${egreso.idEgreso}" 
                                   class="btn btn-warning btn-sm">
                                    <i class="fas fa-edit"></i>
                                </a>
                                <a href="${cpath}/EgresosServlet?accion=eliminar&id=${egreso.idEgreso}" 
                                   class="btn btn-danger btn-sm"
                                   onclick="return confirm('¿Está seguro de eliminar este egreso?')">
                                    <i class="fas fa-trash"></i>
                                </a>
                            </td>
                        </tr>
                    </c:forEach>
                    
                    <c:if test="${empty egresos}">
                        <tr>
                            <td colspan="6" class="text-center">
                                No hay egresos registrados
                            </td>
                        </tr>
                    </c:if>
                </tbody>
            </table>
        </div>
    </div>
    
    <script src="${cpath}/assets/js/bootstrap.bundle.min.js"></script>
</body>
</html>