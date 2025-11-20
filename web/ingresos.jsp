<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Ingresos Contables | MICONTA</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
    <link rel="stylesheet" href="assets/css/styles-mejorados.css">
    <style>
        .page-header {
            background: linear-gradient(135deg, #56ab2f 0%, #a8e063 100%);
            color: white;
            padding: 40px 0;
            margin-bottom: 30px;
        }
        
        .info-card {
            background: white;
            border-radius: 15px;
            padding: 20px;
            margin-bottom: 20px;
            box-shadow: 0 4px 6px rgba(0,0,0,0.1);
        }
        
        .info-card h5 {
            color: #56ab2f;
            margin-bottom: 15px;
        }
        
        .stat-card {
            background: linear-gradient(135deg, #56ab2f 0%, #a8e063 100%);
            color: white;
            border-radius: 15px;
            padding: 25px;
            text-align: center;
            box-shadow: 0 4px 15px rgba(86, 171, 47, 0.3);
        }
        
        .stat-value {
            font-size: 2.5rem;
            font-weight: bold;
        }
        
        .action-btn {
            margin: 5px;
        }
    </style>
</head>
<body>
    <!-- Navbar -->
    <nav class="navbar navbar-expand-lg navbar-dark" style="background: linear-gradient(135deg, #2c3e50 0%, #34495e 100%);">
        <div class="container">
            <a class="navbar-brand" href="index.jsp">
                <span style="color: #5cb85c; font-size: 1.5rem; font-weight: bold;">Zay</span>
            </a>
            <div class="collapse navbar-collapse">
                <ul class="navbar-nav ms-auto">
                    <li class="nav-item"><a class="nav-link" href="index.jsp">Home</a></li>
                    <li class="nav-item"><a class="nav-link" href="miconta">MICONTA</a></li>
                    <li class="nav-item">
                        <span class="badge bg-success mx-2 mt-2">${sessionScope.cliente.nombre}</span>
                    </li>
                </ul>
            </div>
        </div>
    </nav>

    <!-- Header -->
    <div class="page-header">
        <div class="container">
            <h1 class="display-4">
                <i class="fas fa-arrow-circle-up me-3"></i>
                Gestión de Ingresos
            </h1>
            <p class="lead">Registro y control de todos los ingresos contables de la empresa</p>
            <nav aria-label="breadcrumb">
                <ol class="breadcrumb">
                    <li class="breadcrumb-item"><a href="index.jsp" class="text-white">Home</a></li>
                    <li class="breadcrumb-item"><a href="miconta" class="text-white">MICONTA</a></li>
                    <li class="breadcrumb-item active text-white">Ingresos</li>
                </ol>
            </nav>
        </div>
    </div>

    <div class="container my-5">
        <!-- Información Explicativa -->
        <div class="row mb-4">
            <div class="col-md-12">
                <div class="info-card">
                    <h5><i class="fas fa-info-circle me-2"></i>¿Qué son los Ingresos Contables?</h5>
                    <p class="mb-2">
                        Los <strong>ingresos</strong> representan todos los recursos económicos que entran a la empresa 
                        como resultado de sus actividades operativas. Son aumentos en los activos o disminuciones en los 
                        pasivos que resultan en incrementos en el patrimonio.
                    </p>
                    <div class="row mt-3">
                        <div class="col-md-6">
                            <h6><i class="fas fa-check-circle text-success me-2"></i>Tipos de Ingresos:</h6>
                            <ul>
                                <li><strong>Ventas:</strong> Ingresos por venta de productos o servicios</li>
                                <li><strong>Servicios:</strong> Ingresos por prestación de servicios</li>
                                <li><strong>Intereses:</strong> Rendimientos financieros</li>
                                <li><strong>Otros:</strong> Ingresos extraordinarios o diversos</li>
                            </ul>
                        </div>
                        <div class="col-md-6">
                            <h6><i class="fas fa-calculator text-info me-2"></i>Cómo se registran:</h6>
                            <ol>
                                <li>Identifica la fuente del ingreso</li>
                                <li>Registra el monto exacto recibido</li>
                                <li>Especifica la fecha de la transacción</li>
                                <li>Categoriza según el tipo de ingreso</li>
                                <li>Asocia con el cliente (si aplica)</li>
                            </ol>
                        </div>
                    </div>
                </div>
            </div>
        </div>

        <!-- Estadísticas -->
        <div class="row mb-4">
            <div class="col-md-4">
                <div class="stat-card">
                    <i class="fas fa-dollar-sign fa-3x mb-3"></i>
                    <div class="stat-label">Total Ingresos</div>
                    <div class="stat-value">
                        <fmt:formatNumber value="${totalIngresos}" type="currency"/>
                    </div>
                    <small>Período actual</small>
                </div>
            </div>
            <div class="col-md-4">
                <div class="stat-card" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);">
                    <i class="fas fa-list fa-3x mb-3"></i>
                    <div class="stat-label">Registros</div>
                    <div class="stat-value">${ingresos.size()}</div>
                    <small>Total de transacciones</small>
                </div>
            </div>
            <div class="col-md-4">
                <div class="stat-card" style="background: linear-gradient(135deg, #f46b45 0%, #eea849 100%);">
                    <i class="fas fa-chart-line fa-3x mb-3"></i>
                    <div class="stat-label">Promedio</div>
                    <div class="stat-value">
                        <c:choose>
                            <c:when test="${ingresos.size() > 0}">
                                <fmt:formatNumber value="${totalIngresos / ingresos.size()}" type="currency"/>
                            </c:when>
                            <c:otherwise>
                                $0.00
                            </c:otherwise>
                        </c:choose>
                    </div>
                    <small>Por transacción</small>
                </div>
            </div>
        </div>

        <!-- Botones de Acción -->
        <div class="text-center mb-4">
            <button class="btn btn-success btn-lg action-btn" data-bs-toggle="modal" data-bs-target="#nuevoIngresoModal">
                <i class="fas fa-plus me-2"></i>Registrar Nuevo Ingreso
            </button>
            <button class="btn btn-info btn-lg action-btn" onclick="generarReporte()">
                <i class="fas fa-file-pdf me-2"></i>Generar Reporte
            </button>
            <button class="btn btn-secondary btn-lg action-btn" onclick="exportarExcel()">
                <i class="fas fa-file-excel me-2"></i>Exportar Excel
            </button>
        </div>

        <!-- Mensajes -->
        <c:if test="${not empty mensaje}">
            <div class="alert alert-success alert-dismissible fade show">
                <i class="fas fa-check-circle me-2"></i>${mensaje}
                <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
            </div>
        </c:if>
        
        <c:if test="${not empty error}">
            <div class="alert alert-danger alert-dismissible fade show">
                <i class="fas fa-exclamation-circle me-2"></i>${error}
                <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
            </div>
        </c:if>

        <!-- Tabla de Ingresos -->
        <div class="card">
            <div class="card-header" style="background: linear-gradient(135deg, #56ab2f 0%, #a8e063 100%); color: white;">
                <h5 class="mb-0">
                    <i class="fas fa-table me-2"></i>Lista de Ingresos Registrados
                </h5>
            </div>
            <div class="card-body">
                <div class="table-responsive">
                    <table class="table table-hover" id="ingresosTable">
                        <thead style="background: #f8f9fa;">
                            <tr>
                                <th>#</th>
                                <th>Fecha</th>
                                <th>Concepto</th>
                                <th>Categoría</th>
                                <th>Monto</th>
                                <th>Método Pago</th>
                                <th>Acciones</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:choose>
                                <c:when test="${empty ingresos}">
                                    <tr>
                                        <td colspan="7" class="text-center py-5">
                                            <i class="fas fa-inbox fa-3x text-muted mb-3"></i>
                                            <p class="text-muted">No hay ingresos registrados aún.</p>
                                            <button class="btn btn-success" data-bs-toggle="modal" data-bs-target="#nuevoIngresoModal">
                                                <i class="fas fa-plus me-2"></i>Registrar Primer Ingreso
                                            </button>
                                        </td>
                                    </tr>
                                </c:when>
                                <c:otherwise>
                                    <c:forEach var="ingreso" items="${ingresos}" varStatus="status">
                                        <tr>
                                            <td>${status.count}</td>
                                            <td>${ingreso.fecha}</td>
                                            <td>${ingreso.concepto}</td>
                                            <td>
                                                <span class="badge bg-info">${ingreso.categoria}</span>
                                            </td>
                                            <td class="fw-bold text-success">
                                                <fmt:formatNumber value="${ingreso.monto}" type="currency"/>
                                            </td>
                                            <td>${ingreso.metodoPago}</td>
                                            <td>
                                                <button class="btn btn-sm btn-info" onclick="verDetalle(${ingreso.idIngreso})">
                                                    <i class="fas fa-eye"></i>
                                                </button>
                                                <button class="btn btn-sm btn-warning" onclick="editarIngreso(${ingreso.idIngreso})">
                                                    <i class="fas fa-edit"></i>
                                                </button>
                                                <button class="btn btn-sm btn-danger" onclick="eliminarIngreso(${ingreso.idIngreso})">
                                                    <i class="fas fa-trash"></i>
                                                </button>
                                            </td>
                                        </tr>
                                    </c:forEach>
                                </c:otherwise>
                            </c:choose>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
    </div>

    <!-- Modal para Nuevo Ingreso -->
    <div class="modal fade" id="nuevoIngresoModal" tabindex="-1">
        <div class="modal-dialog modal-lg">
            <div class="modal-content">
                <div class="modal-header" style="background: linear-gradient(135deg, #56ab2f 0%, #a8e063 100%); color: white;">
                    <h5 class="modal-title">
                        <i class="fas fa-plus-circle me-2"></i>Registrar Nuevo Ingreso
                    </h5>
                    <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal"></button>
                </div>
                <form action="ingresos-contables" method="post">
                    <input type="hidden" name="action" value="registrarIngreso">
                    <div class="modal-body">
                        <div class="row">
                            <div class="col-md-6 mb-3">
                                <label class="form-label">
                                    <i class="fas fa-calendar me-1"></i>Fecha
                                </label>
                                <input type="date" class="form-control" name="fecha" required>
                            </div>
                            <div class="col-md-6 mb-3">
                                <label class="form-label">
                                    <i class="fas fa-dollar-sign me-1"></i>Monto
                                </label>
                                <input type="number" step="0.01" class="form-control" name="monto" placeholder="0.00" required>
                            </div>
                        </div>
                        <div class="mb-3">
                            <label class="form-label">
                                <i class="fas fa-file-alt me-1"></i>Concepto / Descripción
                            </label>
                            <input type="text" class="form-control" name="concepto" placeholder="Ej: Venta de productos" required>
                        </div>
                        <div class="row">
                            <div class="col-md-6 mb-3">
                                <label class="form-label">
                                    <i class="fas fa-tags me-1"></i>Categoría
                                </label>
                                <select class="form-select" name="categoria" required>
                                    <option value="">Seleccione...</option>
                                    <option value="Ventas">Ventas</option>
                                    <option value="Servicios">Servicios</option>
                                    <option value="Intereses">Intereses</option>
                                    <option value="Dividendos">Dividendos</option>
                                    <option value="Otros">Otros</option>
                                </select>
                            </div>
                            <div class="col-md-6 mb-3">
                                <label class="form-label">
                                    <i class="fas fa-credit-card me-1"></i>Método de Pago
                                </label>
                                <select class="form-select" name="metodoPago">
                                    <option value="Efectivo">Efectivo</option>
                                    <option value="Transferencia">Transferencia</option>
                                    <option value="Tarjeta">Tarjeta</option>
                                    <option value="Cheque">Cheque</option>
                                </select>
                            </div>
                        </div>
                        <div class="mb-3">
                            <label class="form-label">
                                <i class="fas fa-comment me-1"></i>Observaciones
                            </label>
                            <textarea class="form-control" name="observaciones" rows="3" placeholder="Notas adicionales (opcional)"></textarea>
                        </div>
                    </div>
                    <div class="modal-footer">
                        <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Cancelar</button>
                        <button type="submit" class="btn btn-success">
                            <i class="fas fa-save me-2"></i>Guardar Ingreso
                        </button>
                    </div>
                </form>
            </div>
        </div>
    </div>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
    <script>
        function verDetalle(id) {
            alert('Ver detalle del ingreso #' + id);
            // Implementar modal de detalle
        }
        
        function editarIngreso(id) {
            alert('Editar ingreso #' + id);
            // Implementar edición
        }
        
        function eliminarIngreso(id) {
            if(confirm('¿Está seguro de eliminar este ingreso?')) {
                window.location.href = 'ingresos-contables?action=eliminar&id=' + id;
            }
        }
        
        function generarReporte() {
            window.open('ingresos-contables?action=reporte&formato=pdf', '_blank');
        }
        
        function exportarExcel() {
            window.location.href = 'ingresos-contables?action=exportar&formato=excel';
        }
    </script>
</body>
</html>