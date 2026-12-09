package colegio.services;

import colegio.dao.ReporteDAO;
import colegio.dao.SolvenciaDAO;
import colegio.exception.DatosInvalidosException;
import colegio.model.DatosCuenta;
import colegio.model.EstadoCuenta;
import colegio.exception.NoEncontradoException;
import colegio.model.FilaPago;
import colegio.model.FilaSolvente;
import colegio.model.ResumenIngresos;
import colegio.model.ResumenPagos;
import colegio.util.ReportePdf;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ReporteService {

    private final ReporteDAO dao = new ReporteDAO();
    private final SolvenciaDAO solvenciaDao = new SolvenciaDAO();
    private final SolvenciaService solvenciaService = new SolvenciaService();

    public List<Map<String, Object>> listarGrados() throws SQLException {
        return dao.listarGrados();
    }

    public List<Map<String, Object>> listarSecciones() throws SQLException {
        return dao.listarSecciones();
    }

    public int contarSolventes(int idGrado, int idSeccion)
            throws SQLException, DatosInvalidosException {

        validarFiltros(idGrado, idSeccion);
        return solvenciaDao.contarParaReporte(idGrado, idSeccion);
    }

    public List<FilaSolvente> listarSolventes(int idGrado, int idSeccion,
                                              int pagina, int tamano)
            throws SQLException, DatosInvalidosException {

        validarFiltros(idGrado, idSeccion);

        List<FilaSolvente> filas = new ArrayList<>();

        for (DatosCuenta datos : solvenciaDao.listarParaReporte(
                idGrado, idSeccion, pagina, tamano)) {

            // Se usa el mismo calculo de saldo que ya tienen las solvencias
            filas.add(convertir(solvenciaService.calcular(datos)));
        }

        return filas;
    }

    // Todos los registros del filtro, sin paginar, para el PDF
    public List<FilaSolvente> listarTodosSolventes(int idGrado, int idSeccion)
            throws SQLException, DatosInvalidosException {

        return listarSolventes(idGrado, idSeccion, 1, Integer.MAX_VALUE);
    }

    public List<Map<String, Object>> listarEstudiantesConPagos() throws SQLException {
        return dao.listarEstudiantesConPagos();
    }

    public int contarPagos(int idEstudiante, String desde, String hasta, String concepto)
            throws SQLException, DatosInvalidosException {

        validarPagos(idEstudiante, desde, hasta, concepto);

        return dao.contarPagos(idEstudiante, leerFecha(desde), leerFecha(hasta), concepto);
    }

    public List<FilaPago> listarPagos(int idEstudiante, String desde, String hasta,
                                      String concepto, int pagina, int tamano)
            throws SQLException, DatosInvalidosException {

        validarPagos(idEstudiante, desde, hasta, concepto);

        return dao.listarPagos(idEstudiante, leerFecha(desde), leerFecha(hasta),
                concepto, pagina, tamano);
    }

    // Todos los pagos del filtro, sin paginar, para el PDF
    public List<FilaPago> listarTodosPagos(int idEstudiante, String desde, String hasta,
                                           String concepto)
            throws SQLException, DatosInvalidosException {

        return listarPagos(idEstudiante, desde, hasta, concepto, 1, Integer.MAX_VALUE);
    }

    // El saldo y el estado de cuenta solo se calculan al filtrar por un estudiante
    public ResumenPagos resumenPagos(int idEstudiante, String desde, String hasta,
                                     String concepto)
            throws SQLException, DatosInvalidosException, NoEncontradoException {

        validarPagos(idEstudiante, desde, hasta, concepto);

        BigDecimal totalPagado = dao.sumarPagos(
                idEstudiante, leerFecha(desde), leerFecha(hasta), concepto
        );

        if (idEstudiante == 0) {
            return new ResumenPagos(totalPagado, null, null);
        }

        String carnet = dao.buscarCarnet(idEstudiante);

        if (carnet == null) {
            throw new NoEncontradoException("Estudiante no encontrado");
        }

        BigDecimal saldo = BigDecimal.ZERO;
        int cuentas = 0;
        int sinTarifa = 0;

        for (DatosCuenta datos : solvenciaDao.listar(carnet, 1, 50)) {
            if (datos.getIdEstudiante() != idEstudiante) {
                continue;
            }

            EstadoCuenta cuenta = solvenciaService.calcular(datos);

            cuentas++;
            saldo = saldo.add(cuenta.getSaldo());

            if (cuenta.isSinTarifa()) {
                sinTarifa++;
            }
        }

        String estado = "SOLVENTE";

        if (cuentas == 0) {
            estado = "SIN INSCRIPCION ACTIVA";
        } else if (sinTarifa == cuentas) {
            estado = "SIN TARIFA";
        } else if (saldo.signum() > 0) {
            estado = "MOROSO";
        }

        return new ResumenPagos(totalPagado, saldo, estado);
    }

    // Los ingresos son todos los pagos de todos los estudiantes
    public int contarIngresos(String desde, String hasta, String concepto)
            throws SQLException, DatosInvalidosException {

        return contarPagos(0, desde, hasta, concepto);
    }

    public List<FilaPago> listarIngresos(String desde, String hasta, String concepto,
                                         int pagina, int tamano)
            throws SQLException, DatosInvalidosException {

        return listarPagos(0, desde, hasta, concepto, pagina, tamano);
    }

    public List<FilaPago> listarTodosIngresos(String desde, String hasta, String concepto)
            throws SQLException, DatosInvalidosException {

        return listarPagos(0, desde, hasta, concepto, 1, Integer.MAX_VALUE);
    }

    public ResumenIngresos resumenIngresos(String desde, String hasta, String concepto)
            throws SQLException, DatosInvalidosException {

        validarPagos(0, desde, hasta, concepto);

        Map<String, BigDecimal> porConcepto = dao.sumarPorConcepto(
                leerFecha(desde), leerFecha(hasta), concepto
        );

        BigDecimal inscripciones = porConcepto.getOrDefault("INSCRIPCION", BigDecimal.ZERO);
        BigDecimal mensualidades = porConcepto.getOrDefault("MENSUALIDAD", BigDecimal.ZERO);
        BigDecimal actividades = porConcepto.getOrDefault("ACTIVIDAD", BigDecimal.ZERO);

        BigDecimal total = inscripciones.add(mensualidades).add(actividades);

        return new ResumenIngresos(total, inscripciones, mensualidades, actividades);
    }

    // PDF con todos los ingresos que cumplen el filtro
    public byte[] pdfIngresos(String desde, String hasta, String concepto)
            throws SQLException, DatosInvalidosException, IOException {

        List<FilaPago> filas = listarTodosIngresos(desde, hasta, concepto);
        ResumenIngresos resumen = resumenIngresos(desde, hasta, concepto);

        String periodo = "Del: " + (blanco(desde) ? "inicio" : desde) +
                " Al: " + (blanco(hasta) ? "hoy" : hasta);

        Map<String, Object> parametros = new HashMap<>();
        parametros.put("COLEGIO", ReportePdf.NOMBRE_COLEGIO);
        parametros.put("TITULO", "Reporte de ingresos");
        parametros.put("FILTROS", periodo + " | Concepto: " +
                (blanco(concepto) ? "Todos" : concepto));
        parametros.put("GENERADO", fechaActual());
        parametros.put("TOTAL", resumen.getTotal());
        parametros.put("INSCRIPCIONES", resumen.getInscripciones());
        parametros.put("MENSUALIDADES", resumen.getMensualidades());
        parametros.put("ACTIVIDADES", resumen.getActividades());

        return ReportePdf.generar("reporte_ingresos", parametros, filas);
    }

    // PDF con todos los registros que cumplen el filtro
    public byte[] pdfSolventes(int idGrado, int idSeccion)
            throws SQLException, DatosInvalidosException, IOException {

        List<FilaSolvente> filas = listarTodosSolventes(idGrado, idSeccion);

        Map<String, Object> parametros = new HashMap<>();
        parametros.put("COLEGIO", ReportePdf.NOMBRE_COLEGIO);
        parametros.put("TITULO", "Reporte de alumnos solventes y morosos");
        parametros.put("FILTROS", "Grado: " + nombreGrado(idGrado) +
                " | Sección: " + nombreSeccion(idSeccion));
        parametros.put("GENERADO", fechaActual());

        return ReportePdf.generar("reporte_solventes_morosos", parametros, filas);
    }

    // PDF con todos los pagos que cumplen el filtro
    public byte[] pdfPagos(int idEstudiante, String desde, String hasta, String concepto)
            throws SQLException, DatosInvalidosException, NoEncontradoException, IOException {

        List<FilaPago> filas = listarTodosPagos(idEstudiante, desde, hasta, concepto);
        ResumenPagos resumen = resumenPagos(idEstudiante, desde, hasta, concepto);

        String periodo = "Del: " + (blanco(desde) ? "inicio" : desde) +
                " Al: " + (blanco(hasta) ? "hoy" : hasta);

        String conceptoTexto = blanco(concepto) ? "Todos" : concepto;

        Map<String, Object> parametros = new HashMap<>();
        parametros.put("COLEGIO", ReportePdf.NOMBRE_COLEGIO);
        parametros.put("TITULO", "Historial de pagos");
        parametros.put("FILTROS", "Estudiante: " + nombreEstudiante(idEstudiante) +
                " | " + periodo + " | Concepto: " + conceptoTexto);
        parametros.put("GENERADO", fechaActual());
        parametros.put("TOTAL_PAGADO", resumen.getTotalPagado());
        parametros.put("SALDO_PENDIENTE", resumen.getSaldoPendiente());
        parametros.put("ESTADO_CUENTA", resumen.getEstadoCuenta());

        return ReportePdf.generar("reporte_historial_pagos", parametros, filas);
    }

    private boolean blanco(String texto) {
        return texto == null || texto.isBlank();
    }

    private String nombreEstudiante(int idEstudiante) throws SQLException {

        if (idEstudiante == 0) {
            return "Todos";
        }

        for (Map<String, Object> e : dao.listarEstudiantesConPagos()) {
            if ((int) e.get("idEstudiante") == idEstudiante) {
                return e.get("nombre") + " (" + e.get("carnet") + ")";
            }
        }

        return "Todos";
    }

    private String fechaActual() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
    }

    private String nombreGrado(int idGrado) throws SQLException {

        if (idGrado == 0) {
            return "Todos";
        }

        for (Map<String, Object> grado : dao.listarGrados()) {
            if ((int) grado.get("idGrado") == idGrado) {
                return (String) grado.get("nombre");
            }
        }

        return "Todos";
    }

    private String nombreSeccion(int idSeccion) throws SQLException {

        if (idSeccion == 0) {
            return "Todas";
        }

        for (Map<String, Object> seccion : dao.listarSecciones()) {
            if ((int) seccion.get("idSeccion") == idSeccion) {
                return seccion.get("nombre") + " (" + seccion.get("anio") + ")";
            }
        }

        return "Todas";
    }

    private FilaSolvente convertir(EstadoCuenta cuenta) {

        String estado = "MOROSO";

        if (cuenta.isSinTarifa()) {
            estado = "SIN TARIFA";
        } else if (cuenta.isSolvente()) {
            estado = "SOLVENTE";
        }

        return new FilaSolvente(
                cuenta.getCarnet(), cuenta.getEstudiante(), cuenta.getGrado(),
                cuenta.getSeccion(), estado, cuenta.getMesesPendientes().size(),
                cuenta.getSaldo()
        );
    }

    private void validarFiltros(int idGrado, int idSeccion) throws DatosInvalidosException {

        if (idGrado < 0 || idSeccion < 0) {
            throw new DatosInvalidosException("Filtro invalido");
        }
    }

    private void validarPagos(int idEstudiante, String desde, String hasta, String concepto)
            throws DatosInvalidosException {

        if (idEstudiante < 0) {
            throw new DatosInvalidosException("Estudiante invalido");
        }

        LocalDate fechaDesde = leerFecha(desde);
        LocalDate fechaHasta = leerFecha(hasta);

        if (fechaDesde != null && fechaHasta != null && fechaDesde.isAfter(fechaHasta)) {
            throw new DatosInvalidosException(
                    "La fecha inicial no puede ser mayor que la fecha final"
            );
        }

        if (concepto != null && !concepto.isEmpty() && !concepto.equals("INSCRIPCION")
                && !concepto.equals("MENSUALIDAD") && !concepto.equals("ACTIVIDAD")) {
            throw new DatosInvalidosException("Concepto invalido");
        }
    }

    // Una fecha vacia significa sin limite
    private LocalDate leerFecha(String fecha) throws DatosInvalidosException {

        if (fecha == null || fecha.isBlank()) {
            return null;
        }

        try {
            return LocalDate.parse(fecha.trim());
        } catch (DateTimeParseException e) {
            throw new DatosInvalidosException("Fecha invalida");
        }
    }
}