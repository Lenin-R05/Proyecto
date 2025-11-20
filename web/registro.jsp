<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <title>Registro de Cliente</title>
    <link rel="stylesheet" href="assets/css/bootstrap.min.css">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
</head>
<body>
<div class="container mt-5" style="max-width:600px;">
    <h2 class="mb-4 text-center">Registro de Cliente</h2>

    <c:if test="${not empty error}">
        <div class="alert alert-danger" role="alert">
            <i class="fas fa-exclamation-triangle me-2"></i>
            ${error}
        </div>
    </c:if>
    
    <c:if test="${not empty exito}">
        <div class="alert alert-success" role="alert">
             <i class="fas fa-check-circle me-2"></i>
            ${exito}
        </div>
    </c:if>

    <div class="card p-4">
        <form action="${pageContext.request.contextPath}/ClienteServlet" method="post">
            <input type="hidden" name="accion" value="registrar">

            <div class="row">
                <div class="col-md-6 mb-3">
                    <label class="form-label">Nombre</label>
                    <input type="text" name="nombre" class="form-control" value="${val_nombre}" required>
                </div>
                <div class="col-md-6 mb-3">
                    <label class="form-label">Apellido</label>
                    <input type="text" name="apellido" class="form-control" value="${val_apellido}" required>
                </div>
            </div>

            <div class="mb-3">
                <label class="form-label">Correo</label>
                <input type="email" name="correo" class="form-control" value="${val_correo}" required>
            </div>

            <div class="row">
                <div class="col-md-6 mb-3">
                    <label class="form-label">Contraseña</label>
                    <input type="password" name="contrasena" class="form-control" required>
                </div>
                <div class="col-md-6 mb-3">
                    <label class="form-label">Confirmar contraseña</label>
                    <input type="password" name="contrasena_confirm" class="form-control" required>
                </div>
            </div>

            <div class="mb-3">
                <label class="form-label">Teléfono</label>
                <input type="text" name="telefono" class="form-control" value="${val_telefono}">
            </div>

            <div class="mb-4">
                <label class="form-label">Tipo de cliente</label>
                <select name="tipo_cliente" class="form-select" required>
                    <option value="Regular" selected>Regular</option>
                    <option value="Premium">Premium</option>
                    <option value="Corporativo">Corporativo</option>
                </select>
            </div>

            <button type="submit" class="btn btn-primary w-100">Registrarme</button>
        </form>
    </div>

    <hr class="my-4">
    <p class="text-center">
        ¿Ya tienes cuenta? <a href="login.jsp">Inicia sesión</a>
    </p>
</div>
</body>
</html>