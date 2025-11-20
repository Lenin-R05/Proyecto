<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="cpath" value="${pageContext.request.contextPath}" />

<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="utf-8">
  <title>${empty prod.nombre ? 'Producto' : prod.nombre} | Zay Shop</title>
  <meta name="viewport" content="width=device-width,initial-scale=1">
  <link rel="stylesheet" href="${cpath}/assets/css/bootstrap.min.css">
  <link rel="stylesheet" href="${cpath}/assets/css/templatemo.css">
  <link rel="stylesheet" href="${cpath}/assets/css/custom.css">
  <style>
    .img-cover{object-fit:cover; width:100%; height:420px;}
    .card-related img{object-fit:cover;height:160px;}
  </style>
</head>
<body>
<nav class="navbar navbar-expand-lg navbar-light shadow">
  <div class="container">
    <a class="navbar-brand text-success logo h1" href="${cpath}/index.jsp">Zay</a>
    <div class="ms-auto d-flex gap-2">
      <a class="btn btn-outline-secondary btn-sm" href="${cpath}/ShopServlet">Volver</a>
      <a class="btn btn-success btn-sm" href="${cpath}/CarritoServlet?accion=ver">
        <i class="fa fa-shopping-cart me-1"></i> Carrito
      </a>
    </div>
  </div>
</nav>

<section class="container py-5">
  <div class="row g-4">
    <div class="col-lg-5">
      <img class="img-cover" src="${cpath}/img/producto?id=${prod.id}" alt="${prod.nombre}">
    </div>
    <div class="col-lg-7">
      <h1 class="h3 mb-2">${prod.nombre}</h1>
      <div class="h4 text-success mb-3"><fmt:formatNumber value="${prod.precio}" type="currency"/></div>
      <p class="text-muted">${empty prod.descripcion ? 'Sin descripción disponible.' : prod.descripcion}</p>

      <form action="${cpath}/CarritoServlet" method="post" class="row g-2 mt-3">
        <input type="hidden" name="accion" value="addFromDetail">
        <input type="hidden" name="id_producto" value="${prod.id}">
        <div class="col-auto">
          <input type="number" name="cantidad" value="1" min="1" class="form-control">
        </div>
        <div class="col-auto">
          <button class="btn btn-success"><i class="fa fa-cart-plus me-1"></i> Añadir al carrito</button>
        </div>
      </form>
    </div>
  </div>
</section>

<c:if test="${not empty relacionados}">
<section class="container pb-5">
  <h4 class="mb-3">También te puede interesar</h4>
  <div class="row g-3">
    <c:forEach var="r" items="${relacionados}">
      <div class="col-12 col-sm-6 col-lg-3">
        <div class="card card-related h-100">
          <a href="${cpath}/ShopSingleServlet?id=${r.id}">
            <img class="card-img-top" src="${cpath}/img/producto?id=${r.id}" alt="${r.nombre}">
          </a>
          <div class="card-body">
            <a class="text-decoration-none text-dark" href="${cpath}/ShopSingleServlet?id=${r.id}">
              ${r.nombre}
            </a>
            <div class="text-success small"><fmt:formatNumber value="${r.precio}" type="currency"/></div>
            <form action="${cpath}/CarritoServlet" method="post" class="d-flex gap-2">
            <input type="hidden" name="accion" value="add">
            <input type="hidden" name="id_producto" value="${p.id}">
            <input type="number" name="cantidad" value="1" min="1" class="form-control form-control-sm" style="max-width:90px">
            <button class="btn btn-success btn-sm" type="submit"><i class="fa fa-cart-plus me-1"></i> Añadir</button>
          </form>

          </div>
        </div>
      </div>
    </c:forEach>
  </div>
</section>
</c:if>

<script src="${cpath}/assets/js/bootstrap.bundle.min.js"></script>
</body>
</html>
