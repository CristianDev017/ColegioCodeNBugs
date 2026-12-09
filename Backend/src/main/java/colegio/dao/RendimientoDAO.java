package colegio.dao;

import colegio.conexion.Conexion;
import colegio.model.FilaRendimiento;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class RendimientoDAO {

    public List<Map<String, Object>> listarCiclos() throws SQLException {

        List<Map<String, Object>> lista = new ArrayList<>();
        String sql = "SELECT id_ciclo, anio FROM ciclo_escolar ORDER BY anio DESC";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Map<String, Object> fila = new LinkedHashMap<>();
                fila.put("idCiclo", rs.getInt("id_ciclo"));
                fila.put("anio", rs.getInt("anio"));
                lista.add(fila);
            }
        }

        return lista;
    }

    public List<Map<String, Object>> listarCursos() throws SQLException {

        List<Map<String, Object>> lista = new ArrayList<>();
        String sql = "SELECT id_curso, nombre FROM curso ORDER BY nombre";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Map<String, Object> fila = new LinkedHashMap<>();
                fila.put("idCurso", rs.getInt("id_curso"));
                fila.put("nombre", rs.getString("nombre"));
                lista.add(fila);
            }
        }

        return lista;
    }

    // Una fila por alumno y curso. La nota es la suma de sus notas en ese curso
    // Un filtro en 0 significa todos
    public List<FilaRendimiento> listar(int idCiclo, int idGrado, int idSeccion,
                                        int idCurso, int notaMinima) throws SQLException {

        List<FilaRendimiento> lista = new ArrayList<>();

        String sql =
                "SELECT e.carnet, CONCAT(e.nombres, ' ', e.apellidos) AS estudiante, " +
                        "g.nombre AS grado, s.nombre AS seccion, c.nombre AS curso, " +
                        "(SELECT COALESCE(SUM(n.valor), 0) FROM nota n " +
                        "JOIN ponderacion p ON p.id_ponderacion = n.id_ponderacion " +
                        "WHERE n.id_inscripcion = i.id_inscripcion " +
                        "AND p.id_asignacion = am.id_asignacion) AS nota " +
                        "FROM asignacion_maestro am " +
                        "JOIN curriculo_curso cc ON cc.id_curriculo_curso = am.id_curriculo_curso " +
                        "JOIN curso c ON c.id_curso = cc.id_curso " +
                        "JOIN seccion s ON s.id_seccion = am.id_seccion " +
                        "JOIN ciclo_grado cg ON cg.id_ciclo_grado = s.id_ciclo_grado " +
                        "JOIN grado g ON g.id_grado = cg.id_grado " +
                        "JOIN inscripcion i ON i.id_seccion = am.id_seccion " +
                        "AND i.estado = 'ACTIVA' " +
                        "JOIN estudiante e ON e.id_estudiante = i.id_estudiante " +
                        "WHERE 1 = 1 " + filtro(idCiclo, idGrado, idSeccion, idCurso) +
                        "ORDER BY e.apellidos, e.nombres, c.nombre";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            int posicion = 1;

            if (idCiclo > 0) {
                ps.setInt(posicion++, idCiclo);
            }
            if (idGrado > 0) {
                ps.setInt(posicion++, idGrado);
            }
            if (idSeccion > 0) {
                ps.setInt(posicion++, idSeccion);
            }
            if (idCurso > 0) {
                ps.setInt(posicion++, idCurso);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    BigDecimal nota = rs.getBigDecimal("nota");
                    String estado = nota.compareTo(new BigDecimal(notaMinima)) >= 0
                            ? "Aprobado" : "Reprobado";

                    lista.add(new FilaRendimiento(
                            rs.getString("carnet"), rs.getString("estudiante"),
                            rs.getString("grado"), rs.getString("seccion"),
                            rs.getString("curso"), nota, estado
                    ));
                }
            }
        }

        return lista;
    }

    private String filtro(int idCiclo, int idGrado, int idSeccion, int idCurso) {

        String condicion = "";

        if (idCiclo > 0) {
            condicion += "AND cg.id_ciclo = ? ";
        }
        if (idGrado > 0) {
            condicion += "AND cg.id_grado = ? ";
        }
        if (idSeccion > 0) {
            condicion += "AND s.id_seccion = ? ";
        }
        if (idCurso > 0) {
            condicion += "AND c.id_curso = ? ";
        }

        return condicion;
    }
}
