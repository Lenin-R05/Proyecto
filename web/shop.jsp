<%@page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="cpath" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <title>Tienda</title>
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
  <style>
    .card-img-top{height:200px;object-fit:cover}
  </style>
</head>
<body class="bg-light">
<div class="container py-4">
  <h1 class="mb-4">Tienda</h1>
  <div class="row g-4">
    <c:forEach var="p" items="${productos}">
      <div class="col-md-4">
        <div class="card h-100">
          <img class="card-img-top" src="${p.imagenUrl}" alt="${p.nombre}">
          <div class="card-body d-flex flex-column">
            <h5 class="card-title">${p.nombre}</h5>
            <p class="card-text text-muted">${p.descripcion}</p>
            <div class="mt-auto d-flex justify-content-between align-items-center">
              <span class="fw-bold">$ ${p.precio}</span>
              <form action="${cpath}/ShopServlet" method="get" class="m-0">
                <input type="hidden" name="action" value="agregar">
                <input type="hidden" name="id" value="${p.id}">
                <input type="hidden" name="nombre" value="${p.nombre}">
                <input type="hidden" name="precio" value="${p.precio}">
                <input type="hidden" name="imagen_url" value="${p.imagenUrl}">
                <button class="btn btn-sm btn-primary" type="submit">Agregar</button>
              </form>
            </div>
          </div>
        </div>
      </div>
    </c:forEach>
  </div>

  <div class="text-end mt-4">
    <a href="${cpath}/ShopServlet?action=verCarrito" class="btn btn-success">Ver carrito</a>
  </div>
</div>
</body>
</html>