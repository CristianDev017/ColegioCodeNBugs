package colegio.dao;

import colegio.conexion.Conexion;
import colegio.model.Inscripcion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class InscripcionDAO {

    private static final String CONSULTA =
            "SELECT i.id_inscripcion, i.id_estudiante, e.carnet, " +
                    "CONCAT(e.nombres, ' ', e.apellidos) AS estudiante, " +
                    "i.id_ciclo, ce.anio, ce.estado AS estado_ciclo, " +
                    "i.id_seccion, s.nombre AS seccion, " +
                    "g.nombre AS grado, n.nombre AS nivel, " +
                    "ca.nombre AS carrera, " +
                    "i.fecha_inscripcion, i.estado " +
                    "FROM inscripcion i " +
                    "JOIN estudiante e ON e.id_estudiante = i.id_estudiante " +
                    "JOIN ciclo_escolar ce ON ce.id_ciclo = i.id_ciclo " +
                    "JOIN seccion s ON s.id_seccion = i.id_seccion " +
                    "JOIN ciclo_grado cg ON cg.id_ciclo_grado = s.id_ciclo_grado " +
                    "JOIN grado g ON g.id_grado = cg.id_grado " +
                    "JOIN nivel n ON n.id_nivel = g.id_nivel " +
                    "LEFT JOIN carrera ca ON ca.id_carrera = g.id_carrera ";

    public List<Inscripcion> listar(String buscar, int pagina, int tamano)
            throws SQLException {

        List<Inscripcion> inscripciones = new ArrayList<>();

        String sql = CONSULTA + filtro(buscar) +
                "ORDER BY ce.anio DESC, i.id_inscripcion DESC " +
                "LIMIT ? OFFSET ?";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            int posicion = colocarFiltro(ps, buscar);
            ps.setInt(posicion, tamano);
            ps.setInt(posicion + 1, (pagina - 1) * tamano);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    inscripciones.add(convertir(rs));
                }
            }
        }

        return inscripciones;
    }

    public int contar(String buscar) throws SQLException {

        String sql =
                "SELECT COUNT(*) FROM inscripcion i " +
                        "JOIN estudiante e ON e.id_estudiante = i.id_estudiante " +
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

    public Inscripcion buscarPorId(int id) throws SQLException {

        String sql = CONSULTA + "WHERE i.id_inscripcion = ?";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return convertir(rs);
                }
            }
        }

        return null;
    }

    public List<Map<String, Object>> listarSeccionesDisponibles()
            throws SQLException {

        List<Map<String, Object>> opciones = new ArrayList<>();

        String sql =
                "SELECT s.id_seccion, ce.anio, g.nombre AS grado, " +
                        "n.nombre AS nivel, ca.nombre AS carrera, " +
                        "s.nombre AS seccion, s.cupo, " +
                        "(SELECT COUNT(*) FROM inscripcion i " +
                        "WHERE i.id_seccion = s.id_seccion " +
                        "AND i.estado = 'ACTIVA') AS inscritos " +
                        "FROM seccion s " +
                        "JOIN ciclo_grado cg ON cg.id_ciclo_grado = s.id_ciclo_grado " +
                        "JOIN ciclo_escolar ce ON ce.id_ciclo = cg.id_ciclo " +
                        "JOIN grado g ON g.id_grado = cg.id_grado " +
                        "JOIN nivel n ON n.id_nivel = g.id_nivel " +
                        "LEFT JOIN carrera ca ON ca.id_carrera = g.id_carrera " +
                        "WHERE s.activo = 1 AND cg.habilitado = 1 AND g.activo = 1 " +
                        "AND ce.estado IN ('PLANIFICADO', 'ACTIVO') " +
                        "ORDER BY ce.anio DESC, n.nombre, g.nombre, s.nombre";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Map<String, Object> opcion = new LinkedHashMap<>();

                opcion.put("idSeccion", rs.getInt("id_seccion"));
                opcion.put("anio", rs.getInt("anio"));
                opcion.put("grado", rs.getString("grado"));
                opcion.put("nivel", rs.getString("nivel"));
                opcion.put("carrera", rs.getString("carrera"));
                opcion.put("seccion", rs.getString("seccion"));
                opcion.put("cupo", rs.getInt("cupo"));
                opcion.put("inscritos", rs.getInt("inscritos"));

                opciones.add(opcion);
            }
        }

        return opciones;
    }

    // Estudiantes activos que todavia no estan inscritos en el ciclo
    public List<Map<String, Object>> listarEstudiantesDisponibles(String buscar, int idSeccion)
            throws SQLException {

        List<Map<String, Object>> estudiantes = new ArrayList<>();

        String sql =
                "SELECT e.id_estudiante, e.carnet, " +
                        "CONCAT(e.nombres, ' ', e.apellidos) AS nombre " +
                        "FROM estudiante e " +
                        "WHERE e.estado = 'ACTIVO' " +
                        "AND (CONCAT(e.nombres, ' ', e.apellidos) LIKE ? OR e.carnet LIKE ?) " +
                        "AND NOT EXISTS (" +
                        "SELECT 1 FROM inscripcion i " +
                        "WHERE i.id_estudiante = e.id_estudiante " +
                        "AND i.id_ciclo = (" +
                        "SELECT cg.id_ciclo FROM seccion s " +
                        "JOIN ciclo_grado cg ON cg.id_ciclo_grado = s.id_ciclo_grado " +
                        "WHERE s.id_seccion = ?)) " +
                        "ORDER BY e.apellidos, e.nombres";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            String patron = "%" + buscar + "%";
            ps.setString(1, patron);
            ps.setString(2, patron);
            ps.setInt(3, idSeccion);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> estudiante = new LinkedHashMap<>();

                    estudiante.put("idEstudiante", rs.getInt("id_estudiante"));
                    estudiante.put("carnet", rs.getString("carnet"));
                    estudiante.put("nombre", rs.getString("nombre"));

                    estudiantes.add(estudiante);
                }
            }
        }

        return estudiantes;
    }

    public boolean existeEnCiclo(int idEstudiante, int idCiclo)
            throws SQLException {

        String sql =
                "SELECT 1 FROM inscripcion " +
                        "WHERE id_estudiante = ? AND id_ciclo = ?";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idEstudiante);
            ps.setInt(2, idCiclo);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean crear(int idEstudiante, int idSeccion, int idUsuario)
            throws SQLException {

        try (Connection con = Conexion.obtenerConexion()) {

            con.setAutoCommit(false);

            try {
                int[] datos = bloquearSeccion(con, idSeccion);
                int idCiclo = datos[0];
                int cupo = datos[1];

                if (contarActivas(con, idSeccion) >= cupo) {
                    con.rollback();
                    return false;
                }

                String sql =
                        "INSERT INTO inscripcion " +
                                "(id_estudiante, id_ciclo, id_seccion, id_usuario, " +
                                "fecha_inscripcion, estado) " +
                                "VALUES (?, ?, ?, ?, CURDATE(), 'ACTIVA')";

                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setInt(1, idEstudiante);
                    ps.setInt(2, idCiclo);
                    ps.setInt(3, idSeccion);
                    ps.setInt(4, idUsuario);
                    ps.executeUpdate();
                }

                con.commit();
                return true;

            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    public boolean cambiarSeccion(int idInscripcion, int idSeccion)
            throws SQLException {

        try (Connection con = Conexion.obtenerConexion()) {

            con.setAutoCommit(false);

            try {
                int[] datos = bloquearSeccion(con, idSeccion);
                int cupo = datos[1];

                if (contarActivas(con, idSeccion) >= cupo) {
                    con.rollback();
                    return false;
                }

                String sql =
                        "UPDATE inscripcion SET id_seccion = ? " +
                                "WHERE id_inscripcion = ?";

                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setInt(1, idSeccion);
                    ps.setInt(2, idInscripcion);
                    ps.executeUpdate();
                }

                con.commit();
                return true;

            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    public void retirar(int idInscripcion) throws SQLException {

        String sql =
                "UPDATE inscripcion SET estado = 'RETIRADA' " +
                        "WHERE id_inscripcion = ?";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idInscripcion);
            ps.executeUpdate();
        }
    }

    public boolean reactivar(int idInscripcion, int idSeccion)
            throws SQLException {

        try (Connection con = Conexion.obtenerConexion()) {

            con.setAutoCommit(false);

            try {
                int[] datos = bloquearSeccion(con, idSeccion);
                int cupo = datos[1];

                if (contarActivas(con, idSeccion) >= cupo) {
                    con.rollback();
                    return false;
                }

                String sql =
                        "UPDATE inscripcion SET estado = 'ACTIVA' " +
                                "WHERE id_inscripcion = ?";

                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setInt(1, idInscripcion);
                    ps.executeUpdate();
                }

                con.commit();
                return true;

            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    private int[] bloquearSeccion(Connection con, int idSeccion)
            throws SQLException {

        String sql =
                "SELECT cg.id_ciclo, s.cupo " +
                        "FROM seccion s " +
                        "JOIN ciclo_grado cg ON cg.id_ciclo_grado = s.id_ciclo_grado " +
                        "WHERE s.id_seccion = ? " +
                        "FOR UPDATE OF s";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idSeccion);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new int[]{rs.getInt("id_ciclo"), rs.getInt("cupo")};
                }
            }
        }

        throw new SQLException("No existe la seccion " + idSeccion);
    }

    private int contarActivas(Connection con, int idSeccion)
            throws SQLException {

        String sql =
                "SELECT COUNT(*) FROM inscripcion " +
                        "WHERE id_seccion = ? AND estado = 'ACTIVA'";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idSeccion);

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

    private Inscripcion convertir(ResultSet rs) throws SQLException {

        return new Inscripcion(
                rs.getInt("id_inscripcion"),
                rs.getInt("id_estudiante"),
                rs.getString("carnet"),
                rs.getString("estudiante"),
                rs.getInt("id_ciclo"),
                rs.getInt("anio"),
                rs.getString("estado_ciclo"),
                rs.getInt("id_seccion"),
                rs.getString("seccion"),
                rs.getString("grado"),
                rs.getString("nivel"),
                rs.getString("carrera"),
                rs.getString("fecha_inscripcion"),
                rs.getString("estado")
        );
    }
}