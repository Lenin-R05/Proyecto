package com.upec.proyecto.servlet;

import com.upec.proyecto.model.Egresos;
import com.upec.proyecto.model.Empleado;
import com.upec.proyecto.model.Inventario;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import jakarta.persistence.TypedQuery;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

@WebServlet(name = "EgresosServlet", urlPatterns = {"/egresos", "/EgresosServlet"})
public class EgresosServlet extends HttpServlet {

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
                case "listar": {
                    listarEgresos(request, em);
                    request.getRequestDispatcher("/egresos-lista.jsp").forward(request, response);
                    break;
                }
                case "nuevo": {
                    cargarDatosNuevo(request, em);
                    request.getRequestDispatcher("/egresos.jsp").forward(request, response); // JSP existente
                    break;
                }
                case "editar": {
                    int id = Integer.parseInt(request.getParameter("id"));
                    Egresos egreso = em.find(Egresos.class, id);
                    request.setAttribute("egreso", egreso);
                    cargarDatosNuevo(request, em);
                    request.getRequestDispatcher("/egresos.jsp").forward(request, response); // JSP existente
                    break;
                }
                case "eliminar": {
                    eliminarEgreso(request, em);
                    response.sendRedirect(request.getContextPath() + "/egresos?accion=listar");
                    break;
                }
                default: {
                    listarEgresos(request, em);
                    request.getRequestDispatcher("/egresos-lista.jsp").forward(request, response);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "Error: " + e.getMessage());
            request.getRequestDispatcher("/egresos-lista.jsp").forward(request, response);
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
            Egresos egreso = (idStr != null && !idStr.isEmpty())
                    ? em.find(Egresos.class, Integer.parseInt(idStr))
                    : new Egresos();

            BigDecimal cantidad = new BigDecimal(request.getParameter("cantidad"));
            String fechaStr     = request.getParameter("fecha_egreso");
            String observacion  = request.getParameter("observacion");
            int idEmpleado      = Integer.parseInt(request.getParameter("id_empleado"));
            String idInventarioStr = request.getParameter("id_inventario");

            Date fecha = new SimpleDateFormat("yyyy-MM-dd").parse(fechaStr);
            Empleado empleado = em.find(Empleado.class, idEmpleado);

            egreso.setCantidad(cantidad);
            egreso.setFechaEgreso(fecha);
            egreso.setObservacion(observacion);
            egreso.setIdEmpleado(empleado);

            if (idInventarioStr != null && !idInventarioStr.isEmpty()) {
                Inventario inv = em.find(Inventario.class, Integer.parseInt(idInventarioStr));
                egreso.setIdInventario(inv);
            }

            if (idStr == null || idStr.isEmpty()) em.persist(egreso); else em.merge(egreso);

            em.getTransaction().commit();
            response.sendRedirect(request.getContextPath() + "/egresos?accion=listar&success=true");

        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            e.printStackTrace();
            request.setAttribute("error", "Error al guardar: " + e.getMessage());
            request.getRequestDispatcher("/egresos.jsp").forward(request, response);
        } finally {
            em.close();
        }
    }

    private void listarEgresos(HttpServletRequest request, EntityManager em) {
        // Si tu @NamedQuery no existe, usamos JPQL directo:
        TypedQuery<Egresos> q = em.createQuery("SELECT e FROM Egresos e ORDER BY e.fechaEgreso DESC", Egresos.class);
        List<Egresos> egresos = q.getResultList();
        request.setAttribute("egresos", egresos);

        BigDecimal total = BigDecimal.ZERO;
        for (Egresos e : egresos) {
            if (e.getCantidad() != null) total = total.add(e.getCantidad());
        }
        request.setAttribute("totalEgresos", total);
    }

    private void cargarDatosNuevo(HttpServletRequest request, EntityManager em) {
        List<Empleado> empleados = em.createQuery("SELECT e FROM Empleado e", Empleado.class).getResultList();
        request.setAttribute("empleados", empleados);

        List<Inventario> inventarios = em.createQuery("SELECT i FROM Inventario i", Inventario.class).getResultList();
        request.setAttribute("inventarios", inventarios);
    }

    private void eliminarEgreso(HttpServletRequest request, EntityManager em) {
        int id = Integer.parseInt(request.getParameter("id"));
        em.getTransaction().begin();
        Egresos egreso = em.find(Egresos.class, id);
        if (egreso != null) em.remove(egreso);
        em.getTransaction().commit();
    }

    @Override
    public void destroy() {
        if (emf != null) emf.close();
    }
}
