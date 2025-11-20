<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.*" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%
    // Totales desde request o calculados del carrito en sesión
    Double subtotal = (Double) request.getAttribute("subtotal");
    Double iva = (Double) request.getAttribute("iva");
    Double envio = (Double) request.getAttribute("costoEnvio");
    Double total = (Double) request.getAttribute("total");

    @SuppressWarnings("unchecked")
    List<Map<String,Object>> carrito = (List<Map<String,Object>>) session.getAttribute("carrito");
    if ((subtotal == null || iva == null || envio == null || total == null) && carrito != null) {
        double s = 0.0;
        for (Map<String,Object> it : carrito) {
            double precio = ((Number)it.get("precio")).doubleValue();
            int cant = ((Number)it.get("cantidad")).intValue();
            s += precio * cant;
        }
        subtotal = s;
        iva = s * 0.15;
        envio = s >= 100 ? 0.0 : 5.0;
        total = subtotal + iva + envio;
    }
%>
<c:set var="cpath" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <title>Finalizar Compra</title>
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
  <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css" rel="stylesheet">
  <style>
    body{background:linear-gradient(135deg,#6a11cb 0%,#2575fc 100%);min-height:100vh;font-family:Segoe UI,Tahoma,Verdana,sans-serif;padding:40px 0}
    .checkout{max-width:1000px;margin:auto;background:#fff;border-radius:18px;box-shadow:0 12px 40px rgba(0,0,0,.2);padding:32px}
    .section-title{color:#4b5bdc;font-weight:800;margin-bottom:18px;display:flex;align-items:center;gap:10px}
    .pay-card{border:2px solid #e3e6f9;border-radius:12px;padding:14px;display:flex;align-items:center;gap:10px;cursor:pointer}
    .pay-card.active{border-color:#4b5bdc;box-shadow:0 0 0 4px rgba(75,91,220,.08)}
    .pay-form{background:#f9fbff;border-radius:12px;padding:18px;border:1px dashed #cfd6ff}
    .help-msg{background:#fff8e1;border:1px solid #ffe08a;color:#6b5600;border-radius:10px;padding:12px}
    .resumen{background:#f7f8fb;border-radius:12px;padding:22px;border-left:5px solid #4b5bdc}
    .resumen .line{display:flex;justify-content:space-between;padding:6px 0}
    .resumen .total{font-size:22px;color:#1aa54b;font-weight:800;border-top:2px solid #bfc8ff;margin-top:12px;padding-top:12px}
    .btn-confirm{background:#1aa54b;border:none;padding:14px 22px;border-radius:12px;font-weight:700}
    .btn-invoice{background:#4b5bdc;border:none;padding:14px 22px;border-radius:12px;font-weight:700}
  </style>
</head>
<body>
<div class="checkout">
  <h4 class="section-title"><i class="fa-solid fa-user"></i> Datos del Cliente</h4>

  <form id="formCheckout" action="${cpath}/PagoServlet" method="post">
    <input type="hidden" name="action" value="procesarPago">
    <input type="hidden" name="metodoPago" id="metodoPagoHidden" value="efectivo">

    <div class="row g-3">
      <div class="col-md-6">
        <label class="form-label">Nombre Completo *</label>
        <input type="text" class="form-control" name="nombre" required>
      </div>
      <div class="col-md-6">
        <label class="form-label">Email *</label>
        <input type="email" class="form-control" name="email" required>
      </div>
      <div class="col-md-6">
        <label class="form-label">Teléfono *</label>
        <input type="text" class="form-control" name="telefono" required>
      </div>
      <div class="col-md-3">
        <label class="form-label">Ciudad *</label>
        <input type="text" class="form-control" name="ciudad" required>
      </div>
      <div class="col-md-3">
        <label class="form-label">Documento</label>
        <input type="text" class="form-control" name="numeroDocumento">
        <input type="hidden" name="tipoDocumento" value="Cédula">
      </div>
      <div class="col-12">
        <label class="form-label">Dirección Completa *</label>
        <input type="text" class="form-control" name="direccion" required>
      </div>
      <div class="col-md-3">
        <label class="form-label">Código Postal</label>
        <input type="text" class="form-control" name="codigo_postal">
      </div>
      <div class="col-md-9">
        <label class="form-label">Referencia</label>
        <input type="text" class="form-control" name="referencia">
      </div>
    </div>

    <!-- Método de pago -->
    <div class="mt-4">
      <h4 class="section-title"><i class="fa-solid fa-credit-card"></i> Método de Pago</h4>
      <div class="row g-3">
        <div class="col-md-4">
          <label class="pay-card w-100" id="cardEfectivo">
            <input type="radio" name="pagoRadio" value="efectivo" hidden checked>
            <i class="fa-solid fa-money-bill-wave"></i> Efectivo
          </label>
        </div>
        <div class="col-md-4">
          <label class="pay-card w-100" id="cardTarjeta">
            <input type="radio" name="pagoRadio" value="tarjeta" hidden>
            <i class="fa-solid fa-credit-card"></i> Tarjeta
          </label>
        </div>
        <div class="col-md-4">
          <label class="pay-card w-100" id="cardTransferencia">
            <input type="radio" name="pagoRadio" value="transferencia" hidden>
            <i class="fa-solid fa-building-columns"></i> Transferencia
          </label>
        </div>
      </div>

      <!-- EFECTIVO -->
      <div id="secEfectivo" class="mt-3">
        <div class="help-msg">
          <strong>Pago en efectivo:</strong> Por favor, <u>acércate a la tienda en físico</u> para cancelar y retirar tu pedido.
        </div>
      </div>

      <!-- TARJETA -->
      <div id="secTarjeta" class="mt-3 d-none">
        <div class="pay-form">
          <div class="row g-3">
            <div class="col-md-6">
              <label class="form-label">Titular</label>
              <input type="text" class="form-control" name="cc_titular">
            </div>
            <div class="col-md-6">
              <label class="form-label">Número</label>
              <input type="text" class="form-control" name="cc_numero" maxlength="19" placeholder="4111 1111 1111 1111">
            </div>
            <div class="col-md-4">
              <label class="form-label">Vencimiento (MM/AA)</label>
              <input type="text" class="form-control" name="cc_exp" maxlength="5" placeholder="08/27">
            </div>
            <div class="col-md-4">
              <label class="form-label">CVV</label>
              <input type="password" class="form-control" name="cc_cvv" maxlength="4">
            </div>
            <div class="col-md-4">
              <label class="form-label">Identificación</label>
              <input type="text" class="form-control" name="cc_id">
            </div>
          </div>
        </div>
      </div>

      <!-- TRANSFERENCIA -->
      <div id="secTransferencia" class="mt-3 d-none">
        <div class="pay-form">
          <div class="row g-3">
            <div class="col-md-6">
              <label class="form-label">Banco</label>
              <input type="text" class="form-control" value="Banco Pichincha" disabled>
            </div>
            <div class="col-md-6">
              <label class="form-label">Titular</label>
              <input type="text" class="form-control" value="Mi Tienda S.A." disabled>
            </div>
            <div class="col-md-6">
              <label class="form-label">Cuenta Corriente</label>
              <input type="text" class="form-control" value="2104859634" disabled>
            </div>
            <div class="col-md-6">
              <label class="form-label">RUC</label>
              <input type="text" class="form-control" value="1234567890001" disabled>
            </div>
            <div class="col-md-12">
              <label class="form-label">N° de Comprobante / Referencia</label>
              <input type="text" class="form-control" name="trx_referencia" placeholder="Ej: 2025-TRX-000123">
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- Resumen -->
    <div class="mt-4">
      <h4 class="section-title"><i class="fa-solid fa-receipt"></i> Resumen de tu Compra</h4>
      <div class="resumen">
        <div class="line"><span>Subtotal:</span><span>$<%= String.format(java.util.Locale.US,"%.2f", subtotal!=null?subtotal:0.0) %></span></div>
        <div class="line"><span>IVA (15%):</span><span>$<%= String.format(java.util.Locale.US,"%.2f", iva!=null?iva:0.0) %></span></div>
        <div class="line"><span>Costo de Envío:</span><span>$<%= String.format(java.util.Locale.US,"%.2f", envio!=null?envio:0.0) %></span></div>
        <div class="total d-flex justify-content-between"><span>TOTAL A PAGAR:</span><span>$<%= String.format(java.util.Locale.US,"%.2f", total!=null?total:0.0) %></span></div>
      </div>
    </div>

    <!-- Acciones -->
    <div class="d-flex flex-column flex-md-row gap-3 justify-content-end mt-4">
      <button type="submit" id="btnConfirmar" class="btn btn-confirm">
        <i class="fa-solid fa-check"></i> Confirmar y Pagar
      </button>
      <!-- Ver factura SIEMPRE abre (evita popups bloqueados) -->
      <a href="${cpath}/FacturaServlet?action=ver" target="_blank" class="btn btn-invoice" id="btnVerFactura">
        <i class="fa-regular fa-file-lines"></i> Ver Factura
      </a>
    </div>
  </form>
</div>

<!-- Modal Compra confirmada -->
<div class="modal fade" id="modalConfirmada" tabindex="-1" aria-hidden="true">
  <div class="modal-dialog modal-dialog-centered">
    <div class="modal-content" style="border-radius:14px;">
      <div class="modal-body text-center p-4">
        <i class="fa-solid fa-circle-check text-success" style="font-size:48px;"></i>
        <h5 class="mt-3 mb-1">¡Compra confirmada!</h5>
        <p class="text-muted mb-0">Procesando tu pago y generando la factura…</p>
      </div>
    </div>
  </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
<script>
  // Selección de método
  const cardE = document.getElementById('cardEfectivo');
  const cardT = document.getElementById('cardTarjeta');
  const cardB = document.getElementById('cardTransferencia');
  const secE = document.getElementById('secEfectivo');
  const secT = document.getElementById('secTarjeta');
  const secB = document.getElementById('secTransferencia');
  const hiddenMetodo = document.getElementById('metodoPagoHidden');
  const form = document.getElementById('formCheckout');

  const fTit = () => form.querySelector('[name="cc_titular"]');
  const fNum = () => form.querySelector('[name="cc_numero"]');
  const fExp = () => form.querySelector('[name="cc_exp"]');
  const fCvv = () => form.querySelector('[name="cc_cvv"]');

  function toggleRequiredTarjeta(on) {
    [fTit(), fNum(), fExp(), fCvv()].forEach(i => {
      if (!i) return;
      if (on) i.setAttribute('required', 'required'); else i.removeAttribute('required');
    });
  }

  function setMetodo(m){
    hiddenMetodo.value = m;
    cardE.classList.toggle('active', m==='efectivo');
    cardT.classList.toggle('active', m==='tarjeta');
    cardB.classList.toggle('active', m==='transferencia');
    secE.classList.toggle('d-none', m!=='efectivo');
    secT.classList.toggle('d-none', m!=='tarjeta');
    secB.classList.toggle('d-none', m!=='transferencia');
    toggleRequiredTarjeta(m==='tarjeta');
  }

  cardE.addEventListener('click', ()=> setMetodo('efectivo'));
  cardT.addEventListener('click', ()=> setMetodo('tarjeta'));
  cardB.addEventListener('click', ()=> setMetodo('transferencia'));
  setMetodo('efectivo');

  // Normaliza número de tarjeta
  fNum()?.addEventListener('input', e=>{
    e.target.value = e.target.value.replace(/[^\d]/g,'').replace(/(.{4})/g,'$1 ').trim();
  });

  // Submit: muestra modal y deja continuar al PagoServlet
  form.addEventListener('submit', function(e){
    if (hiddenMetodo.value === 'transferencia') {
      const ref = form.querySelector('[name="trx_referencia"]');
      if (!ref || !ref.value.trim()) {
        ref?.classList.add('is-invalid');
        ref?.addEventListener('input', ()=> ref.classList.remove('is-invalid'), {once:true});
        e.preventDefault();
        return;
      }
    }
    const modal = new bootstrap.Modal(document.getElementById('modalConfirmada'));
    modal.show();
  });
</script>
</body>
</html>
