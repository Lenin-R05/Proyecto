<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Auditoría de Ventas - Contabilidad</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.datatables.net/1.13.7/css/dataTables.bootstrap5.min.css" rel="stylesheet">
</head>
<body>
    <nav class="navbar navbar-expand-lg navbar-dark bg-primary">
        <div class="container">
            <span class="navbar-brand">
                <i class="bi bi-graph-up"></i>
                Auditoría de Ventas
            </span>
            <div class="navbar-nav ms-auto">
                <span class="navbar-text me-3">
                    Bienvenido: ${sessionScope.usuarioNombre}
                </span>
                <a href="LoginServlet?accion=logout" class="btn btn-outline-light btn-sm">Salir</a>
            </div>
        </div>
    </nav>

    <div class="container mt-4">
        <div class="row">
            <div class="col-12">
                <h2><i class="bi bi-clipboard-check"></i> Panel de Auditoría</h2>
                <p class="text-muted">Verificación de facturas vs. detalles de venta</p>
            </div>
        </div>

        <!-- Filtros -->
        <div class="row mb-4">
            <div class="col-md-3">
                <label class="form-label">Desde</label>
                <input type="date" id="desde" class="form-control" value="${desde}">
            </div>
            <div class="col-md-3">
                <label class="form-label">Hasta</label>
                <input type="date" id="hasta" class="form-control" value="${hasta}">
            </div>
            <div class="col-md-3 d-flex align-items-end">
                <button id="filtrar" class="btn btn-primary w-100">
                    <i class="bi bi-funnel"></i> Filtrar
                </button>
            </div>
            <div class="d-flex justify-content-between align-items-center mb-3">
                <!-- Botón Excel -->
                <form action="ExportarExcel" method="post" class="d-inline">
                    <button type="submit" class="btn btn-success">
                        Exportar a Excel
                    </button>
                </form>

                <!-- Buscador de Factura -->
                <form action="factura_detalle.jsp" method="get" class="d-flex">
                    <input type="text" 
                           name="numero" 
                           class="form-control me-2" 
                           placeholder="Ej: F-20251001-001" 
                           style="width: 200px;"
                           required>
                    <button type="submit" class="btn btn-primary">
                        Ver Factura
                    </button>
                </form>
            </div>
        </div>

        <!-- Tabla Principal -->
        <div class="card shadow">
            <div class="card-header bg-success text-white">
                <h5 class="mb-0">
                    <i class="bi bi-table"></i>
                    Resultados: <span id="total-registros">${auditoria.size()}</span> ventas auditadas
                </h5>
            </div>
            <div class="card-body p-0">
                <div class="table-responsive">
                    <table id="tablaAuditoria" class="table table-hover mb-0">
                        <thead class="table-dark">
                            <tr>
                                <th>ID Carrito</th>
                                <th>Cliente</th>
                                <th>Fecha</th>
                                <th>Factura</th>
                                <th>Total Factura</th>
                                <th>Total Calculado</th>
                                <th>Diferencia</th>
                                <th>Estado</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="venta" items="${auditoria}">
                                <c:set var="diferencia" 
                                    value="${venta.total_factura - venta.total_calculado_detalle}" />
                                <tr class="${venta.verificacion_total == 'Discrepancia' ? 'table-danger' : ''}">
                                    <td><strong>${venta.id_carrito}</strong></td>
                                    <td>${venta.cliente}</td>
                                    <td>
                                        <fmt:formatDate value="${venta.fecha_compra}" 
                                            pattern="dd/MM/yyyy" />
                                    </td>
                                    <td>${venta.numero_factura}</td>
                                    <td class="text-end">
                                        $<fmt:formatNumber value="${venta.total_factura}" 
                                            pattern="#,##0.00" />
                                    </td>
                                    <td class="text-end">
                                        $<fmt:formatNumber value="${venta.total_calculado_detalle}" 
                                            pattern="#,##0.00" />
                                    </td>
                                    <td class="text-end ${diferencia != 0 ? 'text-danger fw-bold' : ''}">
                                        $<fmt:formatNumber value="${diferencia}" 
                                            pattern="#,##0.00" />
                                    </td>
                                    <td>
                                        <span class="badge ${venta.verificacion_total == 'Coincide' ? 
                                            'bg-success' : 'bg-danger'}">
                                            ${venta.verificacion_total}
                                        </span>
                                    </td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>

        <!-- Resumen Estadístico -->
        <div class="row mt-4">
            <div class="col-md-3">
                <div class="card bg-primary text-white">
                    <div class="card-body text-center">
                        <h3>${auditoria.size()}</h3>
                        <small>Total Ventas</small>
                    </div>
                </div>
            </div>
            <div class="col-md-3">
                <div class="card bg-success text-white">
                    <div class="card-body text-center">
                        <h3>
                            <c:set var="coinciden" value="0" />
                            <c:forEach var="v" items="${auditoria}">
                                <c:if test="${v.verificacion_total == 'Coincide'}">
                                    <c:set var="coinciden" value="${coinciden + 1}" />
                                </c:if>
                            </c:forEach>
                            ${coinciden}
                        </h3>
                        <small>Coinciden</small>
                    </div>
                </div>
            </div>
            <div class="col-md-3">
                <div class="card bg-danger text-white">
                    <div class="card-body text-center">
                        <h3>
                            ${auditoria.size() - coinciden}
                        </h3>
                        <small>Discrepancias</small>
                    </div>
                </div>
            </div>
            <div class="col-md-3">
                <div class="card bg-info text-white">
                    <div class="card-body text-center">
                        <h3>
                            $<c:set var="total" value="0" />
                            <c:forEach var="v" items="${auditoria}">
                                <c:set var="total" value="${total + v.total_factura}" />
                            </c:forEach>
                            <fmt:formatNumber value="${total}" pattern="#,##0" />
                        </h3>
                        <small>Ingresos Facturados</small>
                    </div>
                </div>
            </div>
        </div>
    </div>

    <!-- Scripts -->
    <script src="https://code.jquery.com/jquery-3.7.0.min.js"></script>
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
    <script src="https://cdn.datatables.net/1.13.7/js/jquery.dataTables.min.js"></script>
    <script src="https://cdn.datatables.net/1.13.7/js/dataTables.bootstrap5.min.js"></script>
    <script src="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.1/font/bootstrap-icons.js"></script>

    <script>
        let tabla;

        $(document).ready(function() {
            tabla = $('#tablaAuditoria').DataTable({
                language: { url: '//cdn.datatables.net/plug-ins/1.13.7/i18n/es-ES.json' },
                pageLength: 25,
                order: [[2, 'desc']],
                columnDefs: [
                    { targets: [4,5,6], className: 'text-end' }
                ]
            });
            actualizarTotal();
        });

        $('#filtrar').click(function() {
            const desde = $('#desde').val();
            const hasta = $('#hasta').val();
            window.location = 'auditoria?desde=' + desde + '&hasta=' + hasta;
        });

        $('#exportar').click(function() {
            const desde = $('#desde').val();
            const hasta = $('#hasta').val();
            window.location = 'exportarAuditoria?desde=' + desde + '&hasta=' + hasta;
        });

        function actualizarTotal() {
            $('#total-registros').text(tabla.page.info().recordsTotal);
        }
    </script>
</body>
</html>