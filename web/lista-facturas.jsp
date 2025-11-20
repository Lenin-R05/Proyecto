<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.*, java.text.SimpleDateFormat" %>
<%
    List<Map<String, Object>> facturas = (List<Map<String, Object>>) request.getAttribute("facturas");
    SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Lista de Facturas</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
    <style>
        body {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            min-height: 100vh;
            padding: 40px 0;
        }
        
        .container-facturas {
            max-width: 1200px;
            margin: 0 auto;
            background: white;
            border-radius: 20px;
            box-shadow: 0 10px 50px rgba(0,0,0,0.3);
            padding: 40px;
        }
        
        .header-lista {
            text-align: center;
            margin-bottom: 40px;
            padding-bottom: 20px;
            border-bottom: 3px solid #667eea;
        }
        
        .header-lista h1 {
            color: #667eea;
            font-weight: bold;
            margin-bottom: 10px;
        }
        
        .table-facturas {
            margin-top: 30px;
        }
        
        .table-facturas thead {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            color: white;
        }
        
        .table-facturas th {
            padding: 15px;
            font-weight: 600;
            border: none;
        }
        
        .table-facturas td {
            padding: 15px;
            vertical-align: middle;
        }
        
        .table-facturas tbody tr:hover {
            background: #f8f9fa;
            cursor: pointer;
        }
        
        .badge-estado {
            padding: 8px 15px;
            border-radius: 20px;
            font-size: 12px;
            font-weight: 600;
        }
        
        .btn-ver {
            background: #667eea;
            color: white;
            border: none;
            padding: 8px 20px;
            border-radius: 8px;
            font-weight: 600;
            transition: all 0.3s;
        }
        
        .btn-ver:hover {
            background: #5568d3;
            transform: translateY(-2px);
            box-shadow: 0 5px 15px rgba(102, 126, 234, 0.4);
        }
        
        .btn-anular {
            background: #dc3545;
            color: white;
            border: none;
            padding: 8px 20px;
            border-radius: 8px;
            font-weight: 600;
            transition: all 0.3s;
        }
        
        .btn-anular:hover {
            background: #c82333;
            transform: translateY(-2px);
        }
        
        .btn-volver {
            background: #28a745;
            color: white;
            border: none;
            padding: 15px 40px;
            border-radius: 10px;
            font-weight: bold;
            font-size: 16px;
            margin-top: 30px;
        }
        
        .btn-volver:hover {
            background: #218838;
            transform: translateY(-2px);
            box-shadow: 0 5px 20px rgba(40, 167, 69, 0.4);
        }
        
        .empty-state {
            text-align: center;
            padding: 60px 20px;
            color: #6c757d;
        }
        
        .empty-state i {
            font-size: 80px;
            margin-bottom: 20px;
            color: #dee2e6;
        }
        
        .stats-card {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            color: white;
            padding: 20px;
            border-radius: 15px;
            margin-bottom: 30px;
            text-align: center;
        }
        
        .stats-card h3 {
            font-size: 36px;
            font-weight: bold;
            margin: 0;
        }
        
        .stats-card p {
            margin: 5px 0 0 0;
            font-size: 14px;
            opacity: 0.9;
        }
    </style>
