<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%
  if (session == null || session.getAttribute("usuarioCorreo") == null) {
      response.sendRedirect(request.getContextPath() + "/login.jsp");
      return;
  }
  
  String usuarioTipo = (String) session.getAttribute("usuarioTipo");
  if (!"empleado".equals(usuarioTipo)) {
      response.sendRedirect(request.getContextPath() + "/index");
      return;
  }
%>
<c:set var="cp" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Calculadora Contable - MI CONTA</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
    <style>
        body {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            min-height: 100vh;
            padding: 20px;
            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
        }
        .header-section {
            text-align: center;
            margin-bottom: 30px;
        }
        .header-section h1 {
            color: white;
            font-size: 2.5rem;
            font-weight: bold;
            text-shadow: 0 2px 10px rgba(0,0,0,0.3);
        }
        .main-card {
            background: white;
            border-radius: 20px;
            box-shadow: 0 10px 40px rgba(0,0,0,0.2);
            padding: 30px;
            max-width: 900px;
            margin: 0 auto;
        }
        .calculator-section {
            margin-bottom: 30px;
        }
        .calculator-section h4 {
            color: #334155;
            border-left: 5px solid #22c55e;
            padding-left: 15px;
            margin-bottom: 20px;
        }
        .form-group {
            margin-bottom: 15px;
        }
        .form-label {
            font-weight: 600;
            color: #475569;
        }
        .form-control {
            border-radius: 10px;
            border: 2px solid #e5e7eb;
            padding: 12px;
        }
        .form-control:focus {
            border-color: #22c55e;
            box-shadow: 0 0 0 0.2rem rgba(34, 197, 94, 0.25);
        }
        .btn-calculate {
            background: linear-gradient(135deg, #22c55e 0%, #16a34a 100%);
            color: white;
            border: none;
            padding: 12px 30px;
            border-radius: 10px;
            font-weight: 600;
            width: 100%;
            transition: all 0.3s ease;
        }
        .btn-calculate:hover {
            transform: translateY(-2px);
            box-shadow: 0 5px 15px rgba(34, 197, 94, 0.3);
        }
        .result-box {
            background: linear-gradient(135deg, #f0fdf4 0%, #dcfce7 100%);
            border: 2px solid #22c55e;
            border-radius: 15px;
            padding: 20px;
            margin-top: 20px;
            text-align: center;
        }
        .result-box h5 {
            color: #15803d;
            font-weight: bold;
            margin: 0;
        }
        .result-box .result-value {
            font-size: 2rem;
            color: #16a34a;
            font-weight: bold;
            margin-top: 10px;
        }
        .btn-back {
            background: linear-gradient(135deg, #64748b 0%, #475569 100%);
            color: white;
            border: none;
            padding: 10px 25px;
            border-radius: 10px;
            font-weight: 600;
            text-decoration: none;
            display: inline-block;
        }
        .btn-back:hover {
            color: white;
            transform: translateY(-2px);
        }
        .formula-hint {
            font-size: 0.85rem;
            color: #64748b;
            font-style: italic;
            margin-top: 5px;
        }
    </style>
</head>
<body>
    <div class="header-section">
        <h1><i class="fas fa-calculator me-3"></i>Calculadora Contable</h1>
        <p style="color: rgba(255,255,255,0.9);">Herramientas de cálculo financiero</p>
    </div>

    <div class="main-card">
        <div class="d-flex justify-content-between align-items-center mb-4">
            <h3><i class="fas fa-chart-line me-2"></i>Ratios Financieros</h3>
            <a href="${cp}/miconta.jsp" class="btn btn-back">
                <i class="fas fa-arrow-left me-2"></i>Volver
            </a>
        </div>

        <!-- RATIO DE LIQUIDEZ -->
        <div class="calculator-section">
            <h4><i class="fas fa-tint me-2"></i>Ratio de Liquidez Corriente</h4>
            <div class="row">
                <div class="col-md-6">
                    <div class="form-group">
                        <label class="form-label">Activo Corriente ($)</label>
                        <input type="number" class="form-control" id="activoCorriente" step="0.01" placeholder="0.00">
                    </div>
                </div>
                <div class="col-md-6">
                    <div class="form-group">
                        <label class="form-label">Pasivo Corriente ($)</label>
                        <input type="number" class="form-control" id="pasivoCorriente" step="0.01" placeholder="0.00">
                    </div>
                </div>
            </div>
            <button class="btn btn-calculate" onclick="calcularLiquidez()">
                <i class="fas fa-calculator me-2"></i>Calcular Liquidez
            </button>
            <p class="formula-hint">Fórmula: Activo Corriente ÷ Pasivo Corriente</p>
            <div id="resultadoLiquidez" class="result-box" style="display: none;">
                <h5>Ratio de Liquidez</h5>
                <div class="result-value" id="valorLiquidez">0.00</div>
                <p class="mb-0 mt-2"><small id="interpretacionLiquidez"></small></p>
            </div>
        </div>

        <hr class="my-4">

        <!-- MARGEN DE UTILIDAD -->
        <div class="calculator-section">
            <h4><i class="fas fa-percentage me-2"></i>Margen de Utilidad Neta</h4>
            <div class="row">
                <div class="col-md-6">
                    <div class="form-group">
                        <label class="form-label">Utilidad Neta ($)</label>
                        <input type="number" class="form-control" id="utilidadNeta" step="0.01" placeholder="0.00">
                    </div>
                </div>
                <div class="col-md-6">
                    <div class="form-group">
                        <label class="form-label">Ventas Totales ($)</label>
                        <input type="number" class="form-control" id="ventasTotales" step="0.01" placeholder="0.00">
                    </div>
                </div>
            </div>
            <button class="btn btn-calculate" onclick="calcularMargen()">
                <i class="fas fa-calculator me-2"></i>Calcular Margen
            </button>
            <p class="formula-hint">Fórmula: (Utilidad Neta ÷ Ventas Totales) × 100</p>
            <div id="resultadoMargen" class="result-box" style="display: none;">
                <h5>Margen de Utilidad</h5>
                <div class="result-value" id="valorMargen">0.00%</div>
                <p class="mb-0 mt-2"><small id="interpretacionMargen"></small></p>
            </div>
        </div>

        <hr class="my-4">

        <!-- ROE -->
        <div class="calculator-section">
            <h4><i class="fas fa-chart-bar me-2"></i>Rentabilidad sobre Patrimonio (ROE)</h4>
            <div class="row">
                <div class="col-md-6">
                    <div class="form-group">
                        <label class="form-label">Utilidad Neta ($)</label>
                        <input type="number" class="form-control" id="utilidadROE" step="0.01" placeholder="0.00">
                    </div>
                </div>
                <div class="col-md-6">
                    <div class="form-group">
                        <label class="form-label">Patrimonio ($)</label>
                        <input type="number" class="form-control" id="patrimonio" step="0.01" placeholder="0.00">
                    </div>
                </div>
            </div>
            <button class="btn btn-calculate" onclick="calcularROE()">
                <i class="fas fa-calculator me-2"></i>Calcular ROE
            </button>
            <p class="formula-hint">Fórmula: (Utilidad Neta ÷ Patrimonio) × 100</p>
            <div id="resultadoROE" class="result-box" style="display: none;">
                <h5>ROE (Return on Equity)</h5>
                <div class="result-value" id="valorROE">0.00%</div>
                <p class="mb-0 mt-2"><small id="interpretacionROE"></small></p>
            </div>
        </div>
    </div>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
    <script>
        function calcularLiquidez() {
            const activo = parseFloat(document.getElementById('activoCorriente').value) || 0;
            const pasivo = parseFloat(document.getElementById('pasivoCorriente').value) || 0;
            
            if (pasivo === 0) {
                alert('El pasivo corriente no puede ser cero');
                return;
            }
            
            const ratio = activo / pasivo;
            document.getElementById('valorLiquidez').textContent = ratio.toFixed(2);
            
            let interpretacion = '';
            if (ratio >= 2) {
                interpretacion = '✅ Excelente liquidez. La empresa puede cubrir sus obligaciones a corto plazo.';
            } else if (ratio >= 1) {
                interpretacion = '⚠️ Liquidez aceptable. La empresa puede cumplir con sus obligaciones.';
            } else {
                interpretacion = '❌ Liquidez baja. Puede haber problemas para pagar obligaciones.';
            }
            
            document.getElementById('interpretacionLiquidez').textContent = interpretacion;
            document.getElementById('resultadoLiquidez').style.display = 'block';
        }
        
        function calcularMargen() {
            const utilidad = parseFloat(document.getElementById('utilidadNeta').value) || 0;
            const ventas = parseFloat(document.getElementById('ventasTotales').value) || 0;
            
            if (ventas === 0) {
                alert('Las ventas totales no pueden ser cero');
                return;
            }
            
            const margen = (utilidad / ventas) * 100;
            document.getElementById('valorMargen').textContent = margen.toFixed(2) + '%';
            
            let interpretacion = '';
            if (margen >= 20) {
                interpretacion = '✅ Excelente margen de utilidad.';
            } else if (margen >= 10) {
                interpretacion = '⚠️ Margen de utilidad aceptable.';
            } else if (margen >= 0) {
                interpretacion = '⚠️ Margen de utilidad bajo.';
            } else {
                interpretacion = '❌ La empresa está operando con pérdidas.';
            }
            
            document.getElementById('interpretacionMargen').textContent = interpretacion;
            document.getElementById('resultadoMargen').style.display = 'block';
        }
        
        function calcularROE() {
            const utilidad = parseFloat(document.getElementById('utilidadROE').value) || 0;
            const patrimonio = parseFloat(document.getElementById('patrimonio').value) || 0;
            
            if (patrimonio === 0) {
                alert('El patrimonio no puede ser cero');
                return;
            }
            
            const roe = (utilidad / patrimonio) * 100;
            document.getElementById('valorROE').textContent = roe.toFixed(2) + '%';
            
            let interpretacion = '';
            if (roe >= 15) {
                interpretacion = '✅ Excelente rentabilidad sobre el patrimonio.';
            } else if (roe >= 10) {
                interpretacion = '⚠️ Rentabilidad aceptable.';
            } else if (roe >= 0) {
                interpretacion = '⚠️ Rentabilidad baja.';
            } else {
                interpretacion = '❌ Rentabilidad negativa.';
            }
            
            document.getElementById('interpretacionROE').textContent = interpretacion;
            document.getElementById('resultadoROE').style.display = 'block';
        }
    </script>
</body>
</html>