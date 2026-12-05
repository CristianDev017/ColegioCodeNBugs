package colegio.dao;

import colegio.conexion.Conexion;
import colegio.model.AlumnoSeccion;
import colegio.model.CursoDocente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CursoDocenteDAO {

    // El maestro se identifica por el usuario del login, que esta ligado a su empleado
    private static final String CONSULTA =
            "SELECT am.id_asignacion, c.nombre AS curso, n.nombre AS nivel, " +
                    "g.nombre AS grado, ca.nombre AS carrera, s.nombre AS seccion, " +
                    "ce.anio, ce.estado AS estado_ciclo, " +
                    "(SELECT COUNT(*) FROM inscripcion i " +
                    "WHERE i.id_seccion = am.id_seccion AND i.estado = 'ACTIVA') AS total_alumnos " +
                    "FROM asignacion_maestro am " +
                    "JOIN empleado e ON e.id_empleado = am.id_empleado " +
                    "JOIN curriculo_curso cc ON cc.id_curriculo_curso = am.id_curriculo_curso " +
                    "JOIN curso c ON c.id_curso = cc.id_curso " +
                    "JOIN seccion s ON s.id_seccion = am.id_seccion " +
                    "JOIN ciclo_grado cg ON cg.id_ciclo_grado = s.id_ciclo_grado " +
                    "JOIN grado g ON g.id_grado = cg.id_grado " +
                    "JOIN nivel n ON n.id_nivel = g.id_nivel " +
                    "LEFT JOIN carrera ca ON ca.id_carrera = g.id_carrera " +
                    "JOIN ciclo_escolar ce ON ce.id_ciclo = cg.id_ciclo " +
                    "WHERE e.id_usuario = ? ";

    private static final String ALUMNOS_DESDE =
            "FROM asignacion_maestro am " +
                    "JOIN inscripcion i ON i.id_seccion = am.id_seccion " +
                    "AND i.estado = 'ACTIVA' " +
                    "JOIN estudiante e ON e.id_estudiante = i.id_estudiante " +
                    "WHERE am.id_asignacion = ? ";

    public List<CursoDocente> listar(int idUsuario, int pagina, int tamano)
            throws SQLException {

        List<CursoDocente> lista = new ArrayList<>();

        String sql = CONSULTA +
                "ORDER BY ce.anio DESC, g.nombre, s.nombre, c.nombre " +
                "LIMIT ? OFFSET ?";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idUsuario);
            ps.setInt(2, tamano);
            ps.setInt(3, (pagina - 1) * tamano);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(convertirCurso(rs));
                }
            }
        }

        return lista;
    }

    public int contar(int idUsuario) throws SQLException {

        String sql =
                "SELECT COUNT(*) FROM asignacion_maestro am " +
                        "JOIN empleado e ON e.id_empleado = am.id_empleado " +
                        "WHERE e.id_usuario = ?";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idUsuario);

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    // Devuelve null si la asignacion no existe o es de otro maestro
    public CursoDocente buscarPropio(int idAsignacion, int idUsuario)
            throws SQLException {

        String sql = CONSULTA + "AND am.id_asignacion = ?";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idUsuario);
            ps.setInt(2, idAsignacion);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return convertirCurso(rs);
                }
            }
        }

        return null;
    }

    public List<AlumnoSeccion> listarAlumnos(int idAsignacion, String buscar,
                                             int pagina, int tamano)
            throws SQLException {

        List<AlumnoSeccion> lista = new ArrayList<>();

        String sql =
                "SELECT i.id_inscripcion, e.carnet, " +
                        "CONCAT(e.nombres, ' ', e.apellidos) AS estudiante " +
                        ALUMNOS_DESDE + filtro(buscar) +
                        "ORDER BY e.apellidos, e.nombres LIMIT ? OFFSET ?";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idAsignacion);
            int posicion = colocarFiltro(ps, buscar, 2);
            ps.setInt(posicion, tamano);
            ps.setInt(posicion + 1, (pagina - 1) * tamano);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new AlumnoSeccion(
                            rs.getInt("id_inscripcion"),
                            rs.getString("carnet"),
                            rs.getString("estudiante")
                    ));
                }
            }
        }

        return lista;
    }

    public int contarAlumnos(int idAsignacion, String buscar) throws SQLException {

        String sql = "SELECT COUNT(*) " + ALUMNOS_DESDE + filtro(buscar);

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idAsignacion);
            colocarFiltro(ps, buscar, 2);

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

    private int colocarFiltro(PreparedStatement ps, String buscar, int posicion)
            throws SQLException {

        if (buscar == null || buscar.isEmpty()) {
            return posicion;
        }

        String patron = "%" + buscar + "%";
        ps.setString(posicion, patron);
        ps.setString(posicion + 1, patron);
        return posicion + 2;
    }

    private CursoDocente convertirCurso(ResultSet rs) throws SQLException {
        return new CursoDocente(
                rs.getInt("id_asignacion"),
                rs.getString("curso"),
                rs.getString("nivel"),
                rs.getString("grado"),
                rs.getString("carrera"),
                rs.getString("seccion"),
                rs.getInt("anio"),
                rs.getString("estado_ciclo"),
                rs.getInt("total_alumnos")
        );
    }
}