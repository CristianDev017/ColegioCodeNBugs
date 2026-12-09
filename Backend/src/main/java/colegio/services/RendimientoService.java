package colegio.services;

import colegio.dao.RendimientoDAO;
import colegio.dao.ReporteDAO;
import colegio.exception.DatosInvalidosException;
import colegio.model.FilaRendimiento;
import colegio.model.Promedio;
import colegio.model.ResumenRendimiento;
import colegio.util.ReportePdf;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class RendimientoService {

    // Nota minima para aprobar un curso, sobre 100
    public static final int NOTA_MINIMA = 61;

    private final RendimientoDAO dao = new RendimientoDAO();
    private final ReporteDAO reporteDao = new ReporteDAO();

    public Map<String, Object> filtros() throws SQLException {

        Map<String, Object> filtros = new HashMap<>();
        filtros.put("ciclos", dao.listarCiclos());
        filtros.put("grados", reporteDao.listarGrados());
        filtros.put("secciones", reporteDao.listarSecciones());
        filtros.put("cursos", dao.listarCursos());

        return filtros;
    }

    public List<FilaRendimiento> listarTodos(int idCiclo, int idGrado, int idSeccion,
                                             int idCurso)
            throws SQLException, DatosInvalidosException {

        if (idCiclo < 0 || idGrado < 0 || idSeccion < 0 || idCurso < 0) {
            throw new DatosInvalidosException("Filtro invalido");
        }

        return dao.listar(idCiclo, idGrado, idSeccion, idCurso, NOTA_MINIMA);
    }

    // Parte de la lista completa que corresponde a la pagina pedida
    public List<FilaRendimiento> pagina(List<FilaRendimiento> todas, int pagina, int tamano) {

        int inicio = Math.min((pagina - 1) * tamano, todas.size());
        int fin = Math.min(inicio + tamano, todas.size());

        return todas.subList(inicio, fin);
    }

    public ResumenRendimiento resumen(List<FilaRendimiento> filas) {

        BigDecimal suma = BigDecimal.ZERO;
        int aprobados = 0;

        Map<String, BigDecimal[]> cursos = new LinkedHashMap<>();
        Map<String, BigDecimal[]> alumnos = new LinkedHashMap<>();

        for (FilaRendimiento f : filas) {
            suma = suma.add(f.getNota());

            if (f.getEstado().equals("Aprobado")) {
                aprobados++;
            }

            acumular(cursos, f.getCurso(), f.getNota());
            acumular(alumnos, f.getEstudiante() + " (" + f.getCarnet() + ")", f.getNota());
        }

        BigDecimal general = filas.isEmpty() ? BigDecimal.ZERO :
                suma.divide(new BigDecimal(filas.size()), 2, RoundingMode.HALF_UP);

        List<Promedio> porCurso = promedios(cursos);
        List<Promedio> mejores = promedios(alumnos);

        List<Promedio> dificiles = new ArrayList<>(porCurso);
        dificiles.sort(Comparator.comparing(Promedio::getPromedio));

        mejores.sort(Comparator.comparing(Promedio::getPromedio).reversed());

        return new ResumenRendimiento(
                general, aprobados, filas.size() - aprobados, porCurso,
                dificiles.subList(0, Math.min(3, dificiles.size())),
                mejores.subList(0, Math.min(5, mejores.size()))
        );
    }

    public byte[] pdf(int idCiclo, int idGrado, int idSeccion, int idCurso)
            throws SQLException, DatosInvalidosException, IOException {

        List<FilaRendimiento> filas = listarTodos(idCiclo, idGrado, idSeccion, idCurso);
        ResumenRendimiento r = resumen(filas);

        String texto = "Promedio general: " + r.getPromedioGeneral() +
                "   Aprobados: " + r.getAprobados() + "   Reprobados: " + r.getReprobados() +
                "\n\nPromedio por curso:\n" + lineas(r.getPorCurso()) +
                "\nCursos mas dificiles:\n" + lineas(r.getMasDificiles()) +
                "\nMejores promedios:\n" + lineas(r.getMejoresPromedios());

        Map<String, Object> parametros = new HashMap<>();
        parametros.put("COLEGIO", ReportePdf.NOMBRE_COLEGIO);
        parametros.put("TITULO", "Reporte de rendimiento academico");
        parametros.put("FILTROS", "Ciclo: " + nombre(reporteDao, "ciclo", idCiclo) +
                " | Grado: " + nombre(reporteDao, "grado", idGrado) +
                " | Seccion: " + nombre(reporteDao, "seccion", idSeccion) +
                " | Curso: " + nombre(reporteDao, "curso", idCurso) +
                " | Nota minima: " + NOTA_MINIMA);
        parametros.put("GENERADO", LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
        parametros.put("RESUMEN", texto);

        return ReportePdf.generar("reporte_rendimiento", parametros, filas);
    }

    private void acumular(Map<String, BigDecimal[]> mapa, String clave, BigDecimal nota) {

        BigDecimal[] dato = mapa.computeIfAbsent(clave,
                k -> new BigDecimal[]{BigDecimal.ZERO, BigDecimal.ZERO});

        dato[0] = dato[0].add(nota);
        dato[1] = dato[1].add(BigDecimal.ONE);
    }

    private List<Promedio> promedios(Map<String, BigDecimal[]> mapa) {

        List<Promedio> lista = new ArrayList<>();

        for (Map.Entry<String, BigDecimal[]> e : mapa.entrySet()) {
            lista.add(new Promedio(e.getKey(),
                    e.getValue()[0].divide(e.getValue()[1], 2, RoundingMode.HALF_UP)));
        }

        return lista;
    }

    private String lineas(List<Promedio> lista) {

        if (lista.isEmpty()) {
            return "Sin datos\n";
        }

        StringBuilder texto = new StringBuilder();

        for (Promedio p : lista) {
            texto.append(p.getNombre()).append(": ").append(p.getPromedio()).append("\n");
        }

        return texto.toString();
    }

    // Texto del filtro para el PDF, Todos si no se filtro
    private String nombre(ReporteDAO reporte, String tipo, int id) throws SQLException {

        if (id == 0) {
            return "Todos";
        }

        if (tipo.equals("ciclo")) {
            for (Map<String, Object> c : dao.listarCiclos()) {
                if ((int) c.get("idCiclo") == id) {
                    return String.valueOf(c.get("anio"));
                }
            }
        } else if (tipo.equals("grado")) {
            for (Map<String, Object> g : reporte.listarGrados()) {
                if ((int) g.get("idGrado") == id) {
                    return (String) g.get("nombre");
                }
            }
        } else if (tipo.equals("seccion")) {
            for (Map<String, Object> s : reporte.listarSecciones()) {
                if ((int) s.get("idSeccion") == id) {
                    return s.get("nombre") + " (" + s.get("anio") + ")";
                }
            }
        } else {
            for (Map<String, Object> c : dao.listarCursos()) {
                if ((int) c.get("idCurso") == id) {
                    return (String) c.get("nombre");
                }
            }
        }

        return "Todos";
    }
}
