<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Estados Financieros | MICONTA</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
    <link rel="stylesheet" href="assets/css/styles-mejorados.css">
    <script src="https://cdn.jsdelivr.net/npm/chart.js@4.4.0/dist/chart.umd.min.js"></script>
    <style>
        .financial-card {
            background: white;
            border-radius: 15px;
            padding: 2rem;
            margin: 1rem 0;
            box-shadow: 0 4px 6px rgba(0,0,0,0.1);
            transition: all 0.3s ease;
        }
        
        .financial-card:hover {
            transform: translateY(-5px);
            box-shadow: 0 8px 15px rgba(0,0,0,0.2);
        }
        
        .metric-box {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            color: white;
            padding: 1.5rem;
            border-radius: 10px;
            text-align: center;
            margin: 0.5rem 0;
        }
        
        .metric-box.success {
            background: linear-gradient(135deg, #56ab2f 0%, #a8e063 100%);
        }
        
        .metric-box.danger {
            background: linear-gradient(135deg, #eb3349 0%, #f45c43 100%);
        }
        
        .metric-box.warning {
            background: linear-gradient(135deg, #f46b45 0%, #eea849 100%);
        }
        
        .chart-container {
            position: relative;
            height: 400px;
            margin: 2rem 0;
        }
        
        .section-header {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            color: white;
            padding: 1.5rem;
            border-radius: 10px 10px 0 0;
            margin-bottom: 0;
        }
        
        .table-financial {
            margin: 0;
        }
        
        .table-financial thead {
            background: #f8f9fa;
        }
        
        .total-row {
            background: #e9ecef;
            font-weight: bold;
            border-top: 2px solid #dee2e6;
        }
    </style>
</head>
<body>
    <!-- Navbar -->
    <nav class="navbar navbar-expand-lg">
        <div class="container">
            <a class="navbar-brand" href="index.jsp">Zay</a>
            <div class="collapse navbar-collapse">
                <ul class="navbar-nav ms-auto">
                    <li class="nav-item">
                        <a class="nav-link" href="miconta.jsp">
                            <i class="fas fa-arrow-left me-2"></i>Volver a MICONTA
                        </a>
                    </li>
                </ul>
            </div>
        </div>
    </nav>

    <!-- Header -->
    <div class="container-fluid" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); padding: 40px 0; color: white;">
        <div class="container">
            <h1 class="display-4">
                <i class="fas fa-chart-line me-3"></i>Estados Financieros
            </h1>
            <p class="lead">Análisis completo de la situación financiera de la empresa</p>
            <p class="mb-0">
                <i class="fas fa-calendar me-2"></i>
                Período: <strong><fmt:formatDate value="${fechaInicio}" pattern="dd/MM/yyyy"/></strong> al 
                <strong><fmt:formatDate value="${fechaFin}" pattern="dd/MM/yyyy"/></strong>
            </p>
        </div>
    </div>

    <div class="container my-5">
        <!-- Resumen Ejecutivo -->
        <div class="row mb-4">
            <div class="col-md-3">
                <div class="metric-box">
                    <i class="fas fa-wallet fa-2x mb-2"></i>
                    <h6>Total Activos</h6>
                    <h3><fmt:formatNumber value="${totalActivos}" type="currency"/></h3>
                </div>
            </div>
            <div class="col-md-3">
                <div class="metric-box warning">
                    <i class="fas fa-file-invoice-dollar fa-2x mb-2"></i>
                    <h6>Total Pasivos</h6>
                    <h3><fmt:formatNumber value="${totalPasivos}" type="currency"/></h3>
                </div>
            </div>
            <div class="col-md-3">
                <div class="metric-box success">
                    <i class="fas fa-building fa-2x mb-2"></i>
                    <h6>Patrimonio</h6>
                    <h3><fmt:formatNumber value="${patrimonio}" type="currency"/></h3>
                </div>
            </div>
            <div class="col-md-3">
                <div class="metric-box ${utilidadNeta >= 0 ? 'success' : 'danger'}">
                    <i class="fas fa-chart-pie fa-2x mb-2"></i>
                    <h6>Utilidad Neta</h6>
                    <h3><fmt:formatNumber value="${utilidadNeta}" type="currency"/></h3>
                </div>
            </div>
        </div>

        <!-- Tabs de Estados Financieros -->
        <ul class="nav nav-tabs mb-4" id="estadosTab" role="tablist">
            <li class="nav-item" role="presentation">
                <button class="nav-link active" id="balance-tab" data-bs-toggle="tab" data-bs-target="#balance" type="button">
                    <i class="fas fa-balance-scale me-2"></i>Balance General
                </button>
            </li>
            <li class="nav-item" role="presentation">
                <button class="nav-link" id="resultados-tab" data-bs-toggle="tab" data-bs-target="#resultados" type="button">
                    <i class="fas fa-chart-bar me-2"></i>Estado de Resultados
                </button>
            </li>
            <li class="nav-item" role="presentation">
                <button class="nav-link" id="flujo-tab" data-bs-toggle="tab" data-bs-target="#flujo" type="button">
                    <i class="fas fa-exchange-alt me-2"></i>Flujo de Efectivo
                </button>
            </li>
            <li class="nav-item" role="presentation">
                <button class="nav-link" id="graficos-tab" data-bs-toggle="tab" data-bs-target="#graficos" type="button">
                    <i class="fas fa-chart-pie me-2"></i>Gráficos
                </button>
            </li>
        </ul>

        <div class="tab-content" id="estadosTabContent">
            <!-- Balance General -->
            <div class="tab-pane fade show active" id="balance" role="tabpanel">
                <div class="financial-card">
                    <div class="row">
                        <!-- ACTIVOS -->
                        <div class="col-md-6">
                            <h4 class="section-header mb-0">
                                <i class="fas fa-wallet me-2"></i>ACTIVOS
                            </h4>
                            <table class="table table-financial table-hover">
                                <thead>
                                    <tr>
                                        <th>Cuenta</th>
                                        <th class="text-end">Monto</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <tr class="table-secondary">
                                        <td colspan="2"><strong>Activo Corriente</strong></td>
                                    </tr>
                                    <tr>
                                        <td>Efectivo y Equivalentes</td>
                                        <td class="text-end">$25,000.00</td>
                                    </tr>
                                    <tr>
                                        <td>Cuentas por Cobrar</td>
                                        <td class="text-end">$35,000.00</td>
                                    </tr>
                                    <tr>
                                        <td>Inventarios</td>
                                        <td class="text-end">$40,000.00</td>
                                    </tr>
                                    <tr class="total-row">
                                        <td>Total Activo Corriente</td>
                                        <td class="text-end">$100,000.00</td>
                                    </tr>
                                    <tr class="table-secondary">
                                        <td colspan="2"><strong>Activo No Corriente</strong></td>
                                    </tr>
                                    <tr>
                                        <td>Propiedad, Planta y Equipo</td>
                                        <td class="text-end">$45,000.00</td>
                                    </tr>
                                    <tr>
                                        <td>Depreciación Acumulada</td>
                                        <td class="text-end">($10,000.00)</td>
                                    </tr>
                                    <tr>
                                        <td>Activos Intangibles</td>
                                        <td class="text-end">$15,000.00</td>
                                    </tr>
                                    <tr class="total-row">
                                        <td>Total Activo No Corriente</td>
                                        <td class="text-end">$50,000.00</td>
                                    </tr>
                                    <tr class="total-row bg-primary text-white">
                                        <td><strong>TOTAL ACTIVOS</strong></td>
                                        <td class="text-end"><strong>$150,000.00</strong></td>
                                    </tr>
                                </tbody>
                            </table>
                        </div>

                        <!-- PASIVOS Y PATRIMONIO -->
                        <div class="col-md-6">
                            <h4 class="section-header mb-0">
                                <i class="fas fa-file-invoice me-2"></i>PASIVOS Y PATRIMONIO
                            </h4>
                            <table class="table table-financial table-hover">
                                <thead>
                                    <tr>
                                        <th>Cuenta</th>
                                        <th class="text-end">Monto</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <tr class="table-secondary">
                                        <td colspan="2"><strong>Pasivo Corriente</strong></td>
                                    </tr>
                                    <tr>
                                        <td>Cuentas por Pagar</td>
                                        <td class="text-end">$20,000.00</td>
                                    </tr>
                                    <tr>
                                        <td>Préstamos a Corto Plazo</td>
                                        <td class="text-end">$15,000.00</td>
                                    </tr>
                                    <tr>
                                        <td>Impuestos por Pagar</td>
                                        <td class="text-end">$5,000.00</td>
                                    </tr>
                                    <tr class="total-row">
                                        <td>Total Pasivo Corriente</td>
                                        <td class="text-end">$40,000.00</td>
                                    </tr>
                                    <tr class="table-secondary">
                                        <td colspan="2"><strong>Pasivo No Corriente</strong></td>
                                    </tr>
                                    <tr>
                                        <td>Préstamos a Largo Plazo</td>
                                        <td class="text-end">$30,000.00</td>
                                    </tr>
                                    <tr>
                                        <td>Obligaciones Financieras</td>
                                        <td class="text-end">$5,000.00</td>
                                    </tr>
                                    <tr class="total-row">
                                        <td>Total Pasivo No Corriente</td>
                                        <td class="text-end">$35,000.00</td>
                                    </tr>
                                    <tr class="total-row bg-warning">
                                        <td><strong>TOTAL PASIVOS</strong></td>
                                        <td class="text-end"><strong>$75,000.00</strong></td>
                                    </tr>
                                    <tr class="table-secondary">
                                        <td colspan="2"><strong>Patrimonio</strong></td>
                                    </tr>
                                    <tr>
                                        <td>Capital Social</td>
                                        <td class="text-end">$50,000.00</td>
                                    </tr>
                                    <tr>
                                        <td>Utilidades Retenidas</td>
                                        <td class="text-end">$25,000.00</td>
                                    </tr>
                                    <tr class="total-row bg-success text-white">
                                        <td><strong>TOTAL PATRIMONIO</strong></td>
                                        <td class="text-end"><strong>$75,000.00</strong></td>
                                    </tr>
                                    <tr class="total-row bg-primary text-white">
                                        <td><strong>TOTAL PASIVO + PATRIMONIO</strong></td>
                                        <td class="text-end"><strong>$150,000.00</strong></td>
                                    </tr>
                                </tbody>
                            </table>
                        </div>
                    </div>

                    <!-- Ecuación Contable -->
                    <div class="alert alert-info mt-4 text-center">
                        <h5><i class="fas fa-equals me-2"></i>Verificación de Ecuación Contable</h5>
                        <div class="display-6">
                            <span class="text-primary">$150,000</span> 
                            <i class="fas fa-equals mx-3"></i>
                            <span class="text-warning">$75,000</span>
                            <i class="fas fa-plus mx-3"></i>
                            <span class="text-success">$75,000</span>
                        </div>
                        <p class="mb-0 mt-2">ACTIVO = PASIVO + PATRIMONIO ✓</p>
                    </div>
                </div>
            </div>

            <!-- Estado de Resultados -->
            <div class="tab-pane fade" id="resultados" role="tabpanel">
                <div class="financial-card">
                    <h4 class="section-header">
                        <i class="fas fa-chart-bar me-2"></i>ESTADO DE RESULTADOS
                    </h4>
                    <table class="table table-financial table-hover">
                        <thead>
                            <tr>
                                <th>Concepto</th>
                                <th class="text-end">Monto</th>
                                <th class="text-end">%</th>
                            </tr>
                        </thead>
                        <tbody>
                            <tr>
                                <td><strong>Ventas Netas</strong></td>
                                <td class="text-end">$120,000.00</td>
                                <td class="text-end">100.00%</td>
                            </tr>
                            <tr>
                                <td>(-) Costo de Ventas</td>
                                <td class="text-end">$50,000.00</td>
                                <td class="text-end">41.67%</td>
                            </tr>
                            <tr class="total-row bg-light">
                                <td><strong>Utilidad Bruta</strong></td>
                                <td class="text-end"><strong>$70,000.00</strong></td>
                                <td class="text-end"><strong>58.33%</strong></td>
                            </tr>
                            <tr class="table-secondary">
                                <td colspan="3"><strong>Gastos Operativos</strong></td>
                            </tr>
                            <tr>
                                <td>Gastos de Administración</td>
                                <td class="text-end">$20,000.00</td>
                                <td class="text-end">16.67%</td>
                            </tr>
                            <tr>
                                <td>Gastos de Ventas</td>
                                <td class="text-end">$15,000.00</td>
                                <td class="text-end">12.50%</td>
                            </tr>
                            <tr class="total-row">
                                <td>Total Gastos Operativos</td>
                                <td class="text-end">$35,000.00</td>
                                <td class="text-end">29.17%</td>
                            </tr>
                            <tr class="total-row bg-light">
                                <td><strong>Utilidad Operativa</strong></td>
                                <td class="text-end"><strong>$35,000.00</strong></td>
                                <td class="text-end"><strong>29.17%</strong></td>
                            </tr>
                            <tr>
                                <td>Ingresos Financieros</td>
                                <td class="text-end">$2,000.00</td>
                                <td class="text-end">1.67%</td>
                            </tr>
                            <tr>
                                <td>(-) Gastos Financieros</td>
                                <td class="text-end">$3,000.00</td>
                                <td class="text-end">2.50%</td>
                            </tr>
                            <tr class="total-row bg-light">
                                <td><strong>Utilidad antes de Impuestos</strong></td>
                                <td class="text-end"><strong>$34,000.00</strong></td>
                                <td class="text-end"><strong>28.33%</strong></td>
                            </tr>
                            <tr>
                                <td>(-) Impuestos (15%)</td>
                                <td class="text-end">$5,100.00</td>
                                <td class="text-end">4.25%</td>
                            </tr>
                            <tr class="total-row bg-success text-white">
                                <td><strong>UTILIDAD NETA</strong></td>
                                <td class="text-end"><strong>$28,900.00</strong></td>
                                <td class="text-end"><strong>24.08%</strong></td>
                            </tr>
                        </tbody>
                    </table>
                </div>
            </div>

            <!-- Flujo de Efectivo -->
            <div class="tab-pane fade" id="flujo" role="tabpanel">
                <div class="financial-card">
                    <h4 class="section-header">
                        <i class="fas fa-exchange-alt me-2"></i>ESTADO DE FLUJO DE EFECTIVO
                    </h4>
                    <table class="table table-financial table-hover">
                        <tbody>
                            <tr class="table-secondary">
                                <td colspan="2"><strong>Actividades de Operación</strong></td>
                            </tr>
                            <tr>
                                <td>Cobros de Clientes</td>
                                <td class="text-end">$115,000.00</td>
                            </tr>
                            <tr>
                                <td>Pagos a Proveedores</td>
                                <td class="text-end">($45,000.00)</td>
                            </tr>
                            <tr>
                                <td>Pagos de Gastos Operativos</td>
                                <td class="text-end">($30,000.00)</td>
                            </tr>
                            <tr class="total-row">
                                <td><strong>Flujo Neto de Operación</strong></td>
                                <td class="text-end"><strong>$40,000.00</strong></td>
                            </tr>
                            <tr class="table-secondary">
                                <td colspan="2"><strong>Actividades de Inversión</strong></td>
                            </tr>
                            <tr>
                                <td>Compra de Equipos</td>
                                <td class="text-end">($15,000.00)</td>
                            </tr>
                            <tr>
                                <td>Venta de Activos</td>
                                <td class="text-end">$5,000.00</td>
                            </tr>
                            <tr class="total-row">
                                <td><strong>Flujo Neto de Inversión</strong></td>
                                <td class="text-end"><strong>($10,000.00)</strong></td>
                            </tr>
                            <tr class="table-secondary">
                                <td colspan="2"><strong>Actividades de Financiamiento</strong></td>
                            </tr>
                            <tr>
                                <td>Préstamos Recibidos</td>
                                <td class="text-end">$20,000.00</td>
                            </tr>
                            <tr>
                                <td>Pago de Préstamos</td>
                                <td class="text-end">($15,000.00)</td>
                            </tr>
                            <tr class="total-row">
                                <td><strong>Flujo Neto de Financiamiento</strong></td>
                                <td class="text-end"><strong>$5,000.00</strong></td>
                            </tr>
                            <tr class="total-row bg-primary text-white">
                                <td><strong>AUMENTO NETO EN EFECTIVO</strong></td>
                                <td class="text-end"><strong>$35,000.00</strong></td>
                            </tr>
                            <tr>
                                <td>Efectivo al Inicio del Período</td>
                                <td class="text-end">$10,000.00</td>
                            </tr>
                            <tr class="total-row bg-success text-white">
                                <td><strong>EFECTIVO AL FINAL DEL PERÍODO</strong></td>
                                <td class="text-end"><strong>$45,000.00</strong></td>
                            </tr>
                        </tbody>
                    </table>
                </div>
            </div>

            <!-- Gráficos -->
            <div class="tab-pane fade" id="graficos" role="tabpanel">
                <div class="row">
                    <div class="col-md-6">
                        <div class="financial-card">
                            <h5><i class="fas fa-chart-pie me-2"></i>Composición de Activos</h5>
                            <div class="chart-container">
                                <canvas id="activosChart"></canvas>
                            </div>
                        </div>
                    </div>
                    <div class="col-md-6">
                        <div class="financial-card">
                            <h5><i class="fas fa-chart-bar me-2"></i>Ingresos vs Gastos</h5>
                            <div class="chart-container">
                                <canvas id="ingresosGastosChart"></canvas>
                            </div>
                        </div>
                    </div>
                </div>

                <div class="row mt-4">
                    <div class="col-12">
                        <div class="financial-card">
                            <h5><i class="fas fa-chart-line me-2"></i>Evolución Mensual</h5>
                            <div class="chart-container" style="height: 300px;">
                                <canvas id="evolucionChart"></canvas>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </div>

        <!-- Botones de Acción -->
        <div class="text-center mt-4">
            <button class="btn btn-primary btn-lg me-2" onclick="window.print()">
                <i class="fas fa-print me-2"></i>Imprimir
            </button>
            <button class="btn btn-success btn-lg me-2" onclick="exportarPDF()">
                <i class="fas fa-file-pdf me-2"></i>Exportar PDF
            </button>
            <button class="btn btn-info btn-lg" onclick="exportarExcel()">
                <i class="fas fa-file-excel me-2"></i>Exportar Excel
            </button>
        </div>
    </div>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
    <script>
        // Gráfico de Activos
        const activosCtx = document.getElementById('activosChart').getContext('2d');
        new Chart(activosCtx, {
            type: 'doughnut',
            data: {
                labels: ['Efectivo', 'Cuentas por Cobrar', 'Inventarios', 'Propiedad y Equipo', 'Activos Intangibles'],
                datasets: [{
                    data: [25000, 35000, 40000, 35000, 15000],
                    backgroundColor: [
                        '#667eea',
                        '#764ba2',
                        '#56ab2f',
                        '#f46b45',
                        '#3498db'
                    ]
                }]
            },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                plugins: {
                    legend: {
                        position: 'bottom'
                    }
                }
            }
        });

        // Gráfico Ingresos vs Gastos
        const ingresosGastosCtx = document.getElementById('ingresosGastosChart').getContext('2d');
        new Chart(ingresosGastosCtx, {
            type: 'bar',
            data: {
                labels: ['Ventas', 'Costo Ventas', 'Gastos Admin', 'Gastos Ventas', 'Utilidad Neta'],
                datasets: [{
                    label: 'Monto ($)',
                    data: [120000, 50000, 20000, 15000, 28900],
                    backgroundColor: [
                        '#56ab2f',
                        '#eb3349',
                        '#f46b45',
                        '#f39c12',
                        '#667eea'
                    ]
                }]
            },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                plugins: {
                    legend: {
                        display: false
                    }
                },
                scales: {
                    y: {
                        beginAtZero: true
                    }
                }
            }
        });

        // Gráfico de Evolución
        const evolucionCtx = document.getElementById('evolucionChart').getContext('2d');
        new Chart(evolucionCtx, {
            type: 'line',
            data: {
                labels: ['Ene', 'Feb', 'Mar', 'Abr', 'May', 'Jun', 'Jul', 'Ago', 'Sep', 'Oct', 'Nov', 'Dic'],
                datasets: [{
                    label: 'Ingresos',
                    data: [8000, 9500, 11000, 10500, 12000, 11500, 13000, 12500, 14000, 13500, 15000, 10000],
                    borderColor: '#56ab2f',
                    backgroundColor: 'rgba(86, 171, 47, 0.1)',
                    tension: 0.4
                }, {
                    label: 'Gastos',
                    data: [6000, 6500, 7000, 7200, 7500, 7800, 8000, 8200, 8500, 8700, 9000, 7100],
                    borderColor: '#eb3349',
                    backgroundColor: 'rgba(235, 51, 73, 0.1)',
                    tension: 0.4
                }]
            },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                plugins: {
                    legend: {
                        position: 'top'
                    }
                },
                scales: {
                    y: {
                        beginAtZero: true
                    }
                }
            }
        });

        function exportarPDF() {
            alert('Funcionalidad de exportar PDF en desarrollo');
        }

        function exportarExcel() {
            alert('Funcionalidad de exportar Excel en desarrollo');
        }
    </script>
</body>
</html>
