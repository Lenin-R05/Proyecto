package com.upec.proyecto.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import javax.sql.DataSource;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import java.io.*;
import java.nio.file.*;
import java.sql.*;

@WebServlet(name="ImageProductoServlet", urlPatterns={"/img/producto"})
public class ImageProductoServlet extends HttpServlet {
    private static final String SCHEMA = "proyectoe";

    private DataSource ds() throws NamingException {
        InitialContext ic = new InitialContext();
        for (String jndi : new String[]{"jdbc/proyectoe","java:comp/env/jdbc/proyectoDB"}) {
            try { Object o = ic.lookup(jndi); if (o instanceof DataSource) return (DataSource) o; } catch(Exception ignore){}
        }
        throw new NamingException("No DataSource");
    }

    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {
        String idStr = req.getParameter("id");
        if (idStr == null) { resp.sendError(400); return; }

        String path = null;
        try (Connection cn = ds().getConnection();
             Statement st = cn.createStatement()) {
            st.execute("USE " + SCHEMA);
            try (PreparedStatement ps = cn.prepareStatement(
                     "SELECT imagen_url FROM producto WHERE id_producto=?")) {
                ps.setInt(1, Integer.parseInt(idStr));
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) path = rs.getString(1);
                }
            }
        } catch (Exception e) {
            resp.sendError(500); return;
        }

        if (path == null || path.isBlank()) {
            // fallback a una imagen por defecto del proyecto
            resp.sendRedirect(req.getContextPath()+"/assets/img/product_default.png");
            return;
        }

        // Si quedó como URL web o ruta relativa accesible, redirige
        if (path.startsWith("http://") || path.startsWith("https://") || path.startsWith("/")) {
            resp.sendRedirect(path.startsWith("/") ? (req.getContextPath()+path) : path);
            return;
        }

        // Ruta de disco: leer y servir
        Path p = Paths.get(path);
        if (!Files.exists(p)) { resp.sendRedirect(req.getContextPath()+"/assets/img/product_default.png"); return; }

        String mime = Files.probeContentType(p);
        if (mime == null) mime = "image/jpeg";
        resp.setContentType(mime);
        resp.setHeader("Cache-Control","max-age=86400");
        try (OutputStream out = resp.getOutputStream()) {
            Files.copy(p, out);
        }
    }
}
