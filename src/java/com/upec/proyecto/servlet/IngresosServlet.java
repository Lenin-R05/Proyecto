package com.upec.proyecto.servlet;

import com.upec.proyecto.model.Ingresos;
import com.upec.proyecto.model.Empleado;
import com.upec.proyecto.model.Inventario;
import jakarta.persistence.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

@WebServlet(name = "IngresosServlet", urlPatterns = {"/IngresosServlet", "/ingresos-contables"})
public class IngresosServlet extends HttpServlet {
    
    private EntityManagerFactory emf;
    
    @Override
    public void init() throws ServletException {
        emf = Persistence.createEntityManagerFactory("ProyectoPU");
    }
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        String accion = request.getParameter("accion");
        if (accion == null) accion = "listar";
        
        EntityManager em = emf.createEntityManager();
        
        try {
            switch (accion) {
                case "listar":
                    listarIngresos(request, em);
                    request.getRequestDispatcher("/ingresos-lista.jsp").forward(request, response);
                    break;
                    
                case "nuevo":
                    cargarDatosNuevo(request, em);
                    request.getRequestDispatcher("/ingresos-form.jsp").forward(request, response);
                    break;
                    
                case "editar":
                    int id = Integer.parseInt(request.getParameter("id"));
                    Ingresos ingreso = em.find(Ingresos.class, id);
                    request.setAttribute("ingreso", ingreso);
                    cargarDatosNuevo(request, em);
                    request.getRequestDispatcher("/ingresos-form.jsp").forward(request, response);
                    break;
                    
                case "eliminar":
                    eliminarIngreso(request, em);
                    response.sendRedirect(request.getContextPath() + "/IngresosServlet?accion=listar");
                    break;
                    
                default:
                    listarIngresos(request, em);
                    request.getRequestDispatcher("/ingresos-lista.jsp").forward(request, response);
            }
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "Error: " + e.getMessage());
            request.getRequestDispatcher("/error.jsp").forward(request, response);
        } finally {
            em.close();
        }
    }
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        EntityManager em = emf.createEntityManager();
        
        try {
            em.getTransaction().begin();
            
            String idStr = request.getParameter("id");
            Ingresos ingreso;
            
            if (idStr != null && !idStr.isEmpty()) {
                // Editar
                ingreso = em.find(Ingresos.class, Integer.parseInt(idStr));
            } else {
                // Nuevo
                ingreso = new Ingresos();
            }
            
            // Obtener datos del formulario
            int cantidad = Integer.parseInt(request.getParameter("cantidad"));
            String fechaStr = request.getParameter("fecha_ingreso");
            String observacion = request.getParameter("observacion");
            int idEmpleado = Integer.parseInt(request.getParameter("id_empleado"));
            String idInventarioStr = request.getParameter("id_inventario");
            
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            Date fecha = sdf.parse(fechaStr);
            
            Empleado empleado = em.find(Empleado.class, idEmpleado);
            
            ingreso.setCantidad(cantidad);
            ingreso.setFechaIngreso(fecha);
            ingreso.setObservacion(observacion);
            ingreso.setIdEmpleado(empleado);
            
            if (idInventarioStr != null && !idInventarioStr.isEmpty()) {
                Inventario inventario = em.find(Inventario.class, Integer.parseInt(idInventarioStr));
                ingreso.setIdInventario(inventario);
            }
            
            if (idStr == null || idStr.isEmpty()) {
                em.persist(ingreso);
            } else {
                em.merge(ingreso);
            }
            
            em.getTransaction().commit();
            response.sendRedirect(request.getContextPath() + "/IngresosServlet?accion=listar&success=true");
            
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            e.printStackTrace();
            request.setAttribute("error", "Error al guardar: " + e.getMessage());
            request.getRequestDispatcher("/error.jsp").forward(request, response);
        } finally {
            em.close();
        }
    }
    
    private void listarIngresos(HttpServletRequest request, EntityManager em) {
        TypedQuery<Ingresos> query = em.createNamedQuery("Ingresos.findAll", Ingresos.class);
        List<Ingresos> ingresos = query.getResultList();
        request.setAttribute("ingresos", ingresos);
        
        // Calcular total
        double total = ingresos.stream()
                .mapToDouble(i -> i.getCantidad())
                .sum();
        request.setAttribute("totalIngresos", total);
    }
    
    private void cargarDatosNuevo(HttpServletRequest request, EntityManager em) {
        // Cargar empleados
        TypedQuery<Empleado> queryEmpleados = em.createQuery(
                "SELECT e FROM Empleado e", Empleado.class);
        List<Empleado> empleados = queryEmpleados.getResultList();
        request.setAttribute("empleados", empleados);
        
        // Cargar inventarios
        TypedQuery<Inventario> queryInventarios = em.createQuery(
                "SELECT i FROM Inventario i", Inventario.class);
        List<Inventario> inventarios = queryInventarios.getResultList();
        request.setAttribute("inventarios", inventarios);
    }
    
    private void eliminarIngreso(HttpServletRequest request, EntityManager em) {
        int id = Integer.parseInt(request.getParameter("id"));
        em.getTransaction().begin();
        Ingresos ingreso = em.find(Ingresos.class, id);
        if (ingreso != null) {
            em.remove(ingreso);
        }
        em.getTransaction().commit();
    }
    
    @Override
    public void destroy() {
        if (emf != null) {
            emf.close();
        }
    }
}