<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%
  // Verificar sesión de empleado
  String usuarioTipo = (String) session.getAttribute("usuarioTipo");
  if (usuarioTipo == null || !"empleado".equals(usuarioTipo)) {
      response.sendRedirect(request.getContextPath() + "/login.jsp");
      return;
  }
%>
<c:set var="cp" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>MI CONTA - Dashboard</title>
    <!-- CSS -->
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
    <!-- Paleta y estilos globales -->
    <link rel="stylesheet" href="${cp}/assets/css/custom.css">
    <style>
        /* Mantengo tu look & feel, usando verdes coherentes */
        :root {
            --primary-green: #22c55e;
            --secondary-green: #16a34a;
            --dark-green: #15803d;
        }
        body { background:#f8f9fa; }
        .sidebar{
            min-height:100vh;
            background: linear-gradient(180deg, var(--primary-green) 0%, var(--secondary-green) 100%);
            color:#fff; padding:20px;
        }
        .sidebar-logo{ font-size:2rem; font-weight:bold; margin-bottom:30px; text-align:center; }
        .sidebar-menu{ list-style:none; padding:0; }
        .sidebar-menu-item{ margin:5px 0; }
        .sidebar-menu-link{
            display:flex; align-items:center; gap:10px;
            padding:12px 15px; color:#fff; text-decoration:none; border-radius:10px;
            transition:all .3s ease;
        }
        .sidebar-menu-link:hover, .sidebar-menu-link.active{
            background: rgba(255,255,255,.2); padding-left:20px;
        }
        .sidebar-menu-link i{ width:20px; }
        .sidebar-section-title{
            font-size:.85rem; font-weight:bold; text-transform:uppercase;
            margin:20px 0 10px; opacity:.85;
        }
        .dashboard-card{
            background:#fff; border-radius:15px; padding:25px;
            box-shadow:0 2px 10px rgba(0,0,0,.08); transition:all .3s ease; height:100%;
        }
        .dashboard-card:hover{ transform:translateY(-5px); box-shadow:0 8px 24px rgba(0,0,0,.12); }
        .card-icon{ width:60px; height:60px; border-radius:15px; display:flex; align-items:center; justify-content:center; font-size:1.5rem; margin-bottom:15px; }
        .card-icon.success{ background:linear-gradient(135deg,#22c55e 0%, #16a34a 100%); color:#fff; }
        .card-icon.danger{ background:linear-gradient(135deg,#d9534f 0%, #c9302c 100%); color:#fff; }
        .card-icon.info{ background:linear-gradient(135deg,#5bc0de 0%, #46b8da 100%); color:#fff; }
        .card-icon.warning{ background:linear-gradient(135deg,#f0ad4e 0%, #ec971f 100%); color:#fff; }
        .stat-value{ font-size:2rem; font-weight:bold; color:#334155; }
        .stat-label{ color:#64748b; font-size:.92rem; }
        .header-top{ background:#fff; padding:15px 30px; box-shadow:0 2px 10px rgba(0,0,0,.05); margin-bottom:30px; }
        .user-info{ display:flex; align-items:center; gap:10px; }
        .user-avatar{ width:40px; height:40px; border-radius:50%; background:#22c55e; color:#fff; display:flex; align-items:center; justify-content:center; font-weight:bold; }
        .transaction-item{ padding:12px; border-bottom:1px solid #e5e7eb; }
        .transaction-item:last-child{ border-bottom:none; }
        .transaction-date{ font-size:0.85rem; color:#6b7280; }
        .transaction-amount{ font-weight:bold; }
        .transaction-amount.positive{ color:#22c55e; }
        .transaction-amount.negative{ color:#ef4444; }
    </style>
</head>
<body>
<div class="container-fluid">
  <div class="row">
    <!-- Sidebar -->
    <div class="col-md-3 col-lg-2 sidebar">
      <div class="sidebar-logo">
        <i class="fas fa-calculator me-2"></i> MI CONTA
      </div>
      <ul class="sidebar-menu">
        <li class="sidebar-menu-item">
          <a href="${cp}/miconta" class="sidebar-menu-link active">
            <i class="fas fa-home"></i><span>Dashboard</span>
          </a>
        </li>
        <li class="sidebar-section-title">Estados Financieros</li>
        <li class="sidebar-menu-item">
          <a href="${cp}/EstadosFinancierosServlet" class="sidebar-menu-link">
            <i class="fas fa-chart-line"></i><span>Estados Financieros</span>
          </a>
        </li>
        <li class="sidebar-menu-item">
          <a href="${cp}/balance-general.jsp" class="sidebar-menu-link">
            <i class="fas fa-balance-scale"></i><span>Balance General</span>
          </a>
        </li>
        <li class="sidebar-menu-item">
          <a href="${cp}/auditoria.jsp" class="sidebar-menu-link">
            <i class="fas fa-search-dollar"></i><span>Auditoría</span>
          </a>
        </li>
        <li class="sidebar-section-title">Registros</li>
        <li class="sidebar-menu-item">
          <a href="${cp}/libro-diario.jsp" class="sidebar-menu-link">
            <i class="fas fa-book"></i><span>Libro Diario</span>
          </a>
        </li>
        <li class="sidebar-menu-item">
          <a href="${cp}/libro-mayor.jsp" class="sidebar-menu-link">
            <i class="fas fa-book-open"></i><span>Libro Mayor</span>
          </a>
        </li>
        <li class="sidebar-section-title">Movimientos</li>
        <li class="sidebar-menu-item">
          <a href="${cp}/ingresos-lista.jsp" class="sidebar-menu-link">
            <i class="fas fa-arrow-up"></i><span>Ingresos</span>
          </a>
        </li>
        <li class="sidebar-menu-item">
          <a href="${cp}/egresos-lista.jsp" class="sidebar-menu-link">
            <i class="fas fa-arrow-down"></i><span>Egresos</span>
          </a>
        </li>
        <li class="sidebar-section-title">Cuentas</li>
        <li class="sidebar-menu-item">
          <a href="${cp}/cuentas-cobrar.jsp" class="sidebar-menu-link">
            <i class="fas fa-hand-holding-usd"></i><span>Por Cobrar</span>
          </a>
        </li>
        <li class="sidebar-menu-item">
          <a href="${cp}/cuentas-pagar.jsp" class="sidebar-menu-link">
            <i class="fas fa-money-check-alt"></i><span>Por Pagar</span>
          </a>
        </li>
        <li class="sidebar-section-title">Otros</li>
        <li class="sidebar-menu-item">
          <a href="${cp}/inventario-contable.jsp" class="sidebar-menu-link">
            <i class="fas fa-boxes"></i><span>Inventario</span>
          </a>
        </li>
        <li class="sidebar-menu-item">
          <a href="${cp}/calculadora-contable.jsp" class="sidebar-menu-link">
            <i class="fas fa-calculator"></i><span>Calculadora Contable</span>
          </a>
        </li>
        <li class="sidebar-menu-item">
          <a href="${cp}/reportes.jsp" class="sidebar-menu-link">
            <i class="fas fa-chart-bar"></i><span>Reportes</span>
          </a>
        </li>
      </ul>
    </div>
    <!-- Main -->
    <div class="col-md-9 col-lg-10 p-0">
      <!-- Header -->
      <div class="header-top">
        <div class="d-flex justify-content-between align-items-center">
          <div>
            <h4 class="mb-0">Dashboard Contable</h4>
            <small class="text-muted">Bienvenido al sistema de contabilidad</small>
          </div>
          <div class="user-info">
            <div class="user-avatar">
              <c:choose>
                <c:when test="${not empty sessionScope.usuarioNombre}">
                  ${sessionScope.usuarioNombre.substring(0,1)}
                </c:when>
                <c:otherwise>U</c:otherwise>
              </c:choose>
            </div>
            <div>
              <div class="fw-bold">
                <c:choose>
                  <c:when test="${not empty sessionScope.usuarioNombre}">
                    ${sessionScope.usuarioNombre}
                  </c:when>
                  <c:otherwise>Usuario</c:otherwise>
                </c:choose>
              </div>
              <small class="text-muted">
                <c:out value="${sessionScope.usuarioTipo != null ? sessionScope.usuarioTipo : 'empleado'}"/>
              </small>
            </div>
            <a href="${cp}/LoginServlet?accion=logout" class="btn btn-sm btn-outline-danger ms-3">
              <i class="fas fa-sign-out-alt"></i> Salir
            </a>
          </div>
        </div>
      </div>
      <!-- Contenido -->
      <div class="container-fluid px-4">
        <!-- Tarjetas KPI -->
        <div class="row g-4 mb-4">
          <div class="col-md-3">
            <div class="dashboard-card">
              <div class="card-icon success"><i class="fas fa-dollar-sign"></i></div>
              <div class="stat-value">
                <fmt:formatNumber value="${ingresosMes != null ? ingresosMes : 0}" type="currency" currencySymbol="$"/>
              </div>
              <div class="stat-label">Total Ingresos del Mes</div>
            </div>
          </div>
          <div class="col-md-3">
            <div class="dashboard-card">
              <div class="card-icon danger"><i class="fas fa-money-bill-wave"></i></div>
              <div class="stat-value">
                <fmt:formatNumber value="${gastosMes != null ? gastosMes : 0}" type="currency" currencySymbol="$"/>
              </div>
              <div class="stat-label">Total Egresos del Mes</div>
            </div>
          </div>
          <div class="col-md-3">
            <div class="dashboard-card">
              <div class="card-icon info"><i class="fas fa-chart-line"></i></div>
              <div class="stat-value">
                <fmt:formatNumber value="${utilidadMes != null ? utilidadMes : 0}" type="currency" currencySymbol="$"/>
              </div>
              <div class="stat-label">Utilidad Neta del Mes</div>
            </div>
          </div>
          <div class="col-md-3">
            <div class="dashboard-card">
              <div class="card-icon warning"><i class="fas fa-percentage"></i></div>
              <div class="stat-value">
                <c:choose>
                  <c:when test="${kpis != null && kpis.liquidezCorriente != null}">
                    <fmt:formatNumber value="${kpis.liquidezCorriente}" maxFractionDigits="2"/>
                  </c:when>
                  <c:otherwise>0.00</c:otherwise>
                </c:choose>
              </div>
              <div class="stat-label">Ratio de Liquidez</div>
            </div>
          </div>
        </div>
        <!-- Acciones rápidas + actividad -->
        <div class="row g-4">
          <div class="col-md-4">
            <div class="dashboard-card">
              <h5 class="mb-3"><i class="fas fa-bolt text-warning me-2"></i>Acceso Rápido</h5>
              <div class="d-grid gap-2">
                <a href="${cp}/EstadosFinancierosServlet" class="btn btn-success">
                  <i class="fas fa-file-alt me-2"></i>Ver Estados Financieros
                </a>
                <a href="${cp}/calculadora-contable.jsp" class="btn btn-outline-success">
                  <i class="fas fa-calculator me-2"></i>Calculadora Contable
                </a>
                <a href="${cp}/ingresos-lista.jsp" class="btn btn-outline-primary">
                  <i class="fas fa-plus me-2"></i>Registrar Ingreso
                </a>
                <a href="${cp}/egresos-lista.jsp" class="btn btn-outline-danger">
                  <i class="fas fa-minus me-2"></i>Registrar Egreso
                </a>
              </div>
            </div>
          </div>
          <div class="col-md-8">
            <div class="dashboard-card">
              <h5 class="mb-3"><i class="fas fa-history text-info me-2"></i>Transacciones Recientes</h5>
              <c:choose>
                <c:when test="${not empty transaccionesRecientes}">
                  <div style="max-height:400px; overflow-y:auto;">
                    <c:forEach var="trans" items="${transaccionesRecientes}">
                      <div class="transaction-item">
                        <div class="d-flex justify-content-between align-items-center">
                          <div>
                            <div class="fw-bold">${trans.descripcion}</div>
                            <div class="transaction-date">
                              <fmt:formatDate value="${trans.fecha}" pattern="dd/MM/yyyy HH:mm"/>
                            </div>
                          </div>
                          <div class="transaction-amount ${trans.tipo == 'INGRESO' ? 'positive' : 'negative'}">
                            ${trans.tipo == 'INGRESO' ? '+' : '-'}
                            <fmt:formatNumber value="${trans.monto}" type="currency" currencySymbol="$"/>
                          </div>
                        </div>
                      </div>
                    </c:forEach>
                  </div>
                </c:when>
                <c:otherwise>
                  <div class="text-center text-muted py-5">
                    <i class="fas fa-inbox fa-3x mb-3"></i>
                    <p>No hay transacciones recientes</p>
                  </div>
                </c:otherwise>
              </c:choose>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</div>
<!-- JS -->
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>