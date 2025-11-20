<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.*" %>
<%@ page import="java.text.NumberFormat" %>
<%
    @SuppressWarnings("unchecked")
    Map<String, Object> pedido = (Map<String, Object>) session.getAttribute("pedidoActual");
    if (pedido == null) {
        response.sendRedirect(request.getContextPath() + "/ShopServlet?action=verCarrito");
        return;
    }
    @SuppressWarnings("unchecked")
    List<Map<String, Object>> productos = (List<Map<String, Object>>) pedido.get("productos");
    @SuppressWarnings("unchecked")
    Map<String, Object> direccion = (Map<String, Object>) pedido.get("direccion");
    @SuppressWarnings("unchecked")
    Map<String, Object> cliente = (Map<String, Object>) pedido.get("cliente");

    NumberFormat formatoMoneda = NumberFormat.getCurrencyInstance(new Locale("es", "EC"));
    formatoMoneda.setCurrency(java.util.Currency.getInstance("USD"));
    String cpath = request.getContextPath();
    boolean pagado = "1".equals(request.getParameter("pagado"));
%>
<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <title>Factura #<%= pedido.get("numero_factura") %></title>
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
  <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css" rel="stylesheet">
  <style>
    *{margin:0;padding:0;box-sizing:border-box}
    body{background:linear-gradient(135deg,#667eea 0%,#764ba2 100%);min-height:100vh;padding:40px 0;font-family:Segoe UI,Tahoma,Verdana,sans-serif}
    .container-factura{max-width:950px;margin:auto;background:#fff;border-radius:20px;box-shadow:0 15px 60px rgba(0,0,0,.3);padding:50px}
    .success-animation{text-align:center;margin-bottom:25px}
    .success-animation i{font-size:80px;color:#28a745}
    .header-factura{border-bottom:4px solid #667eea;margin:20px 0}
    .empresa-info{text-align:center}
    .empresa-info h3{color:#667eea;font-weight:800}
    .info-section{background:linear-gradient(135deg,#f8f9fa 0%,#e9ecef 100%);padding:20px;border-radius:12px;margin-bottom:20px;border-left:6px solid #667eea}
    .info-row{display:flex;justify-content:space-between;border-bottom:1px solid rgba(0,0,0,.08);padding:10px 0}
    .info-row:last-child{border-bottom:none}
    .badge-metodo{background:#667eea;color:#fff;border-radius:16px;padding:6px 12px}
    .badge-estado{background:linear-gradient(135deg,#28a745 0%,#20c997 100%);color:#fff;border-radius:16px;padding:6px 12px}
    .tabla-productos table{width:100%;border-collapse:separate;border-spacing:0;border-radius:12px;overflow:hidden;box-shadow:0 2px 15px rgba(0,0,0,.08)}
    .tabla-productos thead{background:linear-gradient(135deg,#667eea 0%,#764ba2 100%);color:#fff}
    .tabla-productos th,.tabla-productos td{padding:14px}
    .tabla-productos tbody tr{background:#fff;border-bottom:1px solid #e9ecef}
    .img-prod{width:64px;height:64px;object-fit:cover;border-radius:8px}
    .totales{background:linear-gradient(135deg,#f8f9fa 0%,#e9ecef 100%);padding:20px;border-radius:12px;margin-top:20px}
    .totales .final{border-top:4px solid #667eea;margin-top:10px;padding-top:10px;font-size:24px;font-weight:800;color:#667eea}
    .botones{display:flex;gap:12px;justify-content:center;margin-top:25px}
    .btn-imprimir{background:linear-gradient(135deg,#28a745 0%,#20c997 100%);color:#fff;border:none;padding:12px 24px;border-radius:12px;font-weight:700}
    .btn-terminar{background:linear-gradient(135deg,#667eea 0%,#764ba2 100%);color:#fff;border:none;padding:12px 24px;border-radius:12px;font-weight:700}
    @media print{body{background:#fff;padding:0}.botones,.success-animation{display:none!important}.container-factura{box-shadow:none;padding:20px}}
  </style>
</head>
<body>
<div class="container-factura">
  <div class="success-animation">
    <i class="fa-solid fa-circle-check"></i>
    <h3 class="mt-2"><%= pagado ? "¡Pago realizado!" : "¡Compra registrada!" %></h3>
    <p class="text-muted"><%= pagado ? "Tu pago fue procesado y la factura fue generada."
                                     : "Factura generada correctamente." %></p>
  </div>

  <div class="empresa-info">
    <div style="font-size:34px">🏪</div>
    <h3>MI TIENDA E-COMMERCE</h3>
    <p>Ibarra, Imbabura, Ecuador — RUC: 1234567890001</p>
    <p>Tel: 06-2955-000 — ventas@mitienda.com — www.mitienda.com</p>
  </div>

  <div class="header-factura"></div>

  <div class="info-section">
    <div class="info-row"><span><strong>Número de Factura</strong></span><span>#<%= pedido.get("numero_factura") %></span></div>
    <div class="info-row"><span><strong>Fecha y Hora</strong></span><span><%= pedido.get("fecha") %></span></div>
    <div class="info-row">
      <span><strong>Método de Pago</strong></span>
      <span class="badge-metodo">
        <i class="fas fa-<%= "efectivo".equals(String.valueOf(pedido.get("metodo_pago"))) ? "money-bill-wave" :
                       ("tarjeta".equals(String.valueOf(pedido.get("metodo_pago"))) ? "credit-card" :
                        ("transferencia".equals(String.valueOf(pedido.get("metodo_pago"))) ? "building-columns" : "wallet")) %>"></i>
        <%= String.valueOf(pedido.get("metodo_pago")).toUpperCase() %>
      </span>
    </div>
    <div class="info-row"><span><strong>Estado</strong></span><span class="badge-estado"><%= pedido.get("estado") %></span></div>
  </div>

  <div class="info-section">
    <h6 class="mb-2"><i class="fa-solid fa-user"></i> Datos del Cliente</h6>
    <div class="row g-2">
      <div class="col-md-6"><strong>Nombre:</strong> <%= cliente.get("nombre") %></div>
      <div class="col-md-6"><strong>Documento:</strong> <%= cliente.get("tipoDocumento") %> <%= cliente.get("numeroDocumento") %></div>
      <div class="col-md-6"><strong>Email:</strong> <%= cliente.get("email") %></div>
      <div class="col-md-6"><strong>Teléfono:</strong> <%= cliente.get("telefono") %></div>
      <div class="col-md-12"><strong>Dirección:</strong> <%= cliente.get("direccion") %>, <%= cliente.get("ciudad") %></div>
    </div>
  </div>

  <div class="info-section">
    <h6 class="mb-2"><i class="fa-solid fa-truck-fast"></i> Dirección de Envío</h6>
    <div class="row g-2">
      <div class="col-md-8"><strong>Dirección:</strong> <%= direccion.get("direccion") %></div>
      <div class="col-md-4"><strong>Ciudad:</strong> <%= direccion.get("ciudad") %>, <%= direccion.get("pais") %></div>
      <%
        Object cp = direccion.get("codigo_postal");
        Object ref = direccion.get("referencia");
        if (cp != null && !cp.toString().isEmpty()) {
      %>
      <div class="col-md-4"><strong>Código Postal:</strong> <%= cp %></div>
      <% } if (ref != null && !ref.toString().isEmpty()) { %>
      <div class="col-md-8"><strong>Referencia:</strong> <%= ref %></div>
      <% } %>
    </div>
  </div>

  <div class="tabla-productos table-responsive">
    <table class="table">
      <thead>
      <tr>
        <th>#</th>
        <th style="text-align:center;">Imagen</th>
        <th>Producto</th>
        <th style="text-align:center;">Cant.</th>
        <th style="text-align:right;">Precio</th>
        <th style="text-align:right;">Subtotal</th>
      </tr>
      </thead>
      <tbody>
      <%
        int idx = 1;
        for (Map<String, Object> p : productos) {
          String img = (p.get("imagen_url") != null && !p.get("imagen_url").toString().isEmpty())
                  ? p.get("imagen_url").toString()
                  : (cpath + "/assets/img/productos/" + p.get("id_producto") + ".jpg");
          double precio = ((Number)p.get("precio")).doubleValue();
          int cantidad = ((Number)p.get("cantidad")).intValue();
          double sub = ((Number)p.get("subtotal")).doubleValue();
      %>
      <tr>
        <td><%= idx++ %></td>
        <td style="text-align:center;"><img class="img-prod" src="<%= img %>" alt="<%= p.get("nombre") %>"
             onerror="this.onerror=null;this.src='<%= cpath %>/assets/img/no-image.png';"></td>
        <td><strong><%= p.get("nombre") %></strong><br><small>SKU: <%= p.get("id_producto") %></small></td>
        <td style="text-align:center;"><%= cantidad %></td>
        <td style="text-align:right;"><%= formatoMoneda.format(precio) %></td>
        <td style="text-align:right;"><strong><%= formatoMoneda.format(sub) %></strong></td>
      </tr>
      <% } %>
      </tbody>
    </table>
  </div>

  <div class="totales">
    <div class="d-flex justify-content-between"><span>Subtotal:</span>
      <strong><%= formatoMoneda.format(((Number)pedido.get("subtotal")).doubleValue()) %></strong></div>
    <div class="d-flex justify-content-between"><span>IVA (15%):</span>
      <strong><%= formatoMoneda.format(((Number)pedido.get("iva")).doubleValue()) %></strong></div>
    <div class="d-flex justify-content-between"><span>Costo de Envío:</span>
      <strong><%= formatoMoneda.format(((Number)pedido.get("costo_envio")).doubleValue()) %></strong></div>
    <div class="d-flex justify-content-between final"><span>TOTAL A PAGAR:</span>
      <span><%= formatoMoneda.format(((Number)pedido.get("total")).doubleValue()) %></span></div>
  </div>

  <div class="botones no-print">
    <button class="btn-imprimir" onclick="imprimirFactura()"><i class="fa-solid fa-print"></i> Imprimir</button>
    <a class="btn-terminar" href="<%= cpath %>/ShopServlet?action=listar"><i class="fa-solid fa-check-double"></i> Terminar</a>
  </div>

  <p class="text-center text-muted mt-3" style="font-size:12px">Factura generada el <%= pedido.get("fecha") %>.</p>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
<script>
  function imprimirFactura(){
    const t = document.title;
    document.title = 'Factura_<%= pedido.get("numero_factura") %>';
    window.print();
    setTimeout(()=>document.title=t,100);
  }
  window.addEventListener('load', function(){
    var auto = '<%= "1".equals(request.getParameter("print")) %>' === 'true';
    if (auto) setTimeout(()=> window.print(), 300);
  });
</script>
</body>
</html>
