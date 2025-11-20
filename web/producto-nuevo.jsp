<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="cpath" value="${pageContext.request.contextPath}" />
<%
  if (!"empleado".equals(session.getAttribute("rol"))) {
    response.sendRedirect("login.jsp?error=permisos"); return;
  }
%>
<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <title>Nuevo producto</title>
  <link rel="stylesheet" href="${cpath}/assets/css/bootstrap.min.css">
</head>
<body class="bg-light">
<nav class="navbar navbar-light bg-white shadow-sm">
  <div class="container">
    <a class="navbar-brand text-success" href="${cpath}/index.jsp">Zay</a>
    <div class="d-flex gap-2">
      <a class="btn btn-outline-secondary btn-sm" href="${cpath}/empleado.jsp">Volver</a>
      <a class="btn btn-outline-danger btn-sm" href="${cpath}/LoginServlet?accion=logout">Cerrar sesión</a>
    </div>
  </div>
</nav>

<div class="container my-4" style="max-width: 760px;">
  <h3 class="mb-3">Crear nuevo producto</h3>

  <c:if test="${not empty param.error}">
    <div class="alert alert-danger">Ocurrió un problema: ${param.error}</div>
  </c:if>

  <form action="${cpath}/ProductoAdminServlet" method="post" enctype="multipart/form-data" class="row g-3">
    <div class="col-md-8">
      <label class="form-label">Nombre</label>
      <input type="text" name="nombre" class="form-control" required>
    </div>
    <div class="col-md-4">
      <label class="form-label">Precio</label>
      <input type="number" step="0.01" min="0" name="precio" class="form-control" required>
    </div>

    <div class="col-12">
      <label class="form-label">Descripción</label>
      <textarea name="descripcion" rows="4" class="form-control"></textarea>
    </div>

    <div class="col-md-6">
      <label class="form-label">Imagen (JPG/PNG)</label>
      <input type="file" name="imagen" accept="image/*" class="form-control">
    </div>

    <div class="col-md-6">
      <label class="form-label">Estado</label>
      <select name="estado" class="form-select" required>
        <option value="activo">activo</option>
        <option value="inactivo">inactivo</option>
      </select>
    </div>

    <div class="col-12 text-end">
      <button class="btn btn-success">Guardar producto</button>
    </div>
  </form>
</div>

<script src="${cpath}/assets/js/bootstrap.bundle.min.js"></script>
</body>
</html>
