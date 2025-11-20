package com.upec.proyecto.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;

@WebServlet(name="ProductoAdminServlet", urlPatterns={"/ProductoAdminServlet"})
@MultipartConfig(maxFileSize = 10 * 1024 * 1024) // 10MB
public class ProductoAdminServlet extends HttpServlet {

    private static final String SCHEMA = "proyectoe";

    private DataSource ds() throws NamingException {
        InitialContext ic = new InitialContext();
        for (String jndi : new String[]{"jdbc/proyectoe","java:comp/env/jdbc/proyectoDB"}) {
            try {
                Object o = ic.lookup(jndi);
                if (o instanceof DataSource) return (DataSource)o;
            } catch(Exception ignore){}
        }
        throw new NamingException("No DataSource");
    }

    private String ctx(HttpServletRequest req, String path) {
        String base = req.getContextPath();
        return (base==null?"":base) + (path.startsWith("/")?path:"/"+path);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        // Solo empleados
        HttpSession ses = req.getSession(false);
        if (ses == null || !"empleado".equals(ses.getAttribute("rol"))) {
            resp.sendRedirect(ctx(req,"login.jsp?error=permisos"));
            return;
        }

        // ====== Parámetros del producto ======
        String nombre   = trim(req.getParameter("nombre"));
        String desc     = trim(req.getParameter("descripcion"));
        String precioS  = trim(req.getParameter("precio"));
        String catS     = trim(req.getParameter("id_categoria"));   // si no usas categorías, envía "1"
        String estado   = trim(req.getParameter("estado"));         // 'activo'/'inactivo'
        String codigo   = trim(req.getParameter("codigo_producto"));

        if (isEmpty(nombre) || isEmpty(precioS) || isEmpty(catS) || isEmpty(estado)) {
            resp.sendRedirect(ctx(req,"empleado.jsp?error=faltan_campos"));
            return;
        }

        BigDecimal precio;
        int idCategoria;
        try {
            precio = new BigDecimal(precioS);
            idCategoria = Integer.parseInt(catS);
        } catch (Exception e) {
            resp.sendRedirect(ctx(req,"empleado.jsp?error=formato"));
            return;
        }

        // ====== Parámetros para inventario (opcionales) ======
        // Si tu formulario no los envía, se usan los valores por defecto:
        int idBodega = 1; // Bodega Principal por defecto
        int stockMin = 0;
        int stockMax = 0;

        try {
            String bodS = trim(req.getParameter("id_bodega"));
            if (!isEmpty(bodS)) idBodega = Integer.parseInt(bodS);
        } catch (Exception ignore) {}

        try {
            String sMin = trim(req.getParameter("stock_min"));
            if (!isEmpty(sMin)) stockMin = Integer.parseInt(sMin);
        } catch (Exception ignore) {}

        try {
            String sMax = trim(req.getParameter("stock_max"));
            if (!isEmpty(sMax)) stockMax = Integer.parseInt(sMax);
        } catch (Exception ignore) {}

        // ====== Subida de imagen (opcional) ======
        Part part = null;
        try { part = req.getPart("imagen"); } catch (Exception ignore) {}
        String imagenUrlRelativa = null;

        if (part != null && part.getSize() > 0) {
            String submitted = part.getSubmittedFileName();
            String ext = extension(submitted); // ".jpg" / ".png" / ""
            String fileName = System.currentTimeMillis() + (ext==null?"":ext);

            String real = getServletContext().getRealPath("/assets/img/products");
            Path destino;
            if (real != null) {
                destino = Path.of(real, fileName);
            } else {
                Path fallback = Path.of(System.getProperty("user.home"), "proyecto-uploads", "products");
                Files.createDirectories(fallback);
                destino = fallback.resolve(fileName);
            }

            try (InputStream in = part.getInputStream()) {
                Files.createDirectories(destino.getParent());
                Files.copy(in, destino, StandardCopyOption.REPLACE_EXISTING);
            }

            if (real != null) {
                imagenUrlRelativa = req.getContextPath() + "/assets/img/products/" + fileName;
            } else {
                imagenUrlRelativa = destino.toAbsolutePath().toString(); // fuera del WAR
            }
        }

        // ====== Persistencia con transacción: producto + inventario ======
        try (Connection cn = ds().getConnection()) {
            try (Statement st = cn.createStatement()) { st.execute("USE " + SCHEMA); }

            cn.setAutoCommit(false);

            // 1) Insertar producto
            String sqlProd = """
                INSERT INTO producto (nombre, descripcion, precio_unitario, id_categoria, estado,
                                      codigo_producto, fecha_creacion, imagen_url)
                VALUES (?,?,?,?,?,?,?,?)
            """;
            int nuevoIdProducto;
            try (PreparedStatement ps = cn.prepareStatement(sqlProd, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, nombre);
                ps.setString(2, desc);
                ps.setBigDecimal(3, precio);
                ps.setInt(4, idCategoria);
                ps.setString(5, estado);
                ps.setString(6, isEmpty(codigo)? null : codigo);
                ps.setDate(7, Date.valueOf(LocalDate.now()));
                ps.setString(8, imagenUrlRelativa); // puede ser null
                ps.executeUpdate();

                try (ResultSet gk = ps.getGeneratedKeys()) {
                    gk.next();
                    nuevoIdProducto = gk.getInt(1);
                }
            }

            // 2) Crear inventario del nuevo producto
            String sqlInv = """
                INSERT INTO inventario
                    (id_bodega, id_producto, cantidad_disponible, stock_minimo, stock_maximo,
                     fecha_actualizacion, estado_inventario)
                VALUES (?, ?, ?, ?, ?, CURDATE(), ?)
            """;
            try (PreparedStatement ps = cn.prepareStatement(sqlInv)) {
                ps.setInt(1, idBodega);
                ps.setInt(2, nuevoIdProducto);
                ps.setInt(3, 0);                // cantidad inicial
                ps.setInt(4, stockMin);
                ps.setInt(5, stockMax);
                ps.setString(6, "activo");
                ps.executeUpdate();
            }

            cn.commit();
        } catch (Exception e) {
            e.printStackTrace();
            // Intento de rollback si algo falló
            try { /* cn puede ser final efectivo; rollback más arriba si mantienes referencia */ } catch (Exception ignore) {}
            resp.sendRedirect(ctx(req,"empleado.jsp?error=excepcion"));
            return;
        }

        // Mejor redirigir al panel que carga inventario/movimientos
        resp.sendRedirect(ctx(req,"EmpleadoMovimientosServlet?msg=producto_creado"));
    }

    // ===== util =====
    private static String trim(String s){ return s==null?null:s.trim(); }
    private static boolean isEmpty(String s){ return s==null || s.isBlank(); }
    private static String extension(String name){
        if (name==null) return "";
        int i = name.lastIndexOf('.');
        return i>=0 ? name.substring(i).toLowerCase() : "";
    }
}
