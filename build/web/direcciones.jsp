<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.*" %>
<%
    List<Map<String, Object>> direcciones = (List<Map<String, Object>>) request.getAttribute("direcciones");
    List<Map<String, Object>> ciudades = (List<Map<String, Object>>) request.getAttribute("ciudades");
    String mensajeExito = (String) request.getAttribute("mensajeExito");
    String error = request.getParameter("error");
    
    // ✅ CAMBIO CRÍTICO: De Integer a Long
    Long idDireccionSeleccionada = (Long) session.getAttribute("idDireccionSeleccionada");
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Dirección de Envío</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
    <style>
        body {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            min-height: 100vh;
            padding: 40px 0;
        }
        
        .container-direccion {
            max-width: 900px;
            margin: 0 auto;
            background: white;
            border-radius: 20px;
            box-shadow: 0 10px 50px rgba(0,0,0,0.3);
            padding: 40px;
        }
        
        .header-direccion {
            text-align: center;
            margin-bottom: 40px;
            padding-bottom: 20px;
            border-bottom: 3px solid #667eea;
        }
        
        .header-direccion h1 {
            color: #667eea;
            font-weight: bold;
        }
        
        .direccion-card {
            border: 2px solid #e9ecef;
            border-radius: 15px;
            padding: 20px;
            margin-bottom: 20px;
            transition: all 0.3s;
            position: relative;
        }
        
        .direccion-card:hover {
            border-color: #667eea;
            transform: translateY(-3px);
            box-shadow: 0 5px 20px rgba(102, 126, 234, 0.3);
        }
        
        .direccion-card.seleccionada {
            border-color: #667eea;
            background: linear-gradient(135deg, #f0f3ff 0%, #faf5ff 100%);
            border-width: 3px;
        }
        
        .direccion-card .badge-seleccionada {
            position: absolute;
            top: 10px;
            right: 10px;
            background: #28a745;
            color: white;
            padding: 5px 15px;
            border-radius: 20px;
            font-size: 12px;
            font-weight: bold;
        }
        
        .btn-eliminar {
            position: absolute;
            top: 10px;
            right: 10px;
            background: #dc3545;
            color: white;
            border: none;
            border-radius: 50%;
            width: 30px;
            height: 30px;
            display: flex;
            align-items: center;
            justify-content: center;
            cursor: pointer;
            transition: all 0.3s;
        }
        
        .btn-eliminar:hover {
            background: #c82333;
            transform: scale(1.1);
        }
        
        .nueva-direccion-form {
            background: #f8f9fa;
            padding: 30px;
            border-radius: 15px;
            margin-top: 30px;
            display: none;
        }
        
        .nueva-direccion-form.show {
            display: block;
            animation: slideDown 0.3s ease-out;
        }
        
        @keyframes slideDown {
            from {
                opacity: 0;
                transform: translateY(-20px);
            }
            to {
                opacity: 1;
                transform: translateY(0);
            }
        }
        
        .btn-nueva {
            background: #28a745;
            color: white;
            border: none;
            padding: 15px 30px;
            border-radius: 10px;
            font-weight: bold;
            width: 100%;
            margin-bottom: 20px;
            transition: all 0.3s;
        }
        
        .btn-nueva:hover {
            background: #218838;
            transform: translateY(-2px);
            box-shadow: 0 5px 20px rgba(40, 167, 69, 0.4);
        }
        
        .btn-continuar {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            color: white;
            border: none;
            padding: 15px 40px;
            border-radius: 10px;
            font-weight: bold;
            font-size: 18px;
            width: 100%;
            margin-top: 30px;
            transition: all 0.3s;
        }
        
        .btn-continuar:hover {
            transform: translateY(-2px);
            box-shadow: 0 5px 20px rgba(102, 126, 234, 0.4);
        }
        
        .btn-continuar:disabled {
            background: #ccc;
            cursor: not-allowed;
        }
        
        .alert-info {
            background: #d1ecf1;
            border-color: #bee5eb;
            color: #0c5460;
            border-radius: 10px;
            padding: 20px;
            margin-bottom: 30px;
        }
        
        .form-control:focus, .form-select:focus {
            border-color: #667eea;
            box-shadow: 0 0 0 0.2rem rgba(102, 126, 234, 0.25);
        }
        
        .direccion-info {
            cursor: pointer;
        }
        
        .direccion-info i {
            color: #667eea;
            margin-right: 10px;
        }
        
        .mensaje-guardado {
            animation: fadeIn 0.5s ease-in;
        }
        
        @keyframes fadeIn {
            from { opacity: 0; transform: translateY(-10px); }
            to { opacity: 1; transform: translateY(0); }
        }
    </style>
</head>
<body>
    <div class="container">
        <div class="container-direccion">
            <div class="header-direccion">
                <h1>📍 Dirección de Envío</h1>
                <p class="text-muted">Selecciona o agrega una dirección de entrega</p>
            </div>

            <!-- Mensaje de éxito -->
            <% if (mensajeExito != null) { %>
                <div class="alert alert-success alert-dismissible fade show mensaje-guardado" role="alert">
                    <i class="fas fa-check-circle"></i> <strong><%= mensajeExito %></strong>
                    <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
                </div>
            <% } %>

            <!-- Mensaje de error -->
            <% if (error != null) { %>
                <div class="alert alert-danger alert-dismissible fade show" role="alert">
                    <i class="fas fa-exclamation-triangle"></i>
                    <% if ("direccion_vacia".equals(error)) { %>
                        <strong>Error:</strong> Debes completar la dirección.
                    <% } else if ("no_seleccionada".equals(error)) { %>
                        <strong>Error:</strong> Debes seleccionar una dirección.
                    <% } else { %>
                        <strong>Error:</strong> No se pudo guardar la dirección.
                    <% } %>
                    <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
                </div>
            <% } %>

            <!-- Mensaje si no hay direcciones -->
            <% if (direcciones == null || direcciones.isEmpty()) { %>
                <div class="alert alert-info">
                    <i class="fas fa-info-circle"></i>
                    <strong>No tienes direcciones guardadas.</strong> Crea una nueva para continuar.
                </div>
            <% } else { %>
                <!-- Direcciones guardadas -->
                <h5 class="mb-3"><i class="fas fa-map-marked-alt"></i> Mis direcciones guardadas</h5>
                <% 
                    for (Map<String, Object> dir : direcciones) { 
                        boolean esSeleccionada = idDireccionSeleccionada != null && 
                                                 idDireccionSeleccionada.equals(dir.get("id_direccion"));
                %>
                    <div class="direccion-card <%= esSeleccionada ? "seleccionada" : "" %>" 
                         onclick="seleccionarDireccion(<%= dir.get("id_direccion") %>)"
                         id="card_<%= dir.get("id_direccion") %>">
                        
                        <% if (esSeleccionada) { %>
                            <span class="badge-seleccionada">✓ Seleccionada</span>
                        <% } %>
                        
                        <button type="button" class="btn-eliminar" 
                                onclick="event.stopPropagation(); eliminarDireccion(<%= dir.get("id_direccion") %>)"
                                title="Eliminar dirección">
                            <i class="fas fa-times"></i>
                        </button>
                        
                        <div class="direccion-info">
                            <div class="form-check">
                                <input class="form-check-input" type="radio" name="direccionRadio" 
                                       id="dir_<%= dir.get("id_direccion") %>" 
                                       value="<%= dir.get("id_direccion") %>"
                                       <%= esSeleccionada ? "checked" : "" %>>
                                <label class="form-check-label w-100" for="dir_<%= dir.get("id_direccion") %>">
                                    <div class="mb-2">
                                        <i class="fas fa-map-marker-alt"></i>
                                        <strong><%= dir.get("direccion") %></strong>
                                    </div>
                                    <div class="text-muted small">
                                        <i class="fas fa-city"></i>
                                        <%= dir.get("ciudad") != null ? dir.get("ciudad") : "N/A" %>, 
                                        <%= dir.get("pais") != null ? dir.get("pais") : "N/A" %>
                                        <% if (dir.get("codigo_postal") != null) { %>
                                            - CP: <%= dir.get("codigo_postal") %>
                                        <% } %>
                                    </div>
                                    <% if (dir.get("referencia") != null && !dir.get("referencia").toString().isEmpty()) { %>
                                        <div class="text-muted small mt-1">
                                            <i class="fas fa-info-circle"></i>
                                            <em><%= dir.get("referencia") %></em>
                                        </div>
                                    <% } %>
                                </label>
                            </div>
                        </div>
                    </div>
                <% } %>
            <% } %>

            <!-- Botón para nueva dirección -->
            <button type="button" class="btn btn-nueva" onclick="toggleFormNueva()">
                <i class="fas fa-plus-circle"></i> Nueva Dirección
            </button>

            <!-- Formulario nueva dirección -->
            <div class="nueva-direccion-form" id="formNueva">
                <h5 class="mb-3" style="color: #667eea;">
                    <i class="fas fa-edit"></i> Agregar Nueva Dirección
                </h5>
                <form action="DireccionServlet" method="POST" onsubmit="return validarFormulario()">
                    <input type="hidden" name="action" value="guardar">
                    
                    <div class="mb-3">
                        <label for="direccion" class="form-label">
                            <i class="fas fa-home"></i> Dirección Completa *
                        </label>
                        <input type="text" class="form-control" id="direccion" name="direccion" 
                               placeholder="Ej: Av. Principal 123, Edificio Torre Azul, Apto 5-B" 
                               required maxlength="200">
                        <small class="text-muted">Incluye calle, número, edificio y departamento</small>
                    </div>

                    <div class="row">
                        <div class="col-md-6 mb-3">
                            <label for="idCiudad" class="form-label">
                                <i class="fas fa-city"></i> Ciudad *
                            </label>
                            <select class="form-select" id="idCiudad" name="idCiudad" required>
                                <option value="">Selecciona una ciudad</option>
                                <% if (ciudades != null) {
                                    for (Map<String, Object> ciudad : ciudades) { %>
                                        <option value="<%= ciudad.get("id_ciudad") %>">
                                            <%= ciudad.get("nombre") %> 
                                            <% if (ciudad.get("pais") != null) { %>
                                                - <%= ciudad.get("pais") %>
                                            <% } %>
                                        </option>
                                <% }
                                } else { %>
                                    <option value="1">Ibarra - Ecuador</option>
                                <% } %>
                            </select>
                        </div>
                        
                        <div class="col-md-6 mb-3">
                            <label for="codigoPostal" class="form-label">
                                <i class="fas fa-mail-bulk"></i> Código Postal
                            </label>
                            <input type="text" class="form-control" id="codigoPostal" name="codigoPostal" 
                                   placeholder="Ej: 100150" maxlength="10">
                        </div>
                    </div>

                    <div class="mb-3">
                        <label for="referencia" class="form-label">
                            <i class="fas fa-comment-dots"></i> Referencia / Punto de Referencia
                        </label>
                        <textarea class="form-control" id="referencia" name="referencia" rows="3" 
                                  placeholder="Ej: Casa de color azul, frente al parque central. Portón negro."
                                  maxlength="300"></textarea>
                        <small class="text-muted">Ayuda al repartidor a encontrar tu dirección más fácilmente</small>
                    </div>

                    <div class="d-flex gap-2">
                        <button type="submit" class="btn btn-primary flex-fill" style="padding: 12px;">
                            <i class="fas fa-save"></i> Guardar Dirección
                        </button>
                        <button type="button" class="btn btn-secondary" onclick="toggleFormNueva()" style="padding: 12px;">
                            <i class="fas fa-times"></i> Cancelar
                        </button>
                    </div>
                </form>
            </div>

            <!-- Botón continuar (solo si hay direcciones) -->
            <% if (direcciones != null && !direcciones.isEmpty()) { %>
                <form action="DireccionServlet" method="POST" id="formContinuar">
                    <input type="hidden" name="action" value="seleccionar">
                    <input type="hidden" name="idDireccion" id="idDireccionSeleccionada" 
                           value="<%= idDireccionSeleccionada != null ? idDireccionSeleccionada : "" %>">
                    
                    <button type="submit" class="btn btn-primary btn-continuar" id="btnContinuar"
                            <%= idDireccionSeleccionada == null ? "disabled" : "" %>>
                        <i class="fas fa-arrow-right"></i> Continuar con la Compra
                    </button>
                </form>
            <% } %>

            <!-- Botón volver -->
            <div class="text-center mt-3">
                <a href="CarritoServlet?accion=ver" class="btn btn-link">
                    <i class="fas fa-arrow-left"></i> Volver al Carrito
                </a>
            </div>
        </div>
    </div>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
    <script>
        function toggleFormNueva() {
            const form = document.getElementById('formNueva');
            form.classList.toggle('show');
            
            if (form.classList.contains('show')) {
                form.scrollIntoView({ behavior: 'smooth', block: 'nearest' });
            }
        }

        function seleccionarDireccion(idDireccion) {
            document.querySelectorAll('.direccion-card').forEach(card => {
                card.classList.remove('seleccionada');
                const badge = card.querySelector('.badge-seleccionada');
                if (badge) badge.remove();
            });
            
            const cardSeleccionada = document.getElementById('card_' + idDireccion);
            cardSeleccionada.classList.add('seleccionada');
            
            if (!cardSeleccionada.querySelector('.badge-seleccionada')) {
                const badge = document.createElement('span');
                badge.className = 'badge-seleccionada';
                badge.textContent = '✓ Seleccionada';
                cardSeleccionada.insertBefore(badge, cardSeleccionada.firstChild);
            }
            
            document.getElementById('dir_' + idDireccion).checked = true;
            document.getElementById('idDireccionSeleccionada').value = idDireccion;
            document.getElementById('btnContinuar').disabled = false;
        }

        function eliminarDireccion(idDireccion) {
            if (confirm('¿Estás seguro de que deseas eliminar esta dirección?')) {
                const form = document.createElement('form');
                form.method = 'POST';
                form.action = 'DireccionServlet';
                
                const actionInput = document.createElement('input');
                actionInput.type = 'hidden';
                actionInput.name = 'action';
                actionInput.value = 'eliminar';
                
                const idInput = document.createElement('input');
                idInput.type = 'hidden';
                idInput.name = 'idDireccion';
                idInput.value = idDireccion;
                
                form.appendChild(actionInput);
                form.appendChild(idInput);
                document.body.appendChild(form);
                form.submit();
            }
        }

        function validarFormulario() {
            const direccion = document.getElementById('direccion').value.trim();
            const ciudad = document.getElementById('idCiudad').value;
            
            if (direccion === '') {
                alert('Por favor ingresa la dirección completa');
                return false;
            }
            
            if (ciudad === '') {
                alert('Por favor selecciona una ciudad');
                return false;
            }
            
            return true;
        }

        setTimeout(function() {
            const alerts = document.querySelectorAll('.alert');
            alerts.forEach(alert => {
                const bsAlert = new bootstrap.Alert(alert);
                bsAlert.close();
            });
        }, 5000);
    </script>
</body>
</html>