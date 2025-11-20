package com.upec.proyecto.servlet;

import com.upec.proyecto.controllers.CuentasContablesJpaController;
import com.upec.proyecto.controllers.TransaccionesContablesJpaController;
import com.upec.proyecto.model.CuentasContables;
import com.upec.proyecto.model.TransaccionesContables;
import com.upec.proyecto.service.AnalisisFinancieroService;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import jakarta.persistence.TypedQuery;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.*;

@WebServlet(name = "EstadosFinancierosServlet", urlPatterns = {"/EstadosFinancierosServlet"})
public class EstadosFinancierosServlet extends HttpServlet {

    private EntityManagerFactory emf;
    private CuentasContablesJpaController cuentasController;
    private TransaccionesContablesJpaController transaccionesController;
    private AnalisisFinancieroService analisisService;

    @Override
    public void init() throws ServletException {
        // ¡IMPORTANTE!: sin UnsupportedOperationException
        emf = Persistence.createEntityManagerFactory("ProyectoPU");
        cuentasController = new CuentasContablesJpaController(emf);
        transaccionesController = new TransaccionesContablesJpaController(emf);
        analisisService = new AnalisisFinancieroService(emf);
    }

    private String ctx(HttpServletRequest req, String path) {
        String base = req.getContextPath();
        return (base == null ? "" : base) + (path.startsWith("/") ? path : "/" + path);
    }

    /** Verifica sesión. Si no hay login, redirige a /login.jsp?next=<destino> */
    private boolean requireLogin(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession ses = request.getSession(false);
        String correo = (ses == null) ? null : (String) ses.getAttribute("usuarioCorreo");
        if (correo != null && !correo.isBlank()) return true;

        String destino = request.getRequestURI() +
                (request.getQueryString() == null ? "" : "?" + request.getQueryString());
        String next = URLEncoder.encode(destino, StandardCharsets.UTF_8);
        response.sendRedirect(ctx(request, "login.jsp?next=" + next));
        return false;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (!requireLogin(request, response)) return;

        String action  = Optional.ofNullable(request.getParameter("action")).orElse("dashboard");
        String periodo = Optional.ofNullable(request.getParameter("periodo")).orElse("mensual");
        request.setAttribute("periodo", periodo);

        // Datos del usuario (por si quieres mostrarlos)
        HttpSession ses = request.getSession(false);
        request.setAttribute("empleadoNombre", Optional.ofNullable((String) ses.getAttribute("usuarioNombre")).orElse("Usuario"));
        request.setAttribute("empleadoCorreo", Optional.ofNullable((String) ses.getAttribute("usuarioCorreo")).orElse("usuario@correo.com"));

        Date fechaInicio;
        Date fechaFin;

        try {
            Calendar cal = Calendar.getInstance();

            if ("anual".equals(periodo)) {
                cal.set(Calendar.MONTH, Calendar.JANUARY);
                cal.set(Calendar.DAY_OF_MONTH, 1);
                fechaInicio = cal.getTime();
                cal.set(Calendar.MONTH, Calendar.DECEMBER);
                cal.set(Calendar.DAY_OF_MONTH, 31);
                fechaFin = cal.getTime();

            } else if ("trimestral".equals(periodo)) {
                int mesActual = cal.get(Calendar.MONTH);
                int trimestre = mesActual / 3; // 0..3
                cal.set(Calendar.MONTH, trimestre * 3);
                cal.set(Calendar.DAY_OF_MONTH, 1);
                fechaInicio = cal.getTime();
                cal.add(Calendar.MONTH, 3);
                cal.add(Calendar.DAY_OF_MONTH, -1);
                fechaFin = cal.getTime();

            } else { // mensual
                cal.set(Calendar.DAY_OF_MONTH, 1);
                fechaInicio = cal.getTime();
                cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH));
                fechaFin = cal.getTime();
            }

            // Ejecuta el reporte solicitado
            switch (action) {
                case "balance_general" -> generarBalanceGeneral(request, fechaFin);
                case "estado_resultados" -> generarEstadoResultados(request, fechaInicio, fechaFin);
                case "flujo_efectivo" -> generarFlujoEfectivo(request, fechaInicio, fechaFin);
                case "balance_comprobacion" -> generarBalanceComprobacion(request, fechaFin);
                case "ratios_financieros" -> generarRatiosFinancieros(request, fechaFin);
                case "analisis_tendencias" -> generarAnalisisTendencias(request, fechaInicio, fechaFin, periodo);
                case "alertas_financieras" -> generarAlertasFinancieras(request, fechaFin);
                default -> generarDashboardFinanciero(request, fechaInicio, fechaFin, periodo);
            }

            // Ratios & alertas globales para widgets
            Map<String, Object> ratios = analisisService.calcularRatiosFinancieros(fechaFin);
            request.setAttribute("ratiosFinancieros", ratios);
            request.setAttribute("alertasFinancieras", analisisService.obtenerAlertasFinancieras(ratios));

            // Fechas como java.util.Date (tu JSP usa <fmt:formatDate>)
            request.setAttribute("fechaInicio", fechaInicio);
            request.setAttribute("fechaFin", fechaFin);
            request.setAttribute("action", action);

        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "Error al generar el reporte: " + e.getMessage());
            request.getRequestDispatcher("/error.jsp").forward(request, response);
            return;
        }

        request.getRequestDispatcher("/estados-financieros.jsp").forward(request, response);
    }

    // ================== TUS MÉTODOS (sin cambios de lógica) ==================

    private void generarDashboardFinanciero(HttpServletRequest request, Date fechaInicio, Date fechaFin, String periodo) throws Exception {
        generarBalanceGeneral(request, fechaFin);
        generarEstadoResultados(request, fechaInicio, fechaFin);
        generarFlujoEfectivo(request, fechaInicio, fechaFin);

        Map<String, Object> metricas = new HashMap<>();

        BigDecimal totalActivos = nz((BigDecimal) request.getAttribute("totalActivos"));
        BigDecimal totalPasivos = nz((BigDecimal) request.getAttribute("totalPasivos"));
        BigDecimal utilidadNeta = nz((BigDecimal) request.getAttribute("utilidadNeta"));
        BigDecimal flujoNeto = nz((BigDecimal) request.getAttribute("flujoNeto"));
        BigDecimal patrimonio = nz((BigDecimal) request.getAttribute("totalPatrimonio"));

        if (totalActivos.compareTo(BigDecimal.ZERO) != 0) {
            metricas.put("solvencia", totalActivos.subtract(totalPasivos));
            metricas.put("nivelEndeudamiento", totalPasivos.divide(totalActivos, 4, RoundingMode.HALF_UP));
        } else {
            metricas.put("solvencia", BigDecimal.ZERO);
            metricas.put("nivelEndeudamiento", BigDecimal.ZERO);
        }
        metricas.put("rentabilidad", utilidadNeta);
        metricas.put("liquidez", flujoNeto);
        metricas.put("patrimonio", patrimonio);

        Calendar cal = Calendar.getInstance();
        cal.setTime(fechaInicio);
        if ("mensual".equals(periodo)) cal.add(Calendar.MONTH, -1);
        else if ("trimestral".equals(periodo)) cal.add(Calendar.MONTH, -3);
        else cal.add(Calendar.YEAR, -1);
        Date fechaInicioAnterior = cal.getTime();

        cal.setTime(fechaFin);
        if ("mensual".equals(periodo)) cal.add(Calendar.MONTH, -1);
        else if ("trimestral".equals(periodo)) cal.add(Calendar.MONTH, -3);
        else cal.add(Calendar.YEAR, -1);
        Date fechaFinAnterior = cal.getTime();

        BigDecimal ventasActual = calcularVentasPeriodo(fechaInicio, fechaFin);
        BigDecimal ventasAnterior = calcularVentasPeriodo(fechaInicioAnterior, fechaFinAnterior);

        if (ventasAnterior.compareTo(BigDecimal.ZERO) != 0) {
            BigDecimal crecimientoVentas = ventasActual.subtract(ventasAnterior)
                    .divide(ventasAnterior, 4, RoundingMode.HALF_UP)
                    .multiply(new BigDecimal("100"));
            metricas.put("crecimientoVentas", crecimientoVentas);
        } else {
            metricas.put("crecimientoVentas", BigDecimal.ZERO);
        }

        request.setAttribute("metricasDashboard", metricas);
    }

    private void generarBalanceGeneral(HttpServletRequest request, Date fechaCorte) {
        EntityManager em = emf.createEntityManager();
        try {
            String jpql = "SELECT c.tipoCuenta, c.categoria, c.codigoCuenta, c.nombreCuenta, " +
                    "COALESCE(c.saldoInicial, 0) + " +
                    "(SELECT COALESCE(SUM(CASE WHEN t.idCuentaDebe.idCuenta = c.idCuenta THEN t.monto ELSE 0 END), 0) - " +
                    "COALESCE(SUM(CASE WHEN t.idCuentaHaber.idCuenta = c.idCuenta THEN t.monto ELSE 0 END), 0) " +
                    "FROM TransaccionesContables t WHERE t.fechaTransaccion <= :fechaCorte) " +
                    "FROM CuentasContables c " +
                    "WHERE (COALESCE(c.saldoInicial, 0) + " +
                    "(SELECT COALESCE(SUM(CASE WHEN t.idCuentaDebe.idCuenta = c.idCuenta THEN t.monto ELSE 0 END), 0) - " +
                    "COALESCE(SUM(CASE WHEN t.idCuentaHaber.idCuenta = c.idCuenta THEN t.monto ELSE 0 END), 0) " +
                    "FROM TransaccionesContables t WHERE t.fechaTransaccion <= :fechaCorte)) <> 0 " +
                    "ORDER BY c.tipoCuenta, c.codigoCuenta";

            TypedQuery<Object[]> query = em.createQuery(jpql, Object[].class);
            query.setParameter("fechaCorte", fechaCorte);
            List<Object[]> resultados = query.getResultList();

            List<Map<String, Object>> activosCirculantes = new ArrayList<>();
            List<Map<String, Object>> activosFijos = new ArrayList<>();
            List<Map<String, Object>> pasivosCortoPlazo = new ArrayList<>();
            List<Map<String, Object>> pasivosLargoPlazo = new ArrayList<>();
            List<Map<String, Object>> patrimonio = new ArrayList<>();

            BigDecimal totalActivosCirculantes = BigDecimal.ZERO;
            BigDecimal totalActivosFijos = BigDecimal.ZERO;
            BigDecimal totalPasivosCortoplazo = BigDecimal.ZERO;
            BigDecimal totalPasivosLargoplazo = BigDecimal.ZERO;
            BigDecimal totalPatrimonio = BigDecimal.ZERO;

            for (Object[] r : resultados) {
                String tipoCuenta = (String) r[0];
                String categoria = (String) r[1];
                String codigo = (String) r[2];
                String nombre = (String) r[3];
                BigDecimal saldo = (BigDecimal) r[4];

                Map<String, Object> info = Map.of(
                        "codigo", codigo,
                        "nombre", nombre,
                        "saldo", saldo,
                        "tipo", tipoCuenta,
                        "categoria", categoria
                );

                if ("activo".equals(tipoCuenta)) {
                    if ("fijo".equals(categoria)) {
                        activosFijos.add(info);
                        totalActivosFijos = totalActivosFijos.add(saldo);
                    } else {
                        activosCirculantes.add(info);
                        totalActivosCirculantes = totalActivosCirculantes.add(saldo);
                    }
                } else if ("pasivo".equals(tipoCuenta)) {
                    if ("largo_plazo".equals(categoria)) {
                        pasivosLargoPlazo.add(info);
                        totalPasivosLargoplazo = totalPasivosLargoplazo.add(saldo);
                    } else {
                        pasivosCortoPlazo.add(info);
                        totalPasivosCortoplazo = totalPasivosCortoplazo.add(saldo);
                    }
                } else if ("patrimonio".equals(tipoCuenta)) {
                    patrimonio.add(info);
                    totalPatrimonio = totalPatrimonio.add(saldo);
                }
            }

            BigDecimal totalActivos = totalActivosCirculantes.add(totalActivosFijos);
            BigDecimal totalPasivos = totalPasivosCortoplazo.add(totalPasivosLargoplazo);
            BigDecimal totalPasivosPatrimonio = totalPasivos.add(totalPatrimonio);

            request.setAttribute("activosCirculantes", activosCirculantes);
            request.setAttribute("activosFijos", activosFijos);
            request.setAttribute("pasivosCortoPlazo", pasivosCortoPlazo);
            request.setAttribute("pasivosLargoPlazo", pasivosLargoPlazo);
            request.setAttribute("patrimonio", patrimonio);
            request.setAttribute("totalActivosCirculantes", totalActivosCirculantes);
            request.setAttribute("totalActivosFijos", totalActivosFijos);
            request.setAttribute("totalActivos", totalActivos);
            request.setAttribute("totalPasivosCortoplazo", totalPasivosCortoplazo);
            request.setAttribute("totalPasivosLargoplazo", totalPasivosLargoplazo);
            request.setAttribute("totalPasivos", totalPasivos);
            request.setAttribute("totalPatrimonio", totalPatrimonio);
            request.setAttribute("totalPasivosPatrimonio", totalPasivosPatrimonio);

        } finally { em.close(); }
    }

    private void generarEstadoResultados(HttpServletRequest request, Date fechaInicio, Date fechaFin) {
        EntityManager em = emf.createEntityManager();
        try {
            String jpqlIngresos =
                    "SELECT COALESCE(SUM(t.monto),0) FROM TransaccionesContables t " +
                            "WHERE t.fechaTransaccion BETWEEN :fi AND :ff " +
                            "AND (t.idCuentaHaber.tipoCuenta='ingreso' OR t.idCuentaHaber.codigoCuenta LIKE '4%')";

            String jpqlCostos =
                    "SELECT COALESCE(SUM(t.monto),0) FROM TransaccionesContables t " +
                            "WHERE t.fechaTransaccion BETWEEN :fi AND :ff " +
                            "AND (t.idCuentaDebe.tipoCuenta='costo' OR t.idCuentaDebe.codigoCuenta LIKE '5%')";

            String jpqlGastosOper =
                    "SELECT COALESCE(SUM(t.monto),0) FROM TransaccionesContables t " +
                            "WHERE t.fechaTransaccion BETWEEN :fi AND :ff " +
                            "AND (t.idCuentaDebe.tipoCuenta='gasto' AND t.idCuentaDebe.codigoCuenta LIKE '61%' AND t.idCuentaDebe.codigoCuenta <> '6103')";

            String jpqlGastosFin =
                    "SELECT COALESCE(SUM(t.monto),0) FROM TransaccionesContables t " +
                            "WHERE t.fechaTransaccion BETWEEN :fi AND :ff " +
                            "AND (t.idCuentaDebe.tipoCuenta='gasto' AND t.idCuentaDebe.codigoCuenta='6103')";

            BigDecimal totalIngresos = em.createQuery(jpqlIngresos, BigDecimal.class)
                    .setParameter("fi", fechaInicio).setParameter("ff", fechaFin).getSingleResult();
            BigDecimal totalCostos = em.createQuery(jpqlCostos, BigDecimal.class)
                    .setParameter("fi", fechaInicio).setParameter("ff", fechaFin).getSingleResult();
            BigDecimal totalGastosOperativos = em.createQuery(jpqlGastosOper, BigDecimal.class)
                    .setParameter("fi", fechaInicio).setParameter("ff", fechaFin).getSingleResult();
            BigDecimal totalGastosFinancieros = em.createQuery(jpqlGastosFin, BigDecimal.class)
                    .setParameter("fi", fechaInicio).setParameter("ff", fechaFin).getSingleResult();

            String jpqlDetalles =
                    "SELECT t FROM TransaccionesContables t " +
                            "WHERE t.fechaTransaccion BETWEEN :fi AND :ff " +
                            "AND (t.idCuentaHaber.tipoCuenta='ingreso' OR t.idCuentaDebe.tipoCuenta IN ('costo','gasto')) " +
                            "ORDER BY t.fechaTransaccion";

            List<TransaccionesContables> transacciones = em.createQuery(jpqlDetalles, TransaccionesContables.class)
                    .setParameter("fi", fechaInicio).setParameter("ff", fechaFin).getResultList();

            List<Map<String, Object>> ingresos = new ArrayList<>();
            List<Map<String, Object>> costos = new ArrayList<>();
            List<Map<String, Object>> gastosOperativos = new ArrayList<>();
            List<Map<String, Object>> gastosFinancieros = new ArrayList<>();

            for (TransaccionesContables t : transacciones) {
                String desc = Optional.ofNullable(t.getDescripcion()).orElse("");
                BigDecimal monto = nz(t.getMonto());
                Date fecha = t.getFechaTransaccion();
                String ref = Optional.ofNullable(t.getTipoTransaccion()).orElse("N/A");

                Map<String, Object> mov = new HashMap<>();
                mov.put("descripcion", desc);
                mov.put("monto", monto);
                mov.put("fecha", fecha);
                mov.put("referencia", ref);

                if (t.getIdCuentaHaber() != null &&
                        ("ingreso".equals(t.getIdCuentaHaber().getTipoCuenta())
                                || startsWith(t.getIdCuentaHaber().getCodigoCuenta(), "4"))) {
                    mov.put("tipo", "Ingreso");
                    ingresos.add(mov);
                } else if (t.getIdCuentaDebe() != null &&
                        ("costo".equals(t.getIdCuentaDebe().getTipoCuenta())
                                || startsWith(t.getIdCuentaDebe().getCodigoCuenta(), "5"))) {
                    mov.put("tipo", "Costo");
                    costos.add(mov);
                } else if (t.getIdCuentaDebe() != null && "gasto".equals(t.getIdCuentaDebe().getTipoCuenta())) {
                    if ("6103".equals(nzStr(t.getIdCuentaDebe().getCodigoCuenta()))) {
                        mov.put("tipo", "Gasto Financiero");
                        gastosFinancieros.add(mov);
                    } else {
                        mov.put("tipo", "Gasto Operativo");
                        gastosOperativos.add(mov);
                    }
                }
            }

            BigDecimal utilidadBruta = totalIngresos.subtract(totalCostos);
            BigDecimal utilidadOperativa = utilidadBruta.subtract(totalGastosOperativos);
            BigDecimal utilidadAntesImpuestos = utilidadOperativa.subtract(totalGastosFinancieros);
            BigDecimal utilidadNeta = utilidadAntesImpuestos; // (aquí sin impuestos)

            request.setAttribute("ingresos", ingresos);
            request.setAttribute("costos", costos);
            request.setAttribute("gastosOperativos", gastosOperativos);
            request.setAttribute("gastosFinancieros", gastosFinancieros);
            request.setAttribute("totalIngresos", totalIngresos);
            request.setAttribute("totalCostos", totalCostos);
            request.setAttribute("totalGastosOperativos", totalGastosOperativos);
            request.setAttribute("totalGastosFinancieros", totalGastosFinancieros);
            request.setAttribute("utilidadBruta", utilidadBruta);
            request.setAttribute("utilidadOperativa", utilidadOperativa);
            request.setAttribute("utilidadAntesImpuestos", utilidadAntesImpuestos);
            request.setAttribute("utilidadNeta", utilidadNeta);

        } finally { em.close(); }
    }

    private void generarFlujoEfectivo(HttpServletRequest request, Date fechaInicio, Date fechaFin) {
        EntityManager em = emf.createEntityManager();
        try {
            String jpql =
                    "SELECT t FROM TransaccionesContables t " +
                            "WHERE t.fechaTransaccion BETWEEN :fi AND :ff " +
                            "AND (t.idCuentaDebe.codigoCuenta LIKE '10%' OR t.idCuentaHaber.codigoCuenta LIKE '10%') " +
                            "ORDER BY t.fechaTransaccion";

            List<TransaccionesContables> transacciones = em.createQuery(jpql, TransaccionesContables.class)
                    .setParameter("fi", fechaInicio).setParameter("ff", fechaFin).getResultList();

            BigDecimal flujoOperativo = BigDecimal.ZERO;
            BigDecimal flujoInversion = BigDecimal.ZERO;
            BigDecimal flujoFinanciamiento = BigDecimal.ZERO;

            List<Map<String, Object>> operativos = new ArrayList<>();
            List<Map<String, Object>> inversiones = new ArrayList<>();
            List<Map<String, Object>> financiamientos = new ArrayList<>();

            for (TransaccionesContables t : transacciones) {
                String descripcion = Optional.ofNullable(t.getDescripcion()).orElse("").toLowerCase();
                String tipoTransaccion = t.getTipoTransaccion();
                boolean esEntrada = t.getIdCuentaDebe() != null &&
                        startsWith(t.getIdCuentaDebe().getCodigoCuenta(), "10");

                Map<String, Object> mov = new HashMap<>();
                mov.put("descripcion", t.getDescripcion());
                mov.put("monto", nz(t.getMonto()));
                mov.put("fecha", t.getFechaTransaccion());
                mov.put("tipo", tipoTransaccion);

                if (esFlujoOperativo(t, descripcion, tipoTransaccion)) {
                    if (esEntrada) {
                        flujoOperativo = flujoOperativo.add(nz(t.getMonto()));
                        mov.put("entrada", nz(t.getMonto()));
                        mov.put("salida", BigDecimal.ZERO);
                    } else {
                        flujoOperativo = flujoOperativo.subtract(nz(t.getMonto()));
                        mov.put("entrada", BigDecimal.ZERO);
                        mov.put("salida", nz(t.getMonto()));
                    }
                    mov.put("categoria", "Operativo");
                    operativos.add(mov);

                } else if (esFlujoInversion(t, descripcion, tipoTransaccion)) {
                    if (esEntrada) {
                        flujoInversion = flujoInversion.add(nz(t.getMonto()));
                        mov.put("entrada", nz(t.getMonto()));
                        mov.put("salida", BigDecimal.ZERO);
                    } else {
                        flujoInversion = flujoInversion.subtract(nz(t.getMonto()));
                        mov.put("entrada", BigDecimal.ZERO);
                        mov.put("salida", nz(t.getMonto()));
                    }
                    mov.put("categoria", "Inversión");
                    inversiones.add(mov);

                } else if (esFlujoFinanciamiento(t, descripcion, tipoTransaccion)) {
                    if (esEntrada) {
                        flujoFinanciamiento = flujoFinanciamiento.add(nz(t.getMonto()));
                        mov.put("entrada", nz(t.getMonto()));
                        mov.put("salida", BigDecimal.ZERO);
                    } else {
                        flujoFinanciamiento = flujoFinanciamiento.subtract(nz(t.getMonto()));
                        mov.put("entrada", BigDecimal.ZERO);
                        mov.put("salida", nz(t.getMonto()));
                    }
                    mov.put("categoria", "Financiamiento");
                    financiamientos.add(mov);
                }
            }

            BigDecimal flujoNeto = flujoOperativo.add(flujoInversion).add(flujoFinanciamiento);

            request.setAttribute("flujoOperativo", flujoOperativo);
            request.setAttribute("flujoInversion", flujoInversion);
            request.setAttribute("flujoFinanciamiento", flujoFinanciamiento);
            request.setAttribute("flujoNeto", flujoNeto);
            request.setAttribute("operativos", operativos);
            request.setAttribute("inversiones", inversiones);
            request.setAttribute("financiamientos", financiamientos);

        } finally { em.close(); }
    }

    private boolean esFlujoOperativo(TransaccionesContables t, String descripcion, String tipoTransaccion) {
        return (descripcion.contains("venta") || descripcion.contains("cobro") ||
                descripcion.contains("compra") || descripcion.contains("pago") ||
                "venta".equalsIgnoreCase(nzStr(tipoTransaccion)) ||
                "cobro".equalsIgnoreCase(nzStr(tipoTransaccion)) ||
                (t.getIdCuentaHaber() != null && startsWith(t.getIdCuentaHaber().getCodigoCuenta(), "4")) ||
                (t.getIdCuentaDebe() != null && startsWith(t.getIdCuentaDebe().getCodigoCuenta(), "5")) ||
                (t.getIdCuentaDebe() != null && startsWith(t.getIdCuentaDebe().getCodigoCuenta(), "61")));
    }

    private boolean esFlujoInversion(TransaccionesContables t, String descripcion, String tipoTransaccion) {
        return (descripcion.contains("activo fijo") || descripcion.contains("equipo") ||
                descripcion.contains("maquinaria") || descripcion.contains("inversion") ||
                descripcion.contains("terreno") || descripcion.contains("edificio") ||
                (t.getIdCuentaDebe() != null && startsWith(t.getIdCuentaDebe().getCodigoCuenta(), "11")) ||
                (t.getIdCuentaHaber() != null && startsWith(t.getIdCuentaHaber().getCodigoCuenta(), "11")));
    }

    private boolean esFlujoFinanciamiento(TransaccionesContables t, String descripcion, String tipoTransaccion) {
        return (descripcion.contains("prestamo") || descripcion.contains("credito") ||
                descripcion.contains("capital") || descripcion.contains("dividendo") ||
                descripcion.contains("empréstito") || descripcion.contains("financiamiento") ||
                (t.getIdCuentaDebe() != null && startsWith(t.getIdCuentaDebe().getCodigoCuenta(), "2")) ||
                (t.getIdCuentaHaber() != null && startsWith(t.getIdCuentaHaber().getCodigoCuenta(), "2")) ||
                (t.getIdCuentaHaber() != null && startsWith(t.getIdCuentaHaber().getCodigoCuenta(), "3")));
    }

    private void generarBalanceComprobacion(HttpServletRequest request, Date fechaCorte) {
        EntityManager em = emf.createEntityManager();
        try {
            List<CuentasContables> cuentas = em.createQuery(
                    "SELECT c FROM CuentasContables c", CuentasContables.class).getResultList();

            List<Map<String, Object>> balance = new ArrayList<>();
            BigDecimal totalDebe = BigDecimal.ZERO;
            BigDecimal totalHaber = BigDecimal.ZERO;

            for (CuentasContables cuenta : cuentas) {
                BigDecimal saldo = calcularSaldoCuentaOptimizado(em, cuenta, fechaCorte);
                if (saldo.compareTo(BigDecimal.ZERO) != 0) {
                    Map<String, Object> fila = new HashMap<>();
                    fila.put("codigo", cuenta.getCodigoCuenta());
                    fila.put("nombre", cuenta.getNombreCuenta());
                    fila.put("tipo", cuenta.getTipoCuenta());

                    boolean esNaturalDeudor = "activo".equals(cuenta.getTipoCuenta())
                            || "gasto".equals(cuenta.getTipoCuenta())
                            || "costo".equals(cuenta.getTipoCuenta());

                    if (esNaturalDeudor) {
                        if (saldo.compareTo(BigDecimal.ZERO) > 0) {
                            fila.put("debe", saldo);
                            fila.put("haber", BigDecimal.ZERO);
                            totalDebe = totalDebe.add(saldo);
                        } else {
                            fila.put("debe", BigDecimal.ZERO);
                            fila.put("haber", saldo.abs());
                            totalHaber = totalHaber.add(saldo.abs());
                        }
                    } else {
                        if (saldo.compareTo(BigDecimal.ZERO) > 0) {
                            fila.put("debe", BigDecimal.ZERO);
                            fila.put("haber", saldo);
                            totalHaber = totalHaber.add(saldo);
                        } else {
                            fila.put("debe", saldo.abs());
                            fila.put("haber", BigDecimal.ZERO);
                            totalDebe = totalDebe.add(saldo.abs());
                        }
                    }
                    balance.add(fila);
                }
            }

            request.setAttribute("balanceComprobacion", balance);
            request.setAttribute("totalDebe", totalDebe);
            request.setAttribute("totalHaber", totalHaber);
            request.setAttribute("diferencia", totalDebe.subtract(totalHaber));

        } finally { em.close(); }
    }

    private BigDecimal calcularSaldoCuentaOptimizado(EntityManager em, CuentasContables cuenta, Date fechaCorte) {
        try {
            if (cuenta.getSaldoActual() != null) return cuenta.getSaldoActual();

            String jpql =
                    "SELECT COALESCE(SUM(CASE WHEN t.idCuentaDebe.idCuenta = :id THEN t.monto ELSE 0 END),0) - " +
                            "COALESCE(SUM(CASE WHEN t.idCuentaHaber.idCuenta = :id THEN t.monto ELSE 0 END),0) " +
                            "FROM TransaccionesContables t " +
                            "WHERE (t.idCuentaDebe.idCuenta = :id OR t.idCuentaHaber.idCuenta = :id) " +
                            "AND t.fechaTransaccion <= :fc";

            BigDecimal saldoTrans = em.createQuery(jpql, BigDecimal.class)
                    .setParameter("id", cuenta.getIdCuenta())
                    .setParameter("fc", fechaCorte)
                    .getSingleResult();

            BigDecimal saldoInicial = Optional.ofNullable(cuenta.getSaldoInicial()).orElse(BigDecimal.ZERO);
            return saldoInicial.add(saldoTrans);

        } catch (Exception e) {
            e.printStackTrace();
            return BigDecimal.ZERO;
        }
    }

    private void generarRatiosFinancieros(HttpServletRequest request, Date fechaCorte) throws Exception {
        Map<String, Object> ratios = analisisService.calcularRatiosFinancieros(fechaCorte);
        request.setAttribute("ratiosDetallados", ratios);
    }

    private void generarAnalisisTendencias(HttpServletRequest request, Date fechaInicio, Date fechaFin, String periodo) {
        Map<String, Object> tendencias = new HashMap<>();

        Calendar cal = Calendar.getInstance();
        cal.setTime(fechaInicio);
        if ("mensual".equals(periodo)) cal.add(Calendar.MONTH, -1);
        else if ("trimestral".equals(periodo)) cal.add(Calendar.MONTH, -3);
        else cal.add(Calendar.YEAR, -1);
        Date fiAnt = cal.getTime();

        cal.setTime(fechaFin);
        if ("mensual".equals(periodo)) cal.add(Calendar.MONTH, -1);
        else if ("trimestral".equals(periodo)) cal.add(Calendar.MONTH, -3);
        else cal.add(Calendar.YEAR, -1);
        Date ffAnt = cal.getTime();

        BigDecimal ventasActual = calcularVentasPeriodo(fechaInicio, fechaFin);
        BigDecimal utilidadActual = calcularUtilidadPeriodo(fechaInicio, fechaFin);
        BigDecimal activosActual = obtenerSaldoPorTipo("activo", fechaFin);

        BigDecimal ventasAnterior = calcularVentasPeriodo(fiAnt, ffAnt);
        BigDecimal utilidadAnterior = calcularUtilidadPeriodo(fiAnt, ffAnt);
        BigDecimal activosAnterior = obtenerSaldoPorTipo("activo", ffAnt);

        if (ventasAnterior.compareTo(BigDecimal.ZERO) != 0) {
            BigDecimal var = ventasActual.subtract(ventasAnterior)
                    .divide(ventasAnterior, 4, RoundingMode.HALF_UP)
                    .multiply(new BigDecimal("100"));
            tendencias.put("variacionVentas", var);
            tendencias.put("tendenciaVentas", interpretarTendencia(var));
        } else {
            tendencias.put("variacionVentas", BigDecimal.ZERO);
            tendencias.put("tendenciaVentas", "SIN DATOS ANTERIORES");
        }

        if (utilidadAnterior.compareTo(BigDecimal.ZERO) != 0) {
            BigDecimal var = utilidadActual.subtract(utilidadAnterior)
                    .divide(utilidadAnterior, 4, RoundingMode.HALF_UP)
                    .multiply(new BigDecimal("100"));
            tendencias.put("variacionUtilidad", var);
            tendencias.put("tendenciaUtilidad", interpretarTendencia(var));
        } else {
            tendencias.put("variacionUtilidad", BigDecimal.ZERO);
            tendencias.put("tendenciaUtilidad", "SIN DATOS ANTERIORES");
        }

        if (activosAnterior.compareTo(BigDecimal.ZERO) != 0) {
            BigDecimal var = activosActual.subtract(activosAnterior)
                    .divide(activosAnterior, 4, RoundingMode.HALF_UP)
                    .multiply(new BigDecimal("100"));
            tendencias.put("variacionActivos", var);
        } else {
            tendencias.put("variacionActivos", BigDecimal.ZERO);
        }

        tendencias.put("ventasActual", ventasActual);
        tendencias.put("ventasAnterior", ventasAnterior);
        tendencias.put("utilidadActual", utilidadActual);
        tendencias.put("utilidadAnterior", utilidadAnterior);

        request.setAttribute("analisisTendencias", tendencias);
    }

    private void generarAlertasFinancieras(HttpServletRequest request, Date fechaCorte) throws Exception {
        Map<String, Object> ratios = analisisService.calcularRatiosFinancieros(fechaCorte);
        List<String> alertas = new ArrayList<>(analisisService.obtenerAlertasFinancieras(ratios));

        BigDecimal totalActivos = (BigDecimal) ratios.get("activoTotal");
        BigDecimal totalPasivos = (BigDecimal) ratios.get("pasivoTotal");
        BigDecimal utilidadNeta = (BigDecimal) ratios.get("utilidadNeta");

        if (totalActivos != null && totalPasivos != null && totalPasivos.compareTo(totalActivos) > 0) {
            alertas.add("🔴 ALERTA CRÍTICA: Pasivos mayores que activos - Situación de insolvencia");
        }
        if (utilidadNeta != null && utilidadNeta.compareTo(BigDecimal.ZERO) < 0) {
            alertas.add("🔴 ALERTA: Pérdidas acumuladas en el período");
        }

        request.setAttribute("alertasDetalladas", alertas);
        request.setAttribute("totalAlertas", alertas.size());
    }

    // ---------------- Auxiliares ----------------
    private BigDecimal calcularVentasPeriodo(Date inicio, Date fin) {
        EntityManager em = emf.createEntityManager();
        try {
            String jpql = "SELECT COALESCE(SUM(t.monto),0) FROM TransaccionesContables t " +
                    "WHERE t.fechaTransaccion BETWEEN :i AND :f " +
                    "AND (t.idCuentaHaber.tipoCuenta='ingreso' OR t.idCuentaHaber.codigoCuenta LIKE '4%')";
            return em.createQuery(jpql, BigDecimal.class)
                    .setParameter("i", inicio).setParameter("f", fin).getSingleResult();
        } catch (Exception e) {
            return BigDecimal.ZERO;
        } finally { em.close(); }
    }

    private BigDecimal calcularUtilidadPeriodo(Date inicio, Date fin) {
        EntityManager em = emf.createEntityManager();
        try {
            BigDecimal ventas = calcularVentasPeriodo(inicio, fin);

            String jpqlCostos = "SELECT COALESCE(SUM(t.monto),0) FROM TransaccionesContables t " +
                    "WHERE t.fechaTransaccion BETWEEN :i AND :f AND t.idCuentaDebe.tipoCuenta='costo'";
            String jpqlGastos = "SELECT COALESCE(SUM(t.monto),0) FROM TransaccionesContables t " +
                    "WHERE t.fechaTransaccion BETWEEN :i AND :f AND t.idCuentaDebe.tipoCuenta='gasto'";

            BigDecimal costos = em.createQuery(jpqlCostos, BigDecimal.class)
                    .setParameter("i", inicio).setParameter("f", fin).getSingleResult();
            BigDecimal gastos = em.createQuery(jpqlGastos, BigDecimal.class)
                    .setParameter("i", inicio).setParameter("f", fin).getSingleResult();

            return ventas.subtract(costos).subtract(gastos);
        } catch (Exception e) {
            return BigDecimal.ZERO;
        } finally { em.close(); }
    }

    private String interpretarTendencia(BigDecimal variacion) {
        if (variacion == null) return "SIN DATOS";
        if (variacion.compareTo(new BigDecimal("10")) > 0) return "🟢 FUERTE CRECIMIENTO";
        if (variacion.compareTo(new BigDecimal("5")) > 0)  return "🟡 CRECIMIENTO MODERADO";
        if (variacion.compareTo(new BigDecimal("-5")) >= 0) return "🟠 ESTABLE";
        if (variacion.compareTo(new BigDecimal("-10")) >= 0) return "🔴 DECLIVE MODERADO";
        return "🔴 FUERTE DECLIVE";
    }

    private BigDecimal obtenerSaldoPorTipo(String tipo, Date fechaCorte) {
        EntityManager em = emf.createEntityManager();
        try {
            String jpql = "SELECT COALESCE(SUM(CASE WHEN c.tipoCuenta = :tipo THEN " +
                    "(COALESCE(c.saldoInicial,0) + (SELECT COALESCE(SUM(CASE WHEN t.idCuentaDebe.idCuenta=c.idCuenta THEN t.monto ELSE 0 END),0) - " +
                    "COALESCE(SUM(CASE WHEN t.idCuentaHaber.idCuenta=c.idCuenta THEN t.monto ELSE 0 END),0) FROM TransaccionesContables t " +
                    "WHERE t.fechaTransaccion <= :fc)) ELSE 0 END),0) FROM CuentasContables c";
            return em.createQuery(jpql, BigDecimal.class)
                    .setParameter("tipo", tipo)
                    .setParameter("fc", fechaCorte)
                    .getSingleResult();
        } catch (Exception e) {
            return BigDecimal.ZERO;
        } finally { em.close(); }
    }

    private static boolean startsWith(String s, String prefix) {
        return (s != null) && s.startsWith(prefix);
    }

    private static String nzStr(String s) {
        return (s == null) ? "" : s;
    }

    private static BigDecimal nz(BigDecimal v) {
        return (v == null) ? BigDecimal.ZERO : v;
    }

    @Override
    public void destroy() {
        if (emf != null) emf.close();
    }
}