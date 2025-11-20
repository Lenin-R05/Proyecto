<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<c:set var="cpath" value="${pageContext.request.contextPath}" />

<%
  if (!"proveedor".equals(session.getAttribute("rol"))) {
      response.sendRedirect("login.jsp?error=permisos");
      return;
  }
%>

<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <title>Mis productos – Proveedor</title>
  <link rel="stylesheet" href="${cpath}/assets/css/bootstrap.min.css">
  <link rel="stylesheet" href="${cpath}/assets/css/templatemo.css">
  <link rel="stylesheet" href="${cpath}/assets/css/custom.css">
</head>

<body class="bg-light">

<!-- ======= Navbar ======= -->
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
  <h3 class="mb-3">Productos suministrados por mí</h3>

  <!-- ======= Mensajes ======= -->
  <c:if test="${not empty param.msg}">
    <div class="alert alert-success py-2">✅ Operación realizada: ${param.msg}</div>
  </c:if>
  <c:if test="${not empty param.error}">
    <div class="alert alert-danger py-2">⚠️ Ocurrió un problema: ${param.error}</div>
  </c:if>

  <!-- ======= Tabla de productos ======= -->
  <div class="card shadow-sm mb-4">
    <div class="card-body table-responsive">
      <table class="table table-hover align-middle">
        <thead class="table-light">
          <tr>
            <th>#</th>
            <th>Producto</th>
            <th>Bodega</th>
            <th>Precio compra</th>
            <th>Entrega (días)</th>
            <th>Fecha registro</th>
            <th>Estado</th>
            <th style="width: 1%"></th>
          </tr>
        </thead>
        <tbody>
        <c:forEach var="r" items="${items}">
          <tr>
            <td>${r.idProdProv}</td>
            <td>${r.producto} (ID ${r.idProducto})</td>
            <td>${r.bodega} (ID ${r.idBodega})</td>
            <td>$ ${r.precioCompra}</td>
            <td>${r.tiempoEntrega}</td>
            <td><fmt:formatDate value="${r.fechaRegistro}" pattern="yyyy-MM-dd"/></td>
            <td>
              <span class="badge bg-${r.estado eq 'activo' ? 'success' : 'secondary'} text-capitalize">
                ${r.estado}
              </span>
            </td>
            <td>
              <form action="${cpath}/ProveedorProductoServlet" method="post" 
                    onsubmit="return confirm('¿Seguro que deseas eliminar este registro?');">
                <input type="hidden" name="accion" value="eliminar">
                <input type="hidden" name="id_prod_prov" value="${r.idProdProv}">
                <button class="btn btn-sm btn-outline-danger">Eliminar</button>
              </form>
            </td>
          </tr>
        </c:forEach>
        <c:if test="${empty items}">
          <tr><td colspan="8" class="text-center text-muted">Aún no has registrado productos.</td></tr>
        </c:if>
        </tbody>
      </table>
    </div>
  </div>

  <!-- ======= Formulario Alta Rápida ======= -->
  <div class="card shadow-sm">
    <div class="card-header bg-white"><strong>Nuevo producto por proveedor</strong></div>
    <div class="card-body">
      <form action="${cpath}/ProveedorProductoServlet" method="post" class="row g-3">
        <input type="hidden" name="accion" value="crear">

        <div class="col-md-5">
          <label class="form-label">Producto</label>
          <select name="id_producto" class="form-select" required>
            <option value="" disabled selected>Seleccione...</option>
            <c:forEach var="p" items="${productos}">
              <option value="${p.id}">${p.nombre} (ID ${p.id})</option>
            </c:forEach>
          </select>
        </div>

        <div class="col-md-4">
          <label class="form-label">Bodega</label>
          <select name="id_bodega" class="form-select" required>
            <option value="" disabled selected>Seleccione...</option>
            <c:forEach var="b" items="${bodegas}">
              <option value="${b.id}">${b.nombre} (ID ${b.id})</option>
            </c:forEach>
          </select>
        </div>

        <div class="col-md-3">
          <label class="form-label">Precio compra</label>
          <input type="number" step="0.01" min="0" name="precio_compra" class="form-control" required>
        </div>

        <div class="col-md-3">
          <label class="form-label">Entrega (días)</label>
          <input type="number" min="0" name="tiempo_entrega" class="form-control" required>
        </div>

        <div class="col-md-3">
          <label class="form-label">Estado</label>
          <select name="estado" class="form-select" required>
            <option value="activo">activo</option>
            <option value="inactivo">inactivo</option>
          </select>
        </div>

        <div class="col-md-12 text-end">
          <button class="btn btn-success">Guardar</button>
        </div>
      </form>
    </div>
  </div>
</div>

<script src="${cpath}/assets/js/bootstrap.bundle.min.js"></script>
</body>
</html>
