<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="java.sql.*" %>
<%@ page import="javax.naming.*" %>
<%@ page import="javax.sql.*" %>

<%
String correo = (String) session.getAttribute("usuarioCorreo");
String rol = (String) session.getAttribute("rol");
String nombre = (String) session.getAttribute("usuarioNombre");
Integer idProveedor = (Integer) session.getAttribute("usuarioId");

if (correo == null || !"proveedor".equals(rol)) {
    response.sendRedirect(request.getContextPath() + "/login.jsp");
    return;
}

DataSource ds = null;
try {
    InitialContext ic = new InitialContext();
    ds = (DataSource) ic.lookup("jdbc/proyectoe");
} catch (Exception e) {
    out.println("<p>Error al conectar al DataSource: " + e.getMessage() + "</p>");
}

Connection cn = null;
PreparedStatement ps = null;
ResultSet rs = null;
%>

<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <title>Panel de Proveedor</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/bootstrap.min.css">
</head>
<body class="p-4 bg-light">
    <div class="container bg-white p-4 rounded shadow-sm">
        <h2 class="text-success mb-4">Panel de Proveedor</h2>

        <p><b>Bienvenido:</b> <%= (nombre != null ? nombre : correo) %></p>
        <p><b>Correo:</b> <%= correo %></p>
        <hr>

        <h4 class="mt-4 mb-3">📦 Productos que provee</h4>
        <table class="table table-bordered table-hover">
            <thead class="table-success">
                <tr>
                    <th>ID Producto</th>
                    <th>Nombre Producto</th>
                    <th>Precio Compra</th>
                    <th>Bodega</th>
                    <th>Fecha Registro</th>
                    <th>Estado</th>
                </tr>
            </thead>
            <tbody>
            <%
            if (ds != null) {
                try {
                    cn = ds.getConnection();
                    String sql = "USE proyectoe";
                    cn.createStatement().execute(sql);

                    sql = """
                        SELECT p.id_producto, p.nombre AS producto, 
                               pp.precio_compra, b.nombre AS bodega, 
                               pp.fecha_registro, pp.estado_prod_prov
                        FROM producto_por_proveedor pp
                        JOIN producto p ON pp.id_producto = p.id_producto
                        JOIN bodega b ON pp.id_bodega = b.id_bodega
                        WHERE pp.id_proveedor = ?
                        ORDER BY pp.fecha_registro DESC
                    """;

                    ps = cn.prepareStatement(sql);
                    ps.setInt(1, idProveedor);
                    rs = ps.executeQuery();

                    boolean hayDatos = false;
                    while (rs.next()) {
                        hayDatos = true;
            %>
                <tr>
                    <td><%= rs.getInt("id_producto") %></td>
                    <td><%= rs.getString("producto") %></td>
                    <td>$<%= rs.getBigDecimal("precio_compra") %></td>
                    <td><%= rs.getString("bodega") %></td>
                    <td><%= rs.getDate("fecha_registro") %></td>
                    <td><%= rs.getString("estado_prod_prov") %></td>
                </tr>
            <%
                    }
                    if (!hayDatos) {
            %>
                <tr><td colspan="6" class="text-center text-muted">No tienes productos registrados.</td></tr>
            <%
                    }
                } catch (Exception e) {
                    out.println("<tr><td colspan='6' class='text-danger'>Error: " + e.getMessage() + "</td></tr>");
                } finally {
                    if (rs != null) try { rs.close(); } catch (Exception ignored) {}
                    if (ps != null) try { ps.close(); } catch (Exception ignored) {}
                    if (cn != null) try { cn.close(); } catch (Exception ignored) {}
                }
            } else {
                out.println("<tr><td colspan='6'>No se pudo acceder al DataSource.</td></tr>");
            }
            %>
            </tbody>
        </table>

        <div class="mt-4">
            <a href="${pageContext.request.contextPath}/LoginServlet?accion=logout" class="btn btn-danger">Cerrar sesión</a>
            <a href="${pageContext.request.contextPath}/index.jsp" class="btn btn-secondary">Volver al inicio</a>
        </div>
    </div>
</body>
</html>
