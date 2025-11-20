package com.upec.proyecto.service;

import com.upec.proyecto.controllers.CuentasContablesJpaController;
import com.upec.proyecto.controllers.TransaccionesContablesJpaController;
import com.upec.proyecto.model.CuentasContables;
import com.upec.proyecto.model.TransaccionesContables;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

public class AnalisisFinancieroService {
    
    private final EntityManagerFactory emf;
    private final CuentasContablesJpaController cuentasController;
    private final TransaccionesContablesJpaController transaccionesController;
    
    public AnalisisFinancieroService(EntityManagerFactory emf) {
        this.emf = emf;
        this.cuentasController = new CuentasContablesJpaController(emf);
        this.transaccionesController = new TransaccionesContablesJpaController(emf);
    }
    
    public Map<String, Object> calcularRatiosFinancieros(Date fechaCorte) {
        Map<String, Object> ratios = new HashMap<>();
        
        try {
            // Obtener totales de cuentas
            BigDecimal activoCorriente = obtenerSaldoPorTipoYCategoria("activo", "circulante", fechaCorte);
            BigDecimal activoTotal = obtenerSaldoPorTipo("activo", fechaCorte);
            BigDecimal pasivoCorriente = obtenerSaldoPorTipoYCategoria("pasivo", "corto_plazo", fechaCorte);
            BigDecimal pasivoTotal = obtenerSaldoPorTipo("pasivo", fechaCorte);
            BigDecimal patrimonio = obtenerSaldoPorTipo("patrimonio", fechaCorte);
            BigDecimal inventario = obtenerSaldoCuentaEspecifica("1103", fechaCorte); // Inventario
            
            // Cálculo de resultados
            Map<String, Object> estadoResultados = calcularEstadoResultados(fechaCorte);
            BigDecimal ventasNetas = (BigDecimal) estadoResultados.getOrDefault("totalIngresos", BigDecimal.ZERO);
            BigDecimal costoVentas = (BigDecimal) estadoResultados.getOrDefault("totalCostos", BigDecimal.ZERO);
            BigDecimal utilidadBruta = (BigDecimal) estadoResultados.getOrDefault("utilidadBruta", BigDecimal.ZERO);
            BigDecimal utilidadNeta = (BigDecimal) estadoResultados.getOrDefault("utilidadNeta", BigDecimal.ZERO);
            
            // CÁLCULO DE RATIOS
            // Liquidez
            if (pasivoCorriente != null && pasivoCorriente.compareTo(BigDecimal.ZERO) != 0) {
                BigDecimal razonCorriente = activoCorriente.divide(pasivoCorriente, 4, RoundingMode.HALF_UP);
                ratios.put("razonCorriente", razonCorriente);
                ratios.put("interpretacionRazonCorriente", interpretarRazonCorriente(razonCorriente));
                
                BigDecimal pruebaAcida = (activoCorriente.subtract(inventario)).divide(pasivoCorriente, 4, RoundingMode.HALF_UP);
                ratios.put("pruebaAcida", pruebaAcida);
                ratios.put("interpretacionPruebaAcida", interpretarPruebaAcida(pruebaAcida));
            } else {
                ratios.put("razonCorriente", BigDecimal.ZERO);
                ratios.put("interpretacionRazonCorriente", "No hay pasivos corrientes para calcular");
            }
            
            // Endeudamiento
            if (activoTotal != null && activoTotal.compareTo(BigDecimal.ZERO) != 0) {
                BigDecimal endeudamientoTotal = pasivoTotal.divide(activoTotal, 4, RoundingMode.HALF_UP);
                ratios.put("endeudamientoTotal", endeudamientoTotal);
                ratios.put("interpretacionEndeudamiento", interpretarEndeudamiento(endeudamientoTotal));
                
                // Apalancamiento
                if (patrimonio != null && patrimonio.compareTo(BigDecimal.ZERO) != 0) {
                    BigDecimal apalancamiento = pasivoTotal.divide(patrimonio, 4, RoundingMode.HALF_UP);
                    ratios.put("apalancamiento", apalancamiento);
                }
            } else {
                ratios.put("endeudamientoTotal", BigDecimal.ZERO);
                ratios.put("interpretacionEndeudamiento", "No hay activos totales para calcular");
            }
            
            // Rentabilidad
            if (ventasNetas != null && ventasNetas.compareTo(BigDecimal.ZERO) != 0) {
                BigDecimal margenNeto = utilidadNeta.divide(ventasNetas, 4, RoundingMode.HALF_UP);
                ratios.put("margenNeto", margenNeto);
                ratios.put("interpretacionMargenNeto", interpretarMargenNeto(margenNeto));
                
                BigDecimal margenBruto = utilidadBruta.divide(ventasNetas, 4, RoundingMode.HALF_UP);
                ratios.put("margenBruto", margenBruto);
                ratios.put("interpretacionMargenBruto", interpretarMargenBruto(margenBruto));
            } else {
                ratios.put("margenNeto", BigDecimal.ZERO);
                ratios.put("interpretacionMargenNeto", "No hay ventas netas para calcular");
            }
            
            if (activoTotal != null && activoTotal.compareTo(BigDecimal.ZERO) != 0) {
                BigDecimal roa = utilidadNeta.divide(activoTotal, 4, RoundingMode.HALF_UP);
                ratios.put("roa", roa);
                ratios.put("interpretacionRoa", interpretarRoa(roa));
            } else {
                ratios.put("roa", BigDecimal.ZERO);
                ratios.put("interpretacionRoa", "No hay activos totales para calcular");
            }
            
            if (patrimonio != null && patrimonio.compareTo(BigDecimal.ZERO) != 0) {
                BigDecimal roe = utilidadNeta.divide(patrimonio, 4, RoundingMode.HALF_UP);
                ratios.put("roe", roe);
                ratios.put("interpretacionRoe", interpretarRoe(roe));
            } else {
                ratios.put("roe", BigDecimal.ZERO);
                ratios.put("interpretacionRoe", "No hay patrimonio para calcular");
            }
            
            // Eficiencia
            if (inventario != null && inventario.compareTo(BigDecimal.ZERO) != 0) {
                BigDecimal rotacionInventario = costoVentas.divide(inventario, 4, RoundingMode.HALF_UP);
                ratios.put("rotacionInventario", rotacionInventario);
                ratios.put("interpretacionRotacion", interpretarRotacionInventario(rotacionInventario));
            } else {
                ratios.put("rotacionInventario", BigDecimal.ZERO);
                ratios.put("interpretacionRotacion", "No hay inventario para calcular");
            }
            
            // Métricas adicionales
            ratios.put("activoCorriente", activoCorriente);
            ratios.put("pasivoCorriente", pasivoCorriente);
            ratios.put("activoTotal", activoTotal);
            ratios.put("pasivoTotal", pasivoTotal);
            ratios.put("patrimonio", patrimonio);
            ratios.put("ventasNetas", ventasNetas);
            ratios.put("utilidadNeta", utilidadNeta);
            
            ratios.put("estado", "success");
            
        } catch (Exception e) {
            e.printStackTrace();
            ratios.put("estado", "error");
            ratios.put("mensaje", "Error en cálculo de ratios: " + e.getMessage());
        }
        
        return ratios;
    }
    
    // MÉTODOS DE CÁLCULO DE SALDOS OPTIMIZADOS
    private BigDecimal obtenerSaldoPorTipoYCategoria(String tipo, String categoria, Date fechaCorte) {
        EntityManager em = emf.createEntityManager();
        try {
            String jpql = "SELECT COALESCE(SUM(" +
                         "CASE WHEN c.tipoCuenta = :tipo AND c.categoria = :categoria THEN " +
                         "(COALESCE(c.saldoInicial, 0) + " +
                         "(SELECT COALESCE(SUM(CASE WHEN t.idCuentaDebe.idCuenta = c.idCuenta THEN t.monto ELSE 0 END), 0) - " +
                         "COALESCE(SUM(CASE WHEN t.idCuentaHaber.idCuenta = c.idCuenta THEN t.monto ELSE 0 END), 0) " +
                         "FROM TransaccionesContables t WHERE t.fechaTransaccion <= :fechaCorte)) " +
                         "ELSE 0 END), 0) " +
                         "FROM CuentasContables c";
            
            TypedQuery<BigDecimal> query = em.createQuery(jpql, BigDecimal.class);
            query.setParameter("tipo", tipo);
            query.setParameter("categoria", categoria);
            query.setParameter("fechaCorte", fechaCorte);
            
            return query.getSingleResult();
        } catch (Exception e) {
            return BigDecimal.ZERO;
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }
    
    private BigDecimal obtenerSaldoPorTipo(String tipo, Date fechaCorte) {
        EntityManager em = emf.createEntityManager();
        try {
            String jpql = "SELECT COALESCE(SUM(" +
                         "CASE WHEN c.tipoCuenta = :tipo THEN " +
                         "(COALESCE(c.saldoInicial, 0) + " +
                         "(SELECT COALESCE(SUM(CASE WHEN t.idCuentaDebe.idCuenta = c.idCuenta THEN t.monto ELSE 0 END), 0) - " +
                         "COALESCE(SUM(CASE WHEN t.idCuentaHaber.idCuenta = c.idCuenta THEN t.monto ELSE 0 END), 0) " +
                         "FROM TransaccionesContables t WHERE t.fechaTransaccion <= :fechaCorte)) " +
                         "ELSE 0 END), 0) " +
                         "FROM CuentasContables c";
            
            TypedQuery<BigDecimal> query = em.createQuery(jpql, BigDecimal.class);
            query.setParameter("tipo", tipo);
            query.setParameter("fechaCorte", fechaCorte);
            
            return query.getSingleResult();
        } catch (Exception e) {
            return BigDecimal.ZERO;
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }
    
    private BigDecimal obtenerSaldoCuentaEspecifica(String codigoCuenta, Date fechaCorte) {
        EntityManager em = emf.createEntityManager();
        try {
            String jpql = "SELECT COALESCE(c.saldoInicial, 0) + " +
                         "(SELECT COALESCE(SUM(CASE WHEN t.idCuentaDebe.idCuenta = c.idCuenta THEN t.monto ELSE 0 END), 0) - " +
                         "COALESCE(SUM(CASE WHEN t.idCuentaHaber.idCuenta = c.idCuenta THEN t.monto ELSE 0 END), 0) " +
                         "FROM TransaccionesContables t WHERE t.fechaTransaccion <= :fechaCorte) " +
                         "FROM CuentasContables c " +
                         "WHERE c.codigoCuenta = :codigoCuenta";
            
            TypedQuery<BigDecimal> query = em.createQuery(jpql, BigDecimal.class);
            query.setParameter("codigoCuenta", codigoCuenta);
            query.setParameter("fechaCorte", fechaCorte);
            
            return query.getSingleResult();
        } catch (Exception e) {
            return BigDecimal.ZERO;
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }
    
    private Map<String, Object> calcularEstadoResultados(Date fechaCorte) {
        Map<String, Object> resultados = new HashMap<>();
        EntityManager em = emf.createEntityManager();
        
        try {
            // Consulta optimizada para transacciones hasta la fecha de corte
            String jpqlIngresos = "SELECT COALESCE(SUM(t.monto), 0) FROM TransaccionesContables t " +
                                 "WHERE t.fechaTransaccion <= :fechaCorte " +
                                 "AND t.idCuentaHaber.tipoCuenta = 'ingreso'";
            
            String jpqlCostos = "SELECT COALESCE(SUM(t.monto), 0) FROM TransaccionesContables t " +
                               "WHERE t.fechaTransaccion <= :fechaCorte " +
                               "AND t.idCuentaDebe.tipoCuenta = 'costo'";
            
            String jpqlGastos = "SELECT COALESCE(SUM(t.monto), 0) FROM TransaccionesContables t " +
                               "WHERE t.fechaTransaccion <= :fechaCorte " +
                               "AND t.idCuentaDebe.tipoCuenta = 'gasto'";
            
            TypedQuery<BigDecimal> queryIngresos = em.createQuery(jpqlIngresos, BigDecimal.class);
            queryIngresos.setParameter("fechaCorte", fechaCorte);
            BigDecimal totalIngresos = queryIngresos.getSingleResult();
            
            TypedQuery<BigDecimal> queryCostos = em.createQuery(jpqlCostos, BigDecimal.class);
            queryCostos.setParameter("fechaCorte", fechaCorte);
            BigDecimal totalCostos = queryCostos.getSingleResult();
            
            TypedQuery<BigDecimal> queryGastos = em.createQuery(jpqlGastos, BigDecimal.class);
            queryGastos.setParameter("fechaCorte", fechaCorte);
            BigDecimal totalGastos = queryGastos.getSingleResult();
            
            BigDecimal utilidadBruta = totalIngresos.subtract(totalCostos);
            BigDecimal utilidadNeta = utilidadBruta.subtract(totalGastos);
            
            resultados.put("totalIngresos", totalIngresos);
            resultados.put("totalCostos", totalCostos);
            resultados.put("totalGastos", totalGastos);
            resultados.put("utilidadBruta", utilidadBruta);
            resultados.put("utilidadNeta", utilidadNeta);
            
        } catch (Exception e) {
            resultados.put("totalIngresos", BigDecimal.ZERO);
            resultados.put("totalCostos", BigDecimal.ZERO);
            resultados.put("totalGastos", BigDecimal.ZERO);
            resultados.put("utilidadBruta", BigDecimal.ZERO);
            resultados.put("utilidadNeta", BigDecimal.ZERO);
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
        
        return resultados;
    }
    
    // MÉTODOS DE INTERPRETACIÓN MEJORADOS
    private String interpretarRazonCorriente(BigDecimal ratio) {
        if (ratio == null) return "No se pudo calcular";
        
        if (ratio.compareTo(new BigDecimal("2.0")) > 0) {
            return "🟢 EXCELENTE - Alta capacidad de pago a corto plazo";
        } else if (ratio.compareTo(new BigDecimal("1.5")) >= 0) {
            return "🟡 BUENO - Buena capacidad de pago";
        } else if (ratio.compareTo(new BigDecimal("1.0")) >= 0) {
            return "🟠 REGULAR - Capacidad limitada, requiere atención";
        } else {
            return "🔴 CRÍTICO - Posibles problemas de liquidez";
        }
    }
    
    private String interpretarPruebaAcida(BigDecimal ratio) {
        if (ratio == null) return "No se pudo calcular";
        
        if (ratio.compareTo(new BigDecimal("1.2")) > 0) {
            return "🟢 EXCELENTE - Liquidez inmediata sólida";
        } else if (ratio.compareTo(new BigDecimal("1.0")) >= 0) {
            return "🟡 BUENO - Liquidez adecuada";
        } else if (ratio.compareTo(new BigDecimal("0.8")) >= 0) {
            return "🟠 REGULAR - Liquidez limitada";
        } else {
            return "🔴 CRÍTICO - Baja liquidez inmediata";
        }
    }
    
    private String interpretarEndeudamiento(BigDecimal ratio) {
        if (ratio == null) return "No se pudo calcular";
        
        if (ratio.compareTo(new BigDecimal("0.4")) < 0) {
            return "🟢 BAJO - Poco apalancamiento, estructura conservadora";
        } else if (ratio.compareTo(new BigDecimal("0.6")) <= 0) {
            return "🟡 ÓPTIMO - Nivel de endeudamiento adecuado";
        } else if (ratio.compareTo(new BigDecimal("0.8")) <= 0) {
            return "🟠 ALTO - Endeudamiento elevado, requiere monitoreo";
        } else {
            return "🔴 CRÍTICO - Endeudamiento muy alto, alto riesgo";
        }
    }
    
    private String interpretarMargenNeto(BigDecimal ratio) {
        if (ratio == null) return "No se pudo calcular";
        
        if (ratio.compareTo(new BigDecimal("0.15")) > 0) {
            return "🟢 EXCELENTE - Alta rentabilidad";
        } else if (ratio.compareTo(new BigDecimal("0.10")) >= 0) {
            return "🟡 BUENO - Rentabilidad adecuada";
        } else if (ratio.compareTo(new BigDecimal("0.05")) >= 0) {
            return "🟠 REGULAR - Rentabilidad moderada";
        } else if (ratio.compareTo(new BigDecimal("0.0")) >= 0) {
            return "🔴 BAJA - Rentabilidad insuficiente";
        } else {
            return "🔴 PÉRDIDA - Empresa en números rojos";
        }
    }
    
    private String interpretarMargenBruto(BigDecimal ratio) {
        if (ratio == null) return "No se pudo calcular";
        
        if (ratio.compareTo(new BigDecimal("0.40")) > 0) {
            return "🟢 EXCELENTE - Alta rentabilidad operativa";
        } else if (ratio.compareTo(new BigDecimal("0.30")) >= 0) {
            return "🟡 BUENO - Rentabilidad operativa adecuada";
        } else if (ratio.compareTo(new BigDecimal("0.20")) >= 0) {
            return "🟠 REGULAR - Rentabilidad operativa moderada";
        } else {
            return "🔴 BAJA - Baja rentabilidad operativa";
        }
    }
    
    private String interpretarRoa(BigDecimal ratio) {
        if (ratio == null) return "No se pudo calcular";
        
        if (ratio.compareTo(new BigDecimal("0.10")) > 0) {
            return "🟢 EXCELENTE - Alta eficiencia en uso de activos";
        } else if (ratio.compareTo(new BigDecimal("0.05")) >= 0) {
            return "🟡 BUENO - Eficiencia adecuada";
        } else if (ratio.compareTo(new BigDecimal("0.02")) >= 0) {
            return "🟠 REGULAR - Eficiencia moderada";
        } else {
            return "🔴 BAJA - Baja eficiencia en uso de activos";
        }
    }
    
    private String interpretarRoe(BigDecimal ratio) {
        if (ratio == null) return "No se pudo calcular";
        
        if (ratio.compareTo(new BigDecimal("0.20")) > 0) {
            return "🟢 EXCELENTE - Alta rentabilidad para accionistas";
        } else if (ratio.compareTo(new BigDecimal("0.15")) >= 0) {
            return "🟡 BUENO - Rentabilidad adecuada";
        } else if (ratio.compareTo(new BigDecimal("0.08")) >= 0) {
            return "🟠 REGULAR - Rentabilidad moderada";
        } else {
            return "🔴 BAJA - Baja rentabilidad para accionistas";
        }
    }
    
    private String interpretarRotacionInventario(BigDecimal ratio) {
        if (ratio == null) return "No se pudo calcular";
        
        if (ratio.compareTo(new BigDecimal("8.0")) > 0) {
            return "🟢 EXCELENTE - Alta eficiencia en gestión de inventarios";
        } else if (ratio.compareTo(new BigDecimal("4.0")) >= 0) {
            return "🟡 BUENO - Eficiencia adecuada";
        } else if (ratio.compareTo(new BigDecimal("2.0")) >= 0) {
            return "🟠 REGULAR - Eficiencia moderada";
        } else {
            return "🔴 BAJA - Baja rotación, inventarios lentos";
        }
    }
    
    // MÉTODO PARA OBTENER ALERTAS FINANCIERAS
    public List<String> obtenerAlertasFinancieras(Map<String, Object> ratios) {
        List<String> alertas = new ArrayList<>();
        
        try {
            BigDecimal razonCorriente = (BigDecimal) ratios.get("razonCorriente");
            BigDecimal endeudamiento = (BigDecimal) ratios.get("endeudamientoTotal");
            BigDecimal margenNeto = (BigDecimal) ratios.get("margenNeto");
            BigDecimal utilidadNeta = (BigDecimal) ratios.get("utilidadNeta");
            
            if (razonCorriente != null && razonCorriente.compareTo(new BigDecimal("1.0")) < 0) {
                alertas.add("🔴 ALERTA: Razón corriente por debajo de 1.0 - Riesgo de liquidez");
            }
            
            if (endeudamiento != null && endeudamiento.compareTo(new BigDecimal("0.7")) > 0) {
                alertas.add("🔴 ALERTA: Endeudamiento superior al 70% - Alto apalancamiento");
            }
            
            if (margenNeto != null && margenNeto.compareTo(BigDecimal.ZERO) < 0) {
                alertas.add("🔴 ALERTA: Margen neto negativo - Empresa en pérdidas");
            }
            
            if (utilidadNeta != null && utilidadNeta.compareTo(BigDecimal.ZERO) < 0) {
                alertas.add("🔴 ALERTA: Utilidad neta negativa - Pérdidas en el período");
            }
            
            if (alertas.isEmpty()) {
                alertas.add("🟢 SITUACIÓN: Estado financiero estable");
            }
            
        } catch (Exception e) {
            alertas.add("⚠️ ADVERTENCIA: No se pudieron calcular todas las alertas");
        }
        
        return alertas;
    }

    public BigDecimal calcularVentasPeriodo(Date fechaInicioMes, Date fechaFinMes) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    public BigDecimal calcularCostosYGastosPeriodo(Date fechaInicioMes, Date fechaFinMes) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
}
