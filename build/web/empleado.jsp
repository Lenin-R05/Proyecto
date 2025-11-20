<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<c:set var="cpath" value="${pageContext.request.contextPath}" />

<%
  if (!"empleado".equals(session.getAttribute("rol"))) {
      response.sendRedirect("login.jsp?error=permisos");
      return;
  }
%>

<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <title>Panel de Empleado</title>
  <link rel="stylesheet" href="${cpath}/assets/css/bootstrap.min.css">
</head>
<body class="bg-light">

<nav class="navbar navbar-expand-lg navbar-light shadow-sm">
  <div class="container">
    <a class="navbar-brand text-success logo h1" href="${cpath}/index.jsp">Zay</a>
    <div>
      <a class="btn btn-outline-secondary btn-sm me-2" href="${cpath}/index.jsp">Home</a>
      <a class="btn btn-outline-danger btn-sm" href="${cpath}/LoginServlet?accion=logout">Cerrar sesión</a>
    </div>
  </div>
</nav>

<div class="container my-4">

  <c:if test="${not empty param.msg}">
    <div class="alert alert-success">✅ ${param.msg}</div>
  </c:if>
  <c:if test="${not empty param.error}">
    <div class="alert alert-danger">⚠️ ${param.error}</div>
  </c:if>

  <!-- ================== Alta de producto (con imagen) ================== -->
  <div class="card shadow-sm mb-4">
    <div class="card-header bg-white d-flex justify-content-between align-items-center">
      <strong>Nuevo producto</strong>
      <small class="text-muted">Los campos con * son obligatorios</small>
    </div>
    <div class="card-body">
      <form action="${cpath}/ProductoAdminServlet"
            method="post" enctype="multipart/form-data" class="row g-3">

        <div class="col-md-6">
          <label class="form-label">Nombre *</label>
          <input type="text" name="nombre" class="form-control" required>
        </div>

        <div class="col-md-3">
          <label class="form-label">Código</label>
          <input type="text" name="codigo_producto" class="form-control">
        </div>

        <div class="col-md-3">
          <label class="form-label">Categoría (ID) *</label>
          <input type="number" name="id_categoria" class="form-control" min="1" required>
        </div>

        <div class="col-md-3">
          <label class="form-label">Precio unitario *</label>
          <input type="number" step="0.01" min="0" name="precio" class="form-control" required>
        </div>

        <div class="col-md-3">
          <label class="form-label">Estado *</label>
          <select name="estado" class="form-select" required>
            <option value="activo" selected>activo</option>
            <option value="inactivo">inactivo</option>
          </select>
        </div>

        <div class="col-md-6">
          <label class="form-label">Imagen</label>
          <input type="file" name="imagen" accept="image/*" class="form-control">
          <small class="text-muted">PNG/JPG hasta 10MB</small>
        </div>

        <div class="col-12">
          <label class="form-label">Descripción</label>
          <textarea name="descripcion" rows="3" class="form-control"></textarea>
        </div>

        <div class="col-12 text-end">
          <button class="btn btn-success">Guardar producto</button>
        </div>
      </form>
    </div>
  </div>
  <!-- ================== /Alta de producto ================== -->

  <h3 class="mb-3">Inventario y Movimientos</h3>

  <!-- Inventario -->
  <div class="card shadow-sm mb-4">
    <div class="card-header bg-white"><strong>Inventario</strong></div>
    <div class="card-body table-responsive">
      <table class="table table-hover align-middle">
        <thead class="table-light">
          <tr>
            <th>#Inv</th><th>Producto</th><th>Bodega</th>
            <th>Disponible</th><th>Mín</th><th>Máx</th>
          </tr>
        </thead>
        <tbody>
          <c:forEach var="r" items="${inventario}">
            <tr class="${r.cantidad < r.min ? 'table-warning' : ''}">
              <td>${r.idInventario}</td>
              <td>${r.producto}</td>
              <td>${r.bodega}</td>
              <td>${r.cantidad}</td>
              <td>${r.min}</td>
              <td>${r.max}</td>
            </tr>
          </c:forEach>
          <c:if test="${empty inventario}">
            <tr><td colspan="6" class="text-center text-muted">Sin datos de inventario.</td></tr>
          </c:if>
        </tbody>
      </table>
    </div>
  </div>

  <!-- Formularios Ingreso/Egreso -->
  <div class="row g-3">
    <div class="col-md-6">
      <div class="card shadow-sm">
        <div class="card-header bg-white"><strong>Registrar Ingreso</strong></div>
        <div class="card-body">
          <form action="${cpath}/EmpleadoMovimientosServlet" method="post" class="row g-2">
            <input type="hidden" name="accion" value="ingreso">
            <div class="col-12">
              <label class="form-label">Inventario (ID)</label>
              <select name="id_inventario" class="form-select" required>
                <c:forEach var="r" items="${inventario}">
                  <option value="${r.idInventario}">
                    #${r.idInventario} - ${r.producto} / ${r.bodega} (Disp: ${r.cantidad})
                  </option>
                </c:forEach>
              </select>
            </div>
            <div class="col-6">
              <label class="form-label">Cantidad</label>
              <input type="number" name="cantidad" class="form-control" min="1" required>
            </div>
            <div class="col-12">
              <label class="form-label">Observación</label>
              <input type="text" name="observacion" class="form-control" placeholder="Compra, ajuste, etc.">
            </div>
            <div class="col-12 text-end">
              <button class="btn btn-success">Guardar ingreso</button>
            </div>
          </form>
        </div>
      </div>
    </div>

    <div class="col-md-6">
      <div class="card shadow-sm">
        <div class="card-header bg-white"><strong>Registrar Egreso</strong></div>
        <div class="card-body">
          <form action="${cpath}/EmpleadoMovimientosServlet" method="post" class="row g-2">
            <input type="hidden" name="accion" value="egreso">
            <div class="col-12">
              <label class="form-label">Inventario (ID)</label>
              <select name="id_inventario" class="form-select" required>
                <c:forEach var="r" items="${inventario}">
                  <option value="${r.idInventario}">
                    #${r.idInventario} - ${r.producto} / ${r.bodega} (Disp: ${r.cantidad})
                  </option>
                </c:forEach>
              </select>
            </div>
            <div class="col-6">
              <label class="form-label">Cantidad</label>
              <input type="number" name="cantidad" class="form-control" min="1" required>
            </div>
            <div class="col-12">
              <label class="form-label">Observación</label>
              <input type="text" name="observacion" class="form-control" placeholder="Venta, baja, etc.">
            </div>
            <div class="col-12 text-end">
              <button class="btn btn-warning">Guardar egreso</button>
            </div>
          </form>
        </div>
      </div>
    </div>
  </div>

  <!-- Últimos movimientos -->
  <div class="row g-3 mt-3">
    <div class="col-md-6">
      <div class="card shadow-sm">
        <div class="card-header bg-white"><strong>Últimos ingresos</strong></div>
        <div class="card-body table-responsive">
          <table class="table table-sm">
            <thead><tr><th>#</th><th>Producto</th><th>Bodega</th><th>Cant</th><th>Fecha</th><th>Obs.</th></tr></thead>
            <tbody>
              <c:forEach var="m" items="${ingresos}">
                <tr>
                  <td>${m.id}</td><td>${m.producto}</td><td>${m.bodega}</td>
                  <td>${m.cantidad}</td>
                  <td><fmt:formatDate value="${m.fecha}" pattern="yyyy-MM-dd"/></td>
                  <td>${m.observacion}</td>
                </tr>
              </c:forEach>
              <c:if test="${empty ingresos}">
                <tr><td colspan="6" class="text-muted text-center">Sin ingresos recientes.</td></tr>
              </c:if>
            </tbody>
          </table>
        </div>
      </div>
    </div>

    <div class="col-md-6">
      <div class="card shadow-sm">
        <div class="card-header bg-white"><strong>Últimos egresos</strong></div>
        <div class="card-body table-responsive">
          <table class="table table-sm">
            <thead><tr><th>#</th><th>Producto</th><th>Bodega</th><th>Cant</th><th>Fecha</th><th>Obs.</th></tr></thead>
            <tbody>
              <c:forEach var="m" items="${egresos}">
                <tr>
                  <td>${m.id}</td><td>${m.producto}</td><td>${m.bodega}</td>
                  <td>${m.cantidad}</td>
                  <td><fmt:formatDate value="${m.fecha}" pattern="yyyy-MM-dd"/></td>
                  <td>${m.observacion}</td>
                </tr>
              </c:forEach>
              <c:if test="${empty egresos}">
                <tr><td colspan="6" class="text-muted text-center">Sin egresos recientes.</td></tr>
              </c:if>
            </tbody>
          </table>
        </div>
      </div>
    </div>
  </div>

</div>

<script src="${cpath}/assets/js/bootstrap.bundle.min.js"></script>
</body>
</html>