</head>
<body>
    <div class="container">
        <div class="container-facturas">
            <div class="header-lista">
                <h1><i class="fas fa-file-invoice"></i> Lista de Facturas</h1>
                <p class="text-muted">Gestión de todas las facturas emitidas</p>
            </div>

            <!-- Estadísticas -->
            <div class="row">
                <div class="col-md-4">
                    <div class="stats-card">
                        <h3><%= facturas != null ? facturas.size() : 0 %></h3>
                        <p>Total Facturas</p>
                    </div>
                </div>
                <div class="col-md-4">
                    <div class="stats-card" style="background: linear-gradient(135deg, #28a745 0%, #20c997 100%);">
                        <h3>
                            <%= facturas != null ? facturas.stream().filter(f -> "COMPLETADO".equals(f.get("estado_pago"))).count() : 0 %>
                        </h3>
                        <p>Pagadas</p>
                    </div>
                </div>
                <div class="col-md-4">
                    <div class="stats-card" style="background: linear-gradient(135deg, #ffc107 0%, #ff9800 100%);">
                        <h3>
                            <%= facturas != null ? facturas.stream().filter(f -> "PENDIENTE".equals(f.get("estado_pago"))).count() : 0 %>
                        </h3>
                        <p>Pendientes</p>
                    </div>
                </div>
            </div>

            <!-- Mensajes -->
            <% if (request.getParameter("success") != null) { %>
                <div class="alert alert-success alert-dismissible fade show" role="alert">
                    <strong>¡Éxito!</strong> La factura ha sido anulada correctamente.
                    <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
                </div>
            <% } %>
            
            <% if (request.getParameter("error") != null) { %>
                <div class="alert alert-danger alert-dismissible fade show" role="alert">
                    <strong>Error</strong> No se pudo anular la factura.
                    <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
                </div>
            <% } %>

            <!-- Tabla de Facturas -->
            <% if (facturas != null && !facturas.isEmpty()) { %>
                <div class="table-responsive">
                    <table class="table table-facturas table-hover">
                        <thead>
                            <tr>
                                <th>N° Factura</th>
                                <th>Fecha</th>
                                <th>Total</th>
                                <th>Método Pago</th>
                                <th>Estado</th>
                                <th class="text-center">Acciones</th>
                            </tr>
                        </thead>
                        <tbody>
                            <% for (Map<String, Object> factura : facturas) { 
                                String estadoPago = (String) factura.get("estado_pago");
                                String badgeClass = "COMPLETADO".equals(estadoPago) ? "bg-success" : 
                                                   "ANULADA".equals(estadoPago) ? "bg-danger" : "bg-warning";
                            %>
                            <tr>
                                <td><strong><%= factura.get("numero_factura") %></strong></td>
                                <td><%= sdf.format(factura.get("fecha_factura")) %></td>
                                <td><strong>$ <%= String.format("%.2f", factura.get("total_factura")) %></strong></td>
                                <td><%= factura.get("metodo_pago") != null ? factura.get("metodo_pago") : "N/A" %></td>
                                <td>
                                    <span class="badge badge-estado <%= badgeClass %>">
                                        <%= estadoPago != null ? estadoPago : "PENDIENTE" %>
                                    </span>
                                </td>
                                <td class="text-center">
                                    <a href="FacturaServlet?idFactura=<%= factura.get("id_factura") %>" 
                                       class="btn btn-ver btn-sm me-2">
                                        <i class="fas fa-eye"></i> Ver
                                    </a>
                                    <% if (!"ANULADA".equals(estadoPago)) { %>
                                        <button onclick="anularFactura(<%= factura.get("id_factura") %>)" 
                                                class="btn btn-anular btn-sm">
                                            <i class="fas fa-ban"></i> Anular
                                        </button>
                                    <% } %>
                                </td>
                            </tr>
                            <% } %>
                        </tbody>
                    </table>
                </div>
            <% } else { %>
                <div class="empty-state">
                    <i class="fas fa-inbox"></i>
                    <h3>No hay facturas registradas</h3>
                    <p>Aún no se han generado facturas en el sistema</p>
                </div>
            <% } %>

            <!-- Botón Volver -->
            <div class="text-center">
                <a href="shop.jsp" class="btn btn-volver">
                    <i class="fas fa-arrow-left"></i> Volver a la Tienda
                </a>
            </div>
        </div>
    </div>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
    <script>
        function anularFactura(idFactura) {
            if (confirm('¿Estás seguro de que deseas anular esta factura?')) {
                const form = document.createElement('form');
                form.method = 'POST';
                form.action = 'ListaFacturasServlet';
                
                const actionInput = document.createElement('input');
                actionInput.type = 'hidden';
                actionInput.name = 'action';
                actionInput.value = 'anular';
                
                const idInput = document.createElement('input');
                idInput.type = 'hidden';
                idInput.name = 'idFactura';
                idInput.value = idFactura;
                
                form.appendChild(actionInput);
                form.appendChild(idInput);
                document.body.appendChild(form);
                form.submit();
            }
        }
    </script>
</body>
</html>