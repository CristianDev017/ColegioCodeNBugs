package colegio.dao;

import colegio.conexion.Conexion;
import colegio.model.FilaPago;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ReporteDAO {

    private static final String[] MESES = {
            "enero", "febrero", "marzo", "abril", "mayo", "junio", "julio",
            "agosto", "septiembre", "octubre", "noviembre", "diciembre"
    };

    private static final String DESDE_PAGOS =
            "FROM pago p " +
                    "JOIN estudiante e ON e.id_estudiante = p.id_estudiante " +
                    "JOIN ciclo_escolar ce ON ce.id_ciclo = p.id_ciclo " +
                    "LEFT JOIN actividad_extra a ON a.id_actividad = p.id_actividad " +
                    "JOIN usuario u ON u.id_usuario = p.id_usuario ";

    public List<Map<String, Object>> listarGrados() throws SQLException {

        List<Map<String, Object>> lista = new ArrayList<>();

        String sql = "SELECT id_grado, nombre FROM grado ORDER BY nombre";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Map<String, Object> fila = new LinkedHashMap<>();

                fila.put("idGrado", rs.getInt("id_grado"));
                fila.put("nombre", rs.getString("nombre"));

                lista.add(fila);
            }
        }

        return lista;
    }

    public List<Map<String, Object>> listarSecciones() throws SQLException {

        List<Map<String, Object>> lista = new ArrayList<>();

        String sql =
                "SELECT s.id_seccion, s.nombre, cg.id_grado, ce.anio " +
                        "FROM seccion s " +
                        "JOIN ciclo_grado cg ON cg.id_ciclo_grado = s.id_ciclo_grado " +
                        "JOIN ciclo_escolar ce ON ce.id_ciclo = cg.id_ciclo " +
                        "ORDER BY ce.anio DESC, s.nombre";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Map<String, Object> fila = new LinkedHashMap<>();

                fila.put("idSeccion", rs.getInt("id_seccion"));
                fila.put("nombre", rs.getString("nombre"));
                fila.put("idGrado", rs.getInt("id_grado"));
                fila.put("anio", rs.getInt("anio"));

                lista.add(fila);
            }
        }

        return lista;
    }

    // Estudiantes que tienen al menos un pago, para el filtro
    public List<Map<String, Object>> listarEstudiantesConPagos() throws SQLException {

        List<Map<String, Object>> lista = new ArrayList<>();

        String sql =
                "SELECT DISTINCT e.id_estudiante, e.carnet, " +
                        "CONCAT(e.nombres, ' ', e.apellidos) AS nombre, " +
                        "e.apellidos, e.nombres " +
                        "FROM pago p " +
                        "JOIN estudiante e ON e.id_estudiante = p.id_estudiante " +
                        "ORDER BY e.apellidos, e.nombres";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Map<String, Object> fila = new LinkedHashMap<>();

                fila.put("idEstudiante", rs.getInt("id_estudiante"));
                fila.put("carnet", rs.getString("carnet"));
                fila.put("nombre", rs.getString("nombre"));

                lista.add(fila);
            }
        }

        return lista;
    }

    // Devuelve null si el estudiante no existe
    public String buscarCarnet(int idEstudiante) throws SQLException {

        String sql = "SELECT carnet FROM estudiante WHERE id_estudiante = ?";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idEstudiante);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString(1);
                }
            }
        }

        return null;
    }

    // desde y hasta pueden ser null, concepto vacio significa todos
    public List<FilaPago> listarPagos(int idEstudiante, LocalDate desde, LocalDate hasta,
                                      String concepto, int pagina, int tamano)
            throws SQLException {

        List<FilaPago> lista = new ArrayList<>();

        String sql =
                "SELECT e.carnet, CONCAT(e.nombres, ' ', e.apellidos) AS estudiante, " +
                        "p.fecha_pago, p.concepto, p.mes, ce.anio, " +
                        "a.nombre AS actividad, p.monto, u.username " +
                        DESDE_PAGOS + filtroPagos(idEstudiante, desde, hasta, concepto) +
                        "ORDER BY p.fecha_pago DESC, p.id_pago DESC LIMIT ? OFFSET ?";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            int posicion = colocarFiltroPagos(ps, idEstudiante, desde, hasta, concepto);
            ps.setInt(posicion, tamano);
            ps.setInt(posicion + 1, (pagina - 1) * tamano);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int mes = rs.getInt("mes");
                    boolean sinMes = rs.wasNull();

                    lista.add(new FilaPago(
                            rs.getString("carnet"),
                            rs.getString("estudiante"),
                            rs.getString("fecha_pago"),
                            rs.getString("concepto"),
                            describirPago(rs.getString("concepto"), sinMes ? 0 : mes,
                                    rs.getInt("anio"), rs.getString("actividad")),
                            rs.getBigDecimal("monto"),
                            rs.getString("username")
                    ));
                }
            }
        }

        return lista;
    }

    public int contarPagos(int idEstudiante, LocalDate desde, LocalDate hasta,
                           String concepto) throws SQLException {

        String sql =
                "SELECT COUNT(*) " + DESDE_PAGOS +
                        filtroPagos(idEstudiante, desde, hasta, concepto);

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            colocarFiltroPagos(ps, idEstudiante, desde, hasta, concepto);

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    public BigDecimal sumarPagos(int idEstudiante, LocalDate desde, LocalDate hasta,
                                 String concepto) throws SQLException {

        String sql =
                "SELECT COALESCE(SUM(p.monto), 0) " + DESDE_PAGOS +
                        filtroPagos(idEstudiante, desde, hasta, concepto);

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            colocarFiltroPagos(ps, idEstudiante, desde, hasta, concepto);

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getBigDecimal(1);
            }
        }
    }

    // Total por concepto de los pagos que cumplen el filtro
    public Map<String, BigDecimal> sumarPorConcepto(LocalDate desde, LocalDate hasta,
                                                    String concepto) throws SQLException {

        Map<String, BigDecimal> totales = new LinkedHashMap<>();

        String sql =
                "SELECT p.concepto, COALESCE(SUM(p.monto), 0) " + DESDE_PAGOS +
                        filtroPagos(0, desde, hasta, concepto) + "GROUP BY p.concepto";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            colocarFiltroPagos(ps, 0, desde, hasta, concepto);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    totales.put(rs.getString(1), rs.getBigDecimal(2));
                }
            }
        }

        return totales;
    }

    private String describirPago(String concepto, int mes, int anio, String actividad) {

        if (concepto.equals("MENSUALIDAD") && mes >= 1 && mes <= 12) {
            return "Mensualidad de " + MESES[mes - 1] + " " + anio;
        }

        if (concepto.equals("INSCRIPCION")) {
            return "Inscripción " + anio;
        }

        if (concepto.equals("ACTIVIDAD") && actividad != null) {
            return actividad;
        }

        return "";
    }

    private String filtroPagos(int idEstudiante, LocalDate desde, LocalDate hasta,
                               String concepto) {

        String condicion = "WHERE 1 = 1 ";

        if (idEstudiante > 0) {
            condicion += "AND p.id_estudiante = ? ";
        }

        if (desde != null) {
            condicion += "AND DATE(p.fecha_pago) >= ? ";
        }

        if (hasta != null) {
            condicion += "AND DATE(p.fecha_pago) <= ? ";
        }

        if (concepto != null && !concepto.isEmpty()) {
            condicion += "AND p.concepto = ? ";
        }

        return condicion;
    }

    private int colocarFiltroPagos(PreparedStatement ps, int idEstudiante, LocalDate desde,
                                   LocalDate hasta, String concepto) throws SQLException {

        int posicion = 1;

        if (idEstudiante > 0) {
            ps.setInt(posicion++, idEstudiante);
        }

        if (desde != null) {
            ps.setDate(posicion++, Date.valueOf(desde));
        }

        if (hasta != null) {
            ps.setDate(posicion++, Date.valueOf(hasta));
        }

        if (concepto != null && !concepto.isEmpty()) {
            ps.setString(posicion++, concepto);
        }

        return posicion;
    }
}