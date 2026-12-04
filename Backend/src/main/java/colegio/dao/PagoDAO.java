package colegio.dao;

import colegio.conexion.Conexion;
import colegio.model.DatosCobro;
import colegio.model.Pago;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class PagoDAO {

    public static final int CREADO = 1;
    public static final int DUPLICADO = 2;
    public static final int SIN_CUPO = 3;

    private static final String CONSULTA =
            "SELECT p.id_pago, p.id_estudiante, e.carnet, " +
                    "CONCAT(e.nombres, ' ', e.apellidos) AS estudiante, " +
                    "p.id_ciclo, ce.anio, p.concepto, p.mes, " +
                    "p.id_actividad, a.nombre AS actividad, " +
                    "p.monto, p.fecha_pago, u.username " +
                    "FROM pago p " +
                    "JOIN estudiante e ON e.id_estudiante = p.id_estudiante " +
                    "JOIN ciclo_escolar ce ON ce.id_ciclo = p.id_ciclo " +
                    "LEFT JOIN actividad_extra a ON a.id_actividad = p.id_actividad " +
                    "JOIN usuario u ON u.id_usuario = p.id_usuario ";

    public List<Pago> listar(String buscar, int pagina, int tamano)
            throws SQLException {

        List<Pago> pagos = new ArrayList<>();

        String sql = CONSULTA + filtro(buscar) +
                "ORDER BY p.fecha_pago DESC, p.id_pago DESC " +
                "LIMIT ? OFFSET ?";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            int posicion = colocarFiltro(ps, buscar);
            ps.setInt(posicion, tamano);
            ps.setInt(posicion + 1, (pagina - 1) * tamano);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    pagos.add(convertir(rs));
                }
            }
        }

        return pagos;
    }

    public int contar(String buscar) throws SQLException {

        String sql =
                "SELECT COUNT(*) FROM pago p " +
                        "JOIN estudiante e ON e.id_estudiante = p.id_estudiante " +
                        filtro(buscar);

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            colocarFiltro(ps, buscar);

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    // Inscripciones activas de ciclos abiertos, son las que pueden pagar
    public List<Map<String, Object>> listarInscripcionesPagables()
            throws SQLException {

        List<Map<String, Object>> lista = new ArrayList<>();

        String sql =
                "SELECT i.id_inscripcion, e.carnet, " +
                        "CONCAT(e.nombres, ' ', e.apellidos) AS estudiante, " +
                        "ce.anio, g.nombre AS grado, s.nombre AS seccion " +
                        "FROM inscripcion i " +
                        "JOIN estudiante e ON e.id_estudiante = i.id_estudiante " +
                        "JOIN ciclo_escolar ce ON ce.id_ciclo = i.id_ciclo " +
                        "JOIN seccion s ON s.id_seccion = i.id_seccion " +
                        "JOIN ciclo_grado cg ON cg.id_ciclo_grado = s.id_ciclo_grado " +
                        "JOIN grado g ON g.id_grado = cg.id_grado " +
                        "WHERE i.estado = 'ACTIVA' AND ce.estado <> 'CERRADO' " +
                        "ORDER BY ce.anio DESC, e.apellidos, e.nombres";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Map<String, Object> fila = new LinkedHashMap<>();

                fila.put("idInscripcion", rs.getInt("id_inscripcion"));
                fila.put("carnet", rs.getString("carnet"));
                fila.put("estudiante", rs.getString("estudiante"));
                fila.put("anio", rs.getInt("anio"));
                fila.put("grado", rs.getString("grado"));
                fila.put("seccion", rs.getString("seccion"));

                lista.add(fila);
            }
        }

        return lista;
    }

    public List<Map<String, Object>> listarActividadesActivas()
            throws SQLException {

        List<Map<String, Object>> lista = new ArrayList<>();

        String sql =
                "SELECT id_actividad, nombre, costo, cupo_total " +
                        "FROM actividad_extra WHERE activo = 1 ORDER BY nombre";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Map<String, Object> fila = new LinkedHashMap<>();

                fila.put("idActividad", rs.getInt("id_actividad"));
                fila.put("nombre", rs.getString("nombre"));
                fila.put("costo", rs.getBigDecimal("costo"));
                fila.put("cupoTotal", rs.getInt("cupo_total"));

                lista.add(fila);
            }
        }

        return lista;
    }

    public DatosCobro obtenerDatosCobro(int idInscripcion) throws SQLException {

        String sql =
                "SELECT i.id_estudiante, i.id_ciclo, ce.estado AS estado_ciclo, " +
                        "ce.fecha_inicio, ce.fecha_fin, i.estado AS estado_inscripcion, " +
                        "t.monto_inscripcion, t.monto_mensualidad " +
                        "FROM inscripcion i " +
                        "JOIN ciclo_escolar ce ON ce.id_ciclo = i.id_ciclo " +
                        "JOIN seccion s ON s.id_seccion = i.id_seccion " +
                        "JOIN ciclo_grado cg ON cg.id_ciclo_grado = s.id_ciclo_grado " +
                        "LEFT JOIN tarifa t ON t.id_grado = cg.id_grado " +
                        "AND t.id_ciclo = cg.id_ciclo " +
                        "WHERE i.id_inscripcion = ?";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idInscripcion);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new DatosCobro(
                            rs.getInt("id_estudiante"),
                            rs.getInt("id_ciclo"),
                            rs.getString("estado_ciclo"),
                            rs.getString("fecha_inicio"),
                            rs.getString("fecha_fin"),
                            rs.getString("estado_inscripcion"),
                            rs.getBigDecimal("monto_inscripcion"),
                            rs.getBigDecimal("monto_mensualidad")
                    );
                }
            }
        }

        return null;
    }

    // Devuelve CREADO, DUPLICADO o SIN_CUPO
    public int crear(int idEstudiante, int idCiclo, Integer idActividad,
                     int idUsuario, String concepto, Integer mes,
                     BigDecimal monto, int cupoActividad) throws SQLException {

        try (Connection con = Conexion.obtenerConexion()) {

            con.setAutoCommit(false);

            try {
                // Se bloquea al estudiante para que no se paguen dos veces a la vez
                bloquear(con, "SELECT id_estudiante FROM estudiante " +
                        "WHERE id_estudiante = ? FOR UPDATE", idEstudiante);

                if (existePago(con, idEstudiante, idCiclo, concepto, mes, idActividad)) {
                    con.rollback();
                    return DUPLICADO;
                }

                if (idActividad != null) {
                    bloquear(con, "SELECT id_actividad FROM actividad_extra " +
                            "WHERE id_actividad = ? FOR UPDATE", idActividad);

                    if (contarPagosActividad(con, idActividad, idCiclo) >= cupoActividad) {
                        con.rollback();
                        return SIN_CUPO;
                    }
                }

                String sql =
                        "INSERT INTO pago (id_estudiante, id_ciclo, id_actividad, " +
                                "id_usuario, concepto, mes, monto, fecha_pago) " +
                                "VALUES (?, ?, ?, ?, ?, ?, ?, CURDATE())";

                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setInt(1, idEstudiante);
                    ps.setInt(2, idCiclo);
                    ponerEntero(ps, 3, idActividad);
                    ps.setInt(4, idUsuario);
                    ps.setString(5, concepto);
                    ponerEntero(ps, 6, mes);
                    ps.setBigDecimal(7, monto);
                    ps.executeUpdate();
                }

                con.commit();
                return CREADO;

            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    private void bloquear(Connection con, String sql, int id) throws SQLException {

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeQuery().close();
        }
    }

    // <=> compara tambien cuando el valor es null
    private boolean existePago(Connection con, int idEstudiante, int idCiclo,
                               String concepto, Integer mes, Integer idActividad)
            throws SQLException {

        String sql =
                "SELECT 1 FROM pago WHERE id_estudiante = ? AND id_ciclo = ? " +
                        "AND concepto = ? AND mes <=> ? AND id_actividad <=> ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idEstudiante);
            ps.setInt(2, idCiclo);
            ps.setString(3, concepto);
            ponerEntero(ps, 4, mes);
            ponerEntero(ps, 5, idActividad);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private int contarPagosActividad(Connection con, int idActividad, int idCiclo)
            throws SQLException {

        String sql =
                "SELECT COUNT(*) FROM pago " +
                        "WHERE concepto = 'ACTIVIDAD' AND id_actividad = ? AND id_ciclo = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idActividad);
            ps.setInt(2, idCiclo);

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private String filtro(String buscar) {
        if (buscar == null || buscar.isEmpty()) {
            return "";
        }
        return "WHERE CONCAT(e.nombres, ' ', e.apellidos) LIKE ? OR e.carnet LIKE ? ";
    }

    private int colocarFiltro(PreparedStatement ps, String buscar)
            throws SQLException {

        if (buscar == null || buscar.isEmpty()) {
            return 1;
        }

        String patron = "%" + buscar + "%";
        ps.setString(1, patron);
        ps.setString(2, patron);
        return 3;
    }

    private void ponerEntero(PreparedStatement ps, int posicion, Integer valor)
            throws SQLException {

        if (valor == null) {
            ps.setNull(posicion, Types.INTEGER);
        } else {
            ps.setInt(posicion, valor);
        }
    }

    private Pago convertir(ResultSet rs) throws SQLException {

        int mes = rs.getInt("mes");
        Integer mesPago = rs.wasNull() ? null : mes;

        int actividad = rs.getInt("id_actividad");
        Integer idActividad = rs.wasNull() ? null : actividad;

        return new Pago(
                rs.getInt("id_pago"),
                rs.getInt("id_estudiante"),
                rs.getString("carnet"),
                rs.getString("estudiante"),
                rs.getInt("id_ciclo"),
                rs.getInt("anio"),
                rs.getString("concepto"),
                mesPago,
                idActividad,
                rs.getString("actividad"),
                rs.getBigDecimal("monto"),
                rs.getString("fecha_pago"),
                rs.getString("username")
        );
    }
}