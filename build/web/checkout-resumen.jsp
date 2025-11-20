<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="cpath" value="${pageContext.request.contextPath}" />

<%
  java.util.Map<Integer, com.upec.proyecto.servlet.CarritoServlet.Item> cart =
      (java.util.Map<Integer, com.upec.proyecto.servlet.CarritoServlet.Item>)
      session.getAttribute("cart");
  if (cart == null) cart = new java.util.LinkedHashMap<>();
  request.setAttribute("cartItems", cart.values());

  java.util.Map data = (java.util.Map) session.getAttribute("checkoutData");
  request.setAttribute("chk", data);
%>

<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <title>Resumen de compra</title>
  <link rel="stylesheet" href="${cpath}/assets/css/bootstrap.min.css">
</head>
<body class="bg-light">
<nav class="navbar navbar-expand-lg navbar-light shadow-sm">
  <div class="container">
    <a class="navbar-brand text-success logo h1" href="${cpath}/index.jsp">Zay</a>
  </div>
</nav>

<div class="container my-4">
  <h3 class="mb-3">Resumen</h3>

  <div class="row g-3">
    <div class="col-lg-8">
      <div class="card">
        <div class="card-body table-responsive">
          <table class="table align-middle">
            <thead class="table-light"><tr><th>Producto</th><th>Precio</th><th>Cant.</th><th>Subtotal</th></tr></thead>
            <tbody>
              <c:set var="total" value="0" />
              <c:forEach var="it" items="${cartItems}">
                <tr>
                  <td>${it.nombre}</td>
                  <td><fmt:formatNumber value="${it.precio}" type="currency" /></td>
                  <td>${it.cantidad}</td>
                  <td><fmt:formatNumber value="${it.subtotal()}" type="currency" /></td>
                </tr>
                <c:set var="total" value="${total + it.subtotal()}" />
              </c:forEach>
              <tr><th colspan="3" class="text-end">Total</th>
                  <th><fmt:formatNumber value="${total}" type="currency" /></th></tr>
            </tbody>
          </table>
        </div>
      </div>
    </div>

    <div class="col-lg-4">
      <div class="card">
        <div class="card-body">
          <h6>Datos</h6>
          <ul class="list-unstyled small">
            <li><b>Tipo envío:</b> ${chk.tipoEnvio}</li>
            <li><b>Método pago:</b> ${chk.metodoPago}</li>
          </ul>
          <form action="${cpath}/CheckoutServlet" method="post">
            <input type="hidden" name="step" value="confirmar">
            <button class="btn btn-success w-100">Confirmar compra</button>
          </form>
          <a class="btn btn-link w-100 mt-2" href="${cpath}/CheckoutServlet?step=captura">Editar datos</a>
        </div>
      </div>
    </div>
  </div>
</div>

<script src="${cpath}/assets/js/bootstrap.bundle.min.js"></script>
</body>
</html>
