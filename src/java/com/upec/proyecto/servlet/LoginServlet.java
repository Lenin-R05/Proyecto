package com.upec.proyecto.servlet;

import com.upec.proyecto.model.Cliente;
import com.upec.proyecto.model.Empleado;

import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.lang.reflect.Method;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

@WebServlet(name = "LoginServlet", urlPatterns = {"/LoginServlet"})
public class LoginServlet extends HttpServlet {

    // JTA-managed EntityManager (como ya tenías)
    @PersistenceContext(unitName = "ProyectoPU")
    private EntityManager em;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Acepta 'correo' o 'email'
        String correoRaw = firstNonEmpty(request.getParameter("correo"), request.getParameter("email"));
        // Acepta 'password' o 'contrasena'
        String password  = firstNonEmpty(request.getParameter("password"), request.getParameter("contrasena"));

        if (correoRaw == null || correoRaw.trim().isEmpty()) {
            request.setAttribute("error", "Por favor ingrese su correo electrónico");
            request.setAttribute("correo", correoRaw);
            request.getRequestDispatcher("/login.jsp").forward(request, response);
            return;
        }

        String correo = correoRaw.trim().toLowerCase();

        try {
            HttpSession session = request.getSession(true);

            // --------- 1) Intentar como EMPLEADO ----------
            Empleado empleado = buscarEmpleadoPorCorreo(correo);
            if (empleado != null) {
                String passAlmacenada = extractPasswordFlexible(empleado);
                if (!passwordOk(password, passAlmacenada)) {
                    request.setAttribute("error", "Correo o contraseña incorrectos");
                    request.setAttribute("correo", correoRaw);
                    request.getRequestDispatcher("/login.jsp").forward(request, response);
                    return;
                }

                session.setAttribute("usuarioId", empleado.getIdEmpleado());
                session.setAttribute("usuarioNombre", empleado.getNombre() + " " + empleado.getApellido());
                session.setAttribute("usuarioCorreo", empleado.getCorreo());
                session.setAttribute("usuarioTipo", "empleado");
                session.setAttribute("empleado", empleado);

                // Redirige al panel contable (como ya lo tenías)
                response.sendRedirect(request.getContextPath() + "/miconta");
                return;
            }

            // --------- 2) Intentar como CLIENTE ----------
            Cliente cliente = buscarClientePorCorreo(correo);
            if (cliente != null) {
                String passAlmacenada = extractPasswordFlexible(cliente);
                if (!passwordOk(password, passAlmacenada)) {
                    request.setAttribute("error", "Correo o contraseña incorrectos");
                    request.setAttribute("correo", correoRaw);
                    request.getRequestDispatcher("/login.jsp").forward(request, response);
                    return;
                }

                session.setAttribute("usuarioId", cliente.getIdCliente());
                session.setAttribute("usuarioNombre", cliente.getNombre() + " " + cliente.getApellido());
                session.setAttribute("usuarioCorreo", cliente.getCorreo());
                session.setAttribute("usuarioTipo", "cliente");
                session.setAttribute("cliente", cliente);

                // Redirige a tienda principal (como en tu flujo)
                response.sendRedirect(request.getContextPath() + "/index");
                return;
            }

            // --------- 3) No encontrado ----------
            request.setAttribute("error", "No existe una cuenta con ese correo electrónico");
            request.setAttribute("correo", correoRaw);
            request.getRequestDispatcher("/login.jsp").forward(request, response);

        } catch (Exception ex) {
            ex.printStackTrace();
            request.setAttribute("error", "Error al procesar el login: " + ex.getMessage());
            request.getRequestDispatcher("/login.jsp").forward(request, response);
        }
    }

    private Empleado buscarEmpleadoPorCorreo(String correoLower) {
        try {
            TypedQuery<Empleado> q = em.createQuery(
                    "SELECT e FROM Empleado e WHERE LOWER(e.correo) = :c", Empleado.class);
            q.setParameter("c", correoLower);
            return q.getSingleResult();
        } catch (NoResultException nre) {
            return null;
        }
    }

    private Cliente buscarClientePorCorreo(String correoLower) {
        try {
            TypedQuery<Cliente> q = em.createQuery(
                    "SELECT c FROM Cliente c WHERE LOWER(c.correo) = :c", Cliente.class);
            q.setParameter("c", correoLower);
            return q.getSingleResult();
        } catch (NoResultException nre) {
            return null;
        }
    }

    /**
     * Extrae la contraseña de la entidad sin importar si el método es getPassword(), getClave() o getContrasena().
     * No modifica tus entidades.
     */
    private String extractPasswordFlexible(Object entity) {
        String[] posibles = {"getPassword", "getClave", "getContrasena"};
        for (String m : posibles) {
            try {
                Method metodo = entity.getClass().getMethod(m);
                Object val = metodo.invoke(entity);
                if (val != null) return String.valueOf(val);
            } catch (Exception ignored) {}
        }
        return null;
    }

    /**
     * Valida: primero intenta SHA-256 Base64 (si guardaste hash). Si no coincide, cae a texto plano.
     */
    private boolean passwordOk(String passwordIngresada, String passwordAlmacenada) {
        if (passwordAlmacenada == null || passwordAlmacenada.trim().isEmpty()) {
            return passwordIngresada == null || passwordIngresada.trim().isEmpty();
        }
        if (passwordIngresada == null) return false;

        try {
            String hashedInput = hashSha256Base64(passwordIngresada);
            if (hashedInput.equals(passwordAlmacenada)) return true;
        } catch (Exception ignored) {}

        // Fallback: compara en texto plano (compatibilidad con datos existentes)
        return passwordAlmacenada.equals(passwordIngresada);
    }

    private String hashSha256Base64(String input) throws NoSuchAlgorithmException {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] dig = md.digest(input.getBytes());
        return Base64.getEncoder().encodeToString(dig);
    }

    private static String firstNonEmpty(String a, String b) {
        if (a != null && !a.trim().isEmpty()) return a;
        if (b != null && !b.trim().isEmpty()) return b;
        return null;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String accion = request.getParameter("accion");

        // Cerrar sesión
        if ("logout".equalsIgnoreCase(accion)) {
            HttpSession session = request.getSession(false);
            if (session != null) session.invalidate();
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        // Por defecto, muestra login
        response.sendRedirect(request.getContextPath() + "/login.jsp");
    }
}
