<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="cpath" value="${pageContext.request.contextPath}" />

<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <title>Mi Carrito</title>
  <link rel="stylesheet" href="${cpath}/assets/css/bootstrap.min.css">
</head>
<body class="bg-light">

<nav class="navbar navbar-expand-lg navbar-light shadow">
  <div class="container">
    <a class="navbar-brand text-success logo h1" href="${cpath}/index.jsp">Zay</a>
    <div>
      <a class="btn btn-outline-secondary btn-sm" href="${cpath}/shop.jsp">Seguir comprando</a>
    </div>
  </div>
</nav>

<div class="container my-4">

  <c:if test="${not empty param.msg}">
    <div class="alert alert-success">¡Compra confirmada! Factura #${param.idFactura}</div>
  </c:if>
  <c:if test="${not empty param.error}">
    <div class="alert alert-danger">Ocurrió un problema: ${param.error}</div>
  </c:if>

  <h3 class="mb-3">Mi carrito</h3>

  <c:set var="cart" value="${sessionScope.cart}" />
  <c:choose>
    <c:when test="${empty cart}">
      <div class="alert alert-info">Tu carrito está vacío.</div>
    </c:when>
    <c:otherwise>
      <div class="card shadow-sm">
        <div class="table-responsive">
          <table class="table align-middle mb-0">
            <thead class="table-light">
              <tr>
                <th>Producto</th>
                <th style="width:120px;">Precio</th>
                <th style="width:140px;">Cantidad</th>
                <th style="width:120px;">Subtotal</th>
                <th style="width:1%;"></th>
              </tr>
            </thead>
            <tbody>
              <c:forEach var="i" items="${cart}">
                <tr>
                  <td>${i.nombre}</td>
                  <td>$ ${i.precioUnit}</td>
                  <td>
                    <form action="${cpath}/CarritoServlet" method="post" class="d-flex">
                      <input type="hidden" name="accion" value="update"/>
                      <input type="hidden" name="id_producto" value="${i.idProducto}"/>
                      <input type="number" name="cantidad" min="1" value="${i.cantidad}" class="form-control form-control-sm me-2" style="width:80px"/>
                      <button class="btn btn-outline-primary btn-sm">Actualizar</button>
                    </form>
                  </td>
                  <td>$ ${i.subtotal()}</td>
                  <td>
                    <form action="${cpath}/CarritoServlet" method="post" onsubmit="return confirm('¿Eliminar?')">
                      <input type="hidden" name="accion" value="remove"/>
                      <input type="hidden" name="id_producto" value="${i.idProducto}"/>
                      <button class="btn btn-outline-danger btn-sm">X</button>
                    </form>
                  </td>
                </tr>
              </c:forEach>
            </tbody>
            <tfoot>
              <tr>
                <th class="text-end" colspan="3">Total</th>
                <th>$ ${requestScope.total}</th>
                <th></th>
              </tr>
            </tfoot>
          </table>
        </div>

        <div class="card-body d-flex justify-content-between">
          <form action="${cpath}/CarritoServlet" method="post" onsubmit="return confirm('Vaciar carrito?')">
            <input type="hidden" name="accion" value="clear">
            <button class="btn btn-outline-secondary">Vaciar</button>
          </form>

          <form action="${cpath}/CarritoServlet" method="post">
            <input type="hidden" name="accion" value="checkout">
            <button class="btn btn-success">Confirmar compra</button>
          </form>
        </div>
      </div>
    </c:otherwise>
  </c:choose>
</div>

<script src="${cpath}/assets/js/bootstrap.bundle.min.js"></script>
</body>
</html>
