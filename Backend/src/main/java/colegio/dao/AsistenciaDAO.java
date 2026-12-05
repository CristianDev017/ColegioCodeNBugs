package colegio.dao;

import colegio.conexion.Conexion;
import colegio.dto.RegistroAsistencia;
import colegio.model.AsistenciaAlumno;
import colegio.model.HistorialAsistencia;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class AsistenciaDAO {

    // Los alumnos de la seccion con la asistencia de ese dia, si ya se tomo
    public List<AsistenciaAlumno> listar(int idAsignacion, LocalDate fecha,
                                         String buscar, int pagina, int tamano)
            throws SQLException {

        List<AsistenciaAlumno> lista = new ArrayList<>();

        String sql =
                "SELECT i.id_inscripcion, e.carnet, " +
                        "CONCAT(e.nombres, ' ', e.apellidos) AS estudiante, a.estado " +
                        "FROM asignacion_maestro am " +
                        "JOIN inscripcion i ON i.id_seccion = am.id_seccion " +
                        "AND i.estado = 'ACTIVA' " +
                        "JOIN estudiante e ON e.id_estudiante = i.id_estudiante " +
                        "LEFT JOIN asistencia a ON a.id_inscripcion = i.id_inscripcion " +
                        "AND a.id_asignacion = am.id_asignacion AND a.fecha = ? " +
                        "WHERE am.id_asignacion = ? " + filtro(buscar) +
                        "ORDER BY e.apellidos, e.nombres LIMIT ? OFFSET ?";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setDate(1, Date.valueOf(fecha));
            ps.setInt(2, idAsignacion);

            int posicion = 3;

            if (buscar != null && !buscar.isEmpty()) {
                String patron = "%" + buscar + "%";
                ps.setString(posicion++, patron);
                ps.setString(posicion++, patron);
            }

            ps.setInt(posicion, tamano);
            ps.setInt(posicion + 1, (pagina - 1) * tamano);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new AsistenciaAlumno(
                            rs.getInt("id_inscripcion"),
                            rs.getString("carnet"),
                            rs.getString("estudiante"),
                            rs.getString("estado")
                    ));
                }
            }
        }

        return lista;
    }

    // Cuenta cuantas de esas inscripciones son alumnos activos de la seccion
    public int contarEnNomina(int idAsignacion, List<RegistroAsistencia> registros)
            throws SQLException {

        StringBuilder marcas = new StringBuilder();

        for (int i = 0; i < registros.size(); i++) {
            marcas.append(i == 0 ? "?" : ", ?");
        }

        String sql =
                "SELECT COUNT(*) FROM asignacion_maestro am " +
                        "JOIN inscripcion i ON i.id_seccion = am.id_seccion " +
                        "AND i.estado = 'ACTIVA' " +
                        "WHERE am.id_asignacion = ? " +
                        "AND i.id_inscripcion IN (" + marcas + ")";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idAsignacion);

            for (int i = 0; i < registros.size(); i++) {
                ps.setInt(i + 2, registros.get(i).getIdInscripcion());
            }

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    // Cuenta cuantas de esas inscripciones ya tienen asistencia en esa fecha
    public int contarRegistradas(int idAsignacion, LocalDate fecha,
                                 List<RegistroAsistencia> registros)
            throws SQLException {

        StringBuilder marcas = new StringBuilder();

        for (int i = 0; i < registros.size(); i++) {
            marcas.append(i == 0 ? "?" : ", ?");
        }

        String sql =
                "SELECT COUNT(*) FROM asistencia " +
                        "WHERE id_asignacion = ? AND fecha = ? " +
                        "AND id_inscripcion IN (" + marcas + ")";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idAsignacion);
            ps.setDate(2, Date.valueOf(fecha));

            for (int i = 0; i < registros.size(); i++) {
                ps.setInt(i + 3, registros.get(i).getIdInscripcion());
            }

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    // La asistencia ya guardada no se modifica
    public void guardar(int idAsignacion, LocalDate fecha,
                        List<RegistroAsistencia> registros) throws SQLException {

        String sql =
                "INSERT INTO asistencia (id_inscripcion, id_asignacion, fecha, estado) " +
                        "VALUES (?, ?, ?, ?)";

        try (Connection con = Conexion.obtenerConexion()) {

            con.setAutoCommit(false);

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                for (RegistroAsistencia registro : registros) {
                    ps.setInt(1, registro.getIdInscripcion());
                    ps.setInt(2, idAsignacion);
                    ps.setDate(3, Date.valueOf(fecha));
                    ps.setString(4, registro.getEstado());
                    ps.addBatch();
                }

                ps.executeBatch();
                con.commit();

            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    public List<HistorialAsistencia> listarHistorial(int idAsignacion, String buscar,
                                                     int pagina, int tamano)
            throws SQLException {

        List<HistorialAsistencia> lista = new ArrayList<>();

        String sql =
                "SELECT a.fecha, e.carnet, " +
                        "CONCAT(e.nombres, ' ', e.apellidos) AS estudiante, a.estado " +
                        "FROM asistencia a " +
                        "JOIN inscripcion i ON i.id_inscripcion = a.id_inscripcion " +
                        "JOIN estudiante e ON e.id_estudiante = i.id_estudiante " +
                        "WHERE a.id_asignacion = ? " + filtro(buscar) +
                        "ORDER BY a.fecha DESC, e.apellidos, e.nombres LIMIT ? OFFSET ?";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            int posicion = 1;
            ps.setInt(posicion++, idAsignacion);

            if (buscar != null && !buscar.isEmpty()) {
                String patron = "%" + buscar + "%";
                ps.setString(posicion++, patron);
                ps.setString(posicion++, patron);
            }

            ps.setInt(posicion++, tamano);
            ps.setInt(posicion, (pagina - 1) * tamano);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new HistorialAsistencia(
                            rs.getString("fecha"),
                            rs.getString("carnet"),
                            rs.getString("estudiante"),
                            rs.getString("estado")
                    ));
                }
            }
        }

        return lista;
    }

    public int contarHistorial(int idAsignacion, String buscar) throws SQLException {

        String sql =
                "SELECT COUNT(*) FROM asistencia a " +
                        "JOIN inscripcion i ON i.id_inscripcion = a.id_inscripcion " +
                        "JOIN estudiante e ON e.id_estudiante = i.id_estudiante " +
                        "WHERE a.id_asignacion = ? " + filtro(buscar);

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idAsignacion);

            if (buscar != null && !buscar.isEmpty()) {
                String patron = "%" + buscar + "%";
                ps.setString(2, patron);
                ps.setString(3, patron);
            }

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
        return "AND (CONCAT(e.nombres, ' ', e.apellidos) LIKE ? OR e.carnet LIKE ?) ";
    }
}