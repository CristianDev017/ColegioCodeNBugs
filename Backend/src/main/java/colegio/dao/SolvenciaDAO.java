package colegio.dao;

import colegio.conexion.Conexion;
import colegio.model.DatosCuenta;
import colegio.model.Solvencia;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class SolvenciaDAO {

    private static final String CONSULTA =
            "SELECT i.id_inscripcion, i.id_estudiante, e.carnet, " +
                    "CONCAT(e.nombres, ' ', e.apellidos) AS estudiante, " +
                    "i.id_ciclo, ce.anio, g.nombre AS grado, s.nombre AS seccion, " +
                    "ce.fecha_inicio, ce.fecha_fin, " +
                    "t.monto_inscripcion, t.monto_mensualidad, t.dia_vencimiento, " +
                    "(SELECT MAX(sv.id_solvencia) FROM solvencia sv " +
                    "WHERE sv.id_estudiante = i.id_estudiante " +
                    "AND sv.id_ciclo = i.id_ciclo) AS id_solvencia " +
                    "FROM inscripcion i " +
                    "JOIN estudiante e ON e.id_estudiante = i.id_estudiante " +
                    "JOIN ciclo_escolar ce ON ce.id_ciclo = i.id_ciclo " +
                    "JOIN seccion s ON s.id_seccion = i.id_seccion " +
                    "JOIN ciclo_grado cg ON cg.id_ciclo_grado = s.id_ciclo_grado " +
                    "JOIN grado g ON g.id_grado = cg.id_grado " +
                    "LEFT JOIN tarifa t ON t.id_grado = cg.id_grado " +
                    "AND t.id_ciclo = cg.id_ciclo " +
                    "WHERE i.estado = 'ACTIVA' ";

    // Inscripciones activas con los datos que hacen falta para calcular su saldo
    public List<DatosCuenta> listar(String buscar, int pagina, int tamano)
            throws SQLException {

        List<DatosCuenta> lista = new ArrayList<>();

        String sql = CONSULTA + filtro(buscar) +
                "ORDER BY ce.anio DESC, e.apellidos, e.nombres " +
                "LIMIT ? OFFSET ?";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            int posicion = colocarFiltro(ps, buscar);
            ps.setInt(posicion, tamano);
            ps.setInt(posicion + 1, (pagina - 1) * tamano);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(convertirCuenta(rs));
                }
            }
        }

        return lista;
    }

    public int contar(String buscar) throws SQLException {

        String sql =
                "SELECT COUNT(*) FROM inscripcion i " +
                        "JOIN estudiante e ON e.id_estudiante = i.id_estudiante " +
                        "WHERE i.estado = 'ACTIVA' " + filtro(buscar);

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            colocarFiltro(ps, buscar);

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    // Inscripciones activas para el reporte de solventes y morosos.
    // idGrado o idSeccion en 0 significa sin filtro
    public List<DatosCuenta> listarParaReporte(int idGrado, int idSeccion,
                                               int pagina, int tamano)
            throws SQLException {

        List<DatosCuenta> lista = new ArrayList<>();

        String sql = CONSULTA + filtroReporte(idGrado, idSeccion) +
                "ORDER BY ce.anio DESC, g.nombre, s.nombre, e.apellidos, e.nombres " +
                "LIMIT ? OFFSET ?";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            int posicion = colocarFiltroReporte(ps, idGrado, idSeccion);
            ps.setInt(posicion, tamano);
            ps.setInt(posicion + 1, (pagina - 1) * tamano);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(convertirCuenta(rs));
                }
            }
        }

        return lista;
    }

    public int contarParaReporte(int idGrado, int idSeccion) throws SQLException {

        String sql =
                "SELECT COUNT(*) FROM inscripcion i " +
                        "JOIN seccion s ON s.id_seccion = i.id_seccion " +
                        "JOIN ciclo_grado cg ON cg.id_ciclo_grado = s.id_ciclo_grado " +
                        "WHERE i.estado = 'ACTIVA' " + filtroReporte(idGrado, idSeccion);

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            colocarFiltroReporte(ps, idGrado, idSeccion);

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    public DatosCuenta buscarCuenta(int idInscripcion) throws SQLException {

        String sql = CONSULTA + "AND i.id_inscripcion = ?";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idInscripcion);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return convertirCuenta(rs);
                }
            }
        }

        return null;
    }

    public boolean inscripcionPagada(int idEstudiante, int idCiclo)
            throws SQLException {

        String sql =
                "SELECT 1 FROM pago WHERE id_estudiante = ? AND id_ciclo = ? " +
                        "AND concepto = 'INSCRIPCION'";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idEstudiante);
            ps.setInt(2, idCiclo);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public List<Integer> listarMesesPagados(int idEstudiante, int idCiclo)
            throws SQLException {

        List<Integer> meses = new ArrayList<>();

        String sql =
                "SELECT mes FROM pago WHERE id_estudiante = ? AND id_ciclo = ? " +
                        "AND concepto = 'MENSUALIDAD'";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idEstudiante);
            ps.setInt(2, idCiclo);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    meses.add(rs.getInt("mes"));
                }
            }
        }

        return meses;
    }

    public int crear(int idEstudiante, int idCiclo, int idUsuario)
            throws SQLException {

        String sql =
                "INSERT INTO solvencia (id_estudiante, id_ciclo, id_usuario) " +
                        "VALUES (?, ?, ?)";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, idEstudiante);
            ps.setInt(2, idCiclo);
            ps.setInt(3, idUsuario);
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }

        throw new SQLException("No se pudo obtener el ID de la solvencia");
    }

    public Solvencia buscarPorId(int idSolvencia) throws SQLException {

        String sql =
                "SELECT sv.id_solvencia, sv.fecha_emision, e.carnet, " +
                        "CONCAT(e.nombres, ' ', e.apellidos) AS estudiante, " +
                        "ce.anio, g.nombre AS grado, s.nombre AS seccion " +
                        "FROM solvencia sv " +
                        "JOIN estudiante e ON e.id_estudiante = sv.id_estudiante " +
                        "JOIN ciclo_escolar ce ON ce.id_ciclo = sv.id_ciclo " +
                        "LEFT JOIN inscripcion i ON i.id_estudiante = sv.id_estudiante " +
                        "AND i.id_ciclo = sv.id_ciclo " +
                        "LEFT JOIN seccion s ON s.id_seccion = i.id_seccion " +
                        "LEFT JOIN ciclo_grado cg ON cg.id_ciclo_grado = s.id_ciclo_grado " +
                        "LEFT JOIN grado g ON g.id_grado = cg.id_grado " +
                        "WHERE sv.id_solvencia = ?";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idSolvencia);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Solvencia(
                            rs.getInt("id_solvencia"),
                            rs.getString("fecha_emision"),
                            rs.getString("carnet"),
                            rs.getString("estudiante"),
                            rs.getInt("anio"),
                            rs.getString("grado"),
                            rs.getString("seccion")
                    );
                }
            }
        }

        return null;
    }

    private String filtroReporte(int idGrado, int idSeccion) {
        String condicion = "";

        if (idGrado > 0) {
            condicion += "AND cg.id_grado = ? ";
        }

        if (idSeccion > 0) {
            condicion += "AND i.id_seccion = ? ";
        }

        return condicion;
    }

    private int colocarFiltroReporte(PreparedStatement ps, int idGrado, int idSeccion)
            throws SQLException {

        int posicion = 1;

        if (idGrado > 0) {
            ps.setInt(posicion++, idGrado);
        }

        if (idSeccion > 0) {
            ps.setInt(posicion++, idSeccion);
        }

        return posicion;
    }

    private String filtro(String buscar) {
        if (buscar == null || buscar.isEmpty()) {
            return "";
        }
        return "AND (CONCAT(e.nombres, ' ', e.apellidos) LIKE ? OR e.carnet LIKE ?) ";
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

    private DatosCuenta convertirCuenta(ResultSet rs) throws SQLException {

        int dia = rs.getInt("dia_vencimiento");
        Integer diaVencimiento = rs.wasNull() ? null : dia;

        int solvencia = rs.getInt("id_solvencia");
        Integer idSolvencia = rs.wasNull() ? null : solvencia;

        return new DatosCuenta(
                rs.getInt("id_inscripcion"),
                rs.getInt("id_estudiante"),
                rs.getString("carnet"),
                rs.getString("estudiante"),
                rs.getInt("id_ciclo"),
                rs.getInt("anio"),
                rs.getString("grado"),
                rs.getString("seccion"),
                rs.getString("fecha_inicio"),
                rs.getString("fecha_fin"),
                rs.getBigDecimal("monto_inscripcion"),
                rs.getBigDecimal("monto_mensualidad"),
                diaVencimiento,
                idSolvencia
        );
    }
}