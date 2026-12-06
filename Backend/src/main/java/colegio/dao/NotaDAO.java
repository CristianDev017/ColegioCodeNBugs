package colegio.dao;

import colegio.conexion.Conexion;
import colegio.dto.RegistroNota;
import colegio.model.NotaAlumno;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class NotaDAO {

    // Los alumnos de la seccion con su nota en esa actividad, si ya tiene
    public List<NotaAlumno> listar(int idPonderacion, String buscar,
                                   int pagina, int tamano) throws SQLException {

        List<NotaAlumno> lista = new ArrayList<>();

        String sql =
                "SELECT i.id_inscripcion, e.carnet, " +
                        "CONCAT(e.nombres, ' ', e.apellidos) AS estudiante, n.valor, " +
                        "(SELECT COALESCE(SUM(n2.valor), 0) FROM nota n2 " +
                        "JOIN ponderacion p2 ON p2.id_ponderacion = n2.id_ponderacion " +
                        "WHERE n2.id_inscripcion = i.id_inscripcion " +
                        "AND p2.id_asignacion = p.id_asignacion) AS total " +
                        "FROM ponderacion p " +
                        "JOIN asignacion_maestro am ON am.id_asignacion = p.id_asignacion " +
                        "JOIN inscripcion i ON i.id_seccion = am.id_seccion " +
                        "AND i.estado = 'ACTIVA' " +
                        "JOIN estudiante e ON e.id_estudiante = i.id_estudiante " +
                        "LEFT JOIN nota n ON n.id_inscripcion = i.id_inscripcion " +
                        "AND n.id_ponderacion = p.id_ponderacion " +
                        "WHERE p.id_ponderacion = ? " + filtro(buscar) +
                        "ORDER BY e.apellidos, e.nombres LIMIT ? OFFSET ?";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idPonderacion);

            int posicion = 2;

            if (buscar != null && !buscar.isEmpty()) {
                String patron = "%" + buscar + "%";
                ps.setString(posicion++, patron);
                ps.setString(posicion++, patron);
            }

            ps.setInt(posicion, tamano);
            ps.setInt(posicion + 1, (pagina - 1) * tamano);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new NotaAlumno(
                            rs.getInt("id_inscripcion"),
                            rs.getString("carnet"),
                            rs.getString("estudiante"),
                            rs.getBigDecimal("valor"),
                            rs.getBigDecimal("total")
                    ));
                }
            }
        }

        return lista;
    }

    // Cuenta cuantas de esas inscripciones son alumnos activos de la seccion
    public int contarEnNomina(int idPonderacion, List<RegistroNota> registros)
            throws SQLException {

        StringBuilder marcas = new StringBuilder();

        for (int i = 0; i < registros.size(); i++) {
            marcas.append(i == 0 ? "?" : ", ?");
        }

        String sql =
                "SELECT COUNT(*) FROM ponderacion p " +
                        "JOIN asignacion_maestro am ON am.id_asignacion = p.id_asignacion " +
                        "JOIN inscripcion i ON i.id_seccion = am.id_seccion " +
                        "AND i.estado = 'ACTIVA' " +
                        "WHERE p.id_ponderacion = ? " +
                        "AND i.id_inscripcion IN (" + marcas + ")";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idPonderacion);

            for (int i = 0; i < registros.size(); i++) {
                ps.setInt(i + 2, registros.get(i).getIdInscripcion());
            }

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    // Si ya tenia nota en esa actividad se corrige, por el UNIQUE de la tabla
    public void guardar(int idPonderacion, int idUsuario,
                        List<RegistroNota> registros) throws SQLException {

        String sql =
                "INSERT INTO nota (id_inscripcion, id_ponderacion, id_usuario, valor) " +
                        "VALUES (?, ?, ?, ?) " +
                        "ON DUPLICATE KEY UPDATE valor = VALUES(valor), " +
                        "id_usuario = VALUES(id_usuario), " +
                        "fecha_registro = CURRENT_TIMESTAMP";

        try (Connection con = Conexion.obtenerConexion()) {

            con.setAutoCommit(false);

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                for (RegistroNota registro : registros) {
                    ps.setInt(1, registro.getIdInscripcion());
                    ps.setInt(2, idPonderacion);
                    ps.setInt(3, idUsuario);
                    ps.setBigDecimal(4, registro.getValor());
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

    private String filtro(String buscar) {
        if (buscar == null || buscar.isEmpty()) {
            return "";
        }
        return "AND (CONCAT(e.nombres, ' ', e.apellidos) LIKE ? OR e.carnet LIKE ?) ";
    }
}