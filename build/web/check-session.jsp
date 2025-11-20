<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    // Verificar sesión activa
    if (session == null || session.getAttribute("usuarioCorreo") == null) {
        response.sendRedirect(request.getContextPath() + "/login.jsp");
        return;
    }
    
    // Verificar que sea empleado para secciones de contabilidad
    String tipoUsuario = (String) session.getAttribute("usuarioTipo");
    String currentPage = request.getRequestURI();
    
    if (currentPage.contains("miconta") || 
        currentPage.contains("cuentas-") || 
        currentPage.contains("inventario-contable") ||
        currentPage.contains("balance-") ||
        currentPage.contains("calculadora-contable")) {
        
        if (!"empleado".equals(tipoUsuario)) {
            response.sendRedirect(request.getContextPath() + "/login.jsp?error=acceso_denegado");
            return;
        }
    }
%>