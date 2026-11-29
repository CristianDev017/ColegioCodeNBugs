
package colegio.dao;

import colegio.conexion.Conexion;
import colegio.model.AsignacionMaestro;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class AsignacionMaestroDAO {

    public List<AsignacionMaestro> listar(int pagina, int tamano)
            throws SQLException {

        List<AsignacionMaestro> lista = new ArrayList<>();

        String sql =
                "SELECT am.id_asignacion, am.id_empleado, " +
                        "CONCAT(e.nombres, ' ', e.apellidos) AS maestro, " +
                        "am.id_curriculo_curso, c.nombre AS curso, " +
                        "am.id_seccion, s.nombre AS seccion, " +
                        "g.nombre AS grado, n.nombre AS nivel, " +
                        "ca.nombre AS carrera, ce.anio " +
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
                        "ORDER BY ce.anio DESC, g.nombre, s.nombre, c.nombre, am.id_asignacion " +
                        "LIMIT ? OFFSET ?";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, tamano);
            ps.setInt(2, (pagina - 1) * tamano);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(convertir(rs));
                }
            }
        }

        return lista;
    }

    public int contar() throws SQLException {

        String sql = "SELECT COUNT(*) FROM asignacion_maestro";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            rs.next();
            return rs.getInt(1);
        }
    }

    public List<Map<String, Object>> listarMaestros()
            throws SQLException {

        List<Map<String, Object>> lista = new ArrayList<>();

        String sql =
                "SELECT id_empleado, nombres, apellidos " +
                        "FROM empleado " +
                        "WHERE puesto = 'Maestro' AND estado = 'ACTIVO' " +
                        "ORDER BY nombres, apellidos, id_empleado";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Map<String, Object> item = new LinkedHashMap<>();

                item.put("idEmpleado", rs.getInt("id_empleado"));
                item.put("nombres", rs.getString("nombres"));
                item.put("apellidos", rs.getString("apellidos"));

                lista.add(item);
            }
        }

        return lista;
    }

    public List<Map<String, Object>> listarCursos()
            throws SQLException {

        List<Map<String, Object>> lista = new ArrayList<>();

        String sql =
                "SELECT cc.id_curriculo_curso, c.nombre AS curso, " +
                        "cu.id_grado, cu.id_ciclo, " +
                        "g.nombre AS grado, n.nombre AS nivel, " +
                        "ca.nombre AS carrera, ce.anio " +
                        "FROM curriculo_curso cc " +
                        "JOIN curso c ON c.id_curso = cc.id_curso " +
                        "JOIN curriculo cu ON cu.id_curriculo = cc.id_curriculo " +
                        "JOIN grado g ON g.id_grado = cu.id_grado " +
                        "JOIN nivel n ON n.id_nivel = g.id_nivel " +
                        "LEFT JOIN carrera ca ON ca.id_carrera = g.id_carrera " +
                        "JOIN ciclo_escolar ce ON ce.id_ciclo = cu.id_ciclo " +
                        "ORDER BY ce.anio DESC, g.nombre, c.nombre";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Map<String, Object> item = new LinkedHashMap<>();

                item.put("idCurriculoCurso", rs.getInt("id_curriculo_curso"));
                item.put("curso", rs.getString("curso"));
                item.put("idGrado", rs.getInt("id_grado"));
                item.put("idCiclo", rs.getInt("id_ciclo"));
                item.put("grado", rs.getString("grado"));
                item.put("nivel", rs.getString("nivel"));
                item.put("carrera", rs.getString("carrera"));
                item.put("anio", rs.getInt("anio"));

                lista.add(item);
            }
        }

        return lista;
    }

    public boolean existeAsignacion(int idAsignacion)
            throws SQLException {

        String sql =
                "SELECT 1 FROM asignacion_maestro WHERE id_asignacion = ?";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idAsignacion);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean esMaestro(int idEmpleado) throws SQLException {

        String sql =
                "SELECT 1 FROM empleado " +
                        "WHERE id_empleado = ? AND puesto = 'Maestro'";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idEmpleado);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean mismaSeccionYCurriculo(int idCurriculoCurso,
                                          int idSeccion)
            throws SQLException {

        String sql =
                "SELECT 1 FROM curriculo_curso cc " +
                        "JOIN curriculo cu ON cu.id_curriculo = cc.id_curriculo " +
                        "JOIN seccion s ON s.id_seccion = ? " +
                        "JOIN ciclo_grado cg ON cg.id_ciclo_grado = s.id_ciclo_grado " +
                        "WHERE cc.id_curriculo_curso = ? " +
                        "AND cu.id_grado = cg.id_grado " +
                        "AND cu.id_ciclo = cg.id_ciclo";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idSeccion);
            ps.setInt(2, idCurriculoCurso);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean existeDuplicado(int idCurriculoCurso,
                                   int idSeccion, int idExcluir)
            throws SQLException {

        String sql =
                "SELECT 1 FROM asignacion_maestro " +
                        "WHERE id_curriculo_curso = ? AND id_seccion = ? " +
                        "AND id_asignacion <> ?";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idCurriculoCurso);
            ps.setInt(2, idSeccion);
            ps.setInt(3, idExcluir);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public void crear(int idEmpleado, int idCurriculoCurso, int idSeccion)
            throws SQLException {

        String sql =
                "INSERT INTO asignacion_maestro " +
                        "(id_empleado, id_curriculo_curso, id_seccion) " +
                        "VALUES (?, ?, ?)";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idEmpleado);
            ps.setInt(2, idCurriculoCurso);
            ps.setInt(3, idSeccion);
            ps.executeUpdate();
        }
    }

    public boolean editar(int idAsignacion, int idEmpleado,
                          int idCurriculoCurso, int idSeccion)
            throws SQLException {

        String sql =
                "UPDATE asignacion_maestro " +
                        "SET id_empleado = ?, id_curriculo_curso = ?, id_seccion = ? " +
                        "WHERE id_asignacion = ?";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idEmpleado);
            ps.setInt(2, idCurriculoCurso);
            ps.setInt(3, idSeccion);
            ps.setInt(4, idAsignacion);

            return ps.executeUpdate() > 0;
        }
    }

    public boolean eliminar(int idAsignacion) throws SQLException {

        String sql =
                "DELETE FROM asignacion_maestro WHERE id_asignacion = ?";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idAsignacion);
            return ps.executeUpdate() > 0;
        }
    }

    private AsignacionMaestro convertir(ResultSet rs)
            throws SQLException {

        return new AsignacionMaestro(
                rs.getInt("id_asignacion"),
                rs.getInt("id_empleado"),
                rs.getString("maestro"),
                rs.getInt("id_curriculo_curso"),
                rs.getString("curso"),
                rs.getInt("id_seccion"),
                rs.getString("seccion"),
                rs.getString("grado"),
                rs.getString("nivel"),
                rs.getString("carrera"),
                rs.getInt("anio")
        );
    }
}
