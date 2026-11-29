
package colegio.dao;

import colegio.conexion.Conexion;
import colegio.model.Tarifa;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class TarifaDAO {

    private static final String CONSULTA =
            "SELECT t.id_tarifa, t.id_grado, t.id_ciclo, " +
                    "g.nombre AS grado, n.nombre AS nivel, " +
                    "ca.nombre AS carrera, ce.anio, " +
                    "t.monto_inscripcion, t.monto_mensualidad, t.dia_vencimiento " +
                    "FROM tarifa t " +
                    "JOIN grado g ON g.id_grado = t.id_grado " +
                    "JOIN nivel n ON n.id_nivel = g.id_nivel " +
                    "LEFT JOIN carrera ca ON ca.id_carrera = g.id_carrera " +
                    "JOIN ciclo_escolar ce ON ce.id_ciclo = t.id_ciclo ";

    public List<Tarifa> listar(int pagina, int tamano) throws SQLException {
        List<Tarifa> tarifas = new ArrayList<>();

        String sql = CONSULTA +
                "ORDER BY ce.anio DESC, n.nombre, g.nombre, t.id_tarifa " +
                "LIMIT ? OFFSET ?";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, tamano);
            ps.setInt(2, (pagina - 1) * tamano);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    tarifas.add(convertir(rs));
                }
            }
        }

        return tarifas;
    }

    public int contar() throws SQLException {
        String sql = "SELECT COUNT(*) FROM tarifa";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            rs.next();
            return rs.getInt(1);
        }
    }

    public Tarifa buscarPorId(int idTarifa) throws SQLException {
        String sql = CONSULTA + "WHERE t.id_tarifa = ?";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idTarifa);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return convertir(rs);
                }
            }
        }

        return null;
    }

    public boolean existeGrado(int idGrado) throws SQLException {
        String sql = "SELECT 1 FROM grado WHERE id_grado = ?";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idGrado);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean existeCiclo(int idCiclo) throws SQLException {
        String sql = "SELECT 1 FROM ciclo_escolar WHERE id_ciclo = ?";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idCiclo);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean existeDuplicado(int idGrado, int idCiclo, int idExcluir)
            throws SQLException {

        String sql = "SELECT 1 FROM tarifa " +
                "WHERE id_grado = ? AND id_ciclo = ? AND id_tarifa <> ?";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idGrado);
            ps.setInt(2, idCiclo);
            ps.setInt(3, idExcluir);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public void crear(int idGrado, int idCiclo,
                      BigDecimal montoInscripcion,
                      BigDecimal montoMensualidad,
                      int diaVencimiento) throws SQLException {

        String sql =
                "INSERT INTO tarifa " +
                        "(id_grado, id_ciclo, monto_inscripcion, " +
                        "monto_mensualidad, dia_vencimiento) " +
                        "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idGrado);
            ps.setInt(2, idCiclo);
            ps.setBigDecimal(3, montoInscripcion);
            ps.setBigDecimal(4, montoMensualidad);
            ps.setInt(5, diaVencimiento);
            ps.executeUpdate();
        }
    }

    public boolean editar(int idTarifa, int idGrado, int idCiclo,
                          BigDecimal montoInscripcion,
                          BigDecimal montoMensualidad,
                          int diaVencimiento) throws SQLException {

        String sql =
                "UPDATE tarifa SET id_grado = ?, id_ciclo = ?, " +
                        "monto_inscripcion = ?, monto_mensualidad = ?, " +
                        "dia_vencimiento = ? WHERE id_tarifa = ?";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idGrado);
            ps.setInt(2, idCiclo);
            ps.setBigDecimal(3, montoInscripcion);
            ps.setBigDecimal(4, montoMensualidad);
            ps.setInt(5, diaVencimiento);
            ps.setInt(6, idTarifa);

            return ps.executeUpdate() > 0;
        }
    }

    private Tarifa convertir(ResultSet rs) throws SQLException {
        return new Tarifa(
                rs.getInt("id_tarifa"),
                rs.getInt("id_grado"),
                rs.getInt("id_ciclo"),
                rs.getString("grado"),
                rs.getString("nivel"),
                rs.getString("carrera"),
                rs.getInt("anio"),
                rs.getBigDecimal("monto_inscripcion"),
                rs.getBigDecimal("monto_mensualidad"),
                rs.getInt("dia_vencimiento")
        );
    }
}
