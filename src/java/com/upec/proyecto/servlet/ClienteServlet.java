package com.upec.proyecto.servlet;

import com.upec.proyecto.model.Cliente;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import jakarta.annotation.Resource;
import jakarta.transaction.UserTransaction; // Importante para JTA

import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.Date;

@WebServlet(name = "ClienteServlet", urlPatterns = {"/ClienteServlet"})
public class ClienteServlet extends HttpServlet {

    // JTA-managed EntityManager (igual que tu LoginServlet)
    @PersistenceContext(unitName = "ProyectoPU")
    private EntityManager em;
    
    // Inyecta el controlador de transacciones JTA del servidor
    @Resource
    private UserTransaction utx;

    // Hash para '12345' y otras contraseñas
    private String hashPassword(String password) throws NoSuchAlgorithmException {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] hash = md.digest(password.getBytes());
        return Base64.getEncoder().encodeToString(hash);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String accion = request.getParameter("accion");
        if ("registrar".equals(accion)) {
            registrarCliente(request, response);
        }
    }

    private void registrarCliente(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        String nombre = request.getParameter("nombre");
        String apellido = request.getParameter("apellido");
        String correo = request.getParameter("correo");
        String pass1 = request.getParameter("contrasena"); 
        String pass2 = request.getParameter("contrasena_confirm");
        String telefono = request.getParameter("telefono");
        String tipoCliente = request.getParameter("tipo_cliente");

        if (pass1 == null || !pass1.equals(pass2)) {
            request.setAttribute("error", "Las contraseñas no coinciden.");
            reenviarFormularioConError(request, response);
            return;
        }

        Cliente nuevoCliente = new Cliente();
        nuevoCliente.setNombre(nombre);
        nuevoCliente.setApellido(apellido);
        nuevoCliente.setCorreo(correo.toLowerCase()); // Guardar en minúsculas
        nuevoCliente.setTelefono(telefono);
        nuevoCliente.setTipoCliente(tipoCliente);
        nuevoCliente.setFechaRegistro(new Date());

        try {
            nuevoCliente.setPassword(hashPassword(pass1));
        } catch (NoSuchAlgorithmException e) {
            throw new ServletException("Error de configuración del servidor al hashear la contraseña.", e);
        }

        try {
            // ESTA ES LA FORMA CORRECTA DE USAR TRANSACCIONES JTA
            utx.begin();
            em.persist(nuevoCliente);
            utx.commit(); 

            response.sendRedirect("login.jsp?exito=¡Registro exitoso! Ya puedes iniciar sesión.");

        } catch (Exception e) {
            try {
                utx.rollback(); // Revertir si algo falla
            } catch (Exception re) {
                // Error al revertir, añadir log
            }
            
            String errorMsg = "Ocurrió un error inesperado al registrar.";
            if (e.getCause() != null && e.getCause().getMessage().contains("UQ_cliente_correo")) {
                errorMsg = "El correo electrónico '" + correo + "' ya se encuentra registrado.";
            } else if (e.getCause() != null) {
                errorMsg = e.getCause().getMessage();
            }
            
            request.setAttribute("error", errorMsg);
            reenviarFormularioConError(request, response);
            
        }
    }

    private void reenviarFormularioConError(HttpServletRequest request, HttpServletResponse response)
        throws ServletException, IOException {
        request.setAttribute("val_nombre", request.getParameter("nombre"));
        request.setAttribute("val_apellido", request.getParameter("apellido"));
        request.setAttribute("val_correo", request.getParameter("correo"));
        request.setAttribute("val_telefono", request.getParameter("telefono"));
        request.getRequestDispatcher("registro.jsp").forward(request, response);
    }
}