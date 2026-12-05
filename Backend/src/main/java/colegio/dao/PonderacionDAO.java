package colegio.dao;

import colegio.conexion.Conexion;
import colegio.model.Ponderacion;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PonderacionDAO {

    public List<Ponderacion> listar(int idAsignacion, int pagina, int tamano)
            throws SQLException {

        List<Ponderacion> lista = new ArrayList<>();

        String sql =
                "SELECT id_ponderacion, id_asignacion, nombre, porcentaje, nota_maxima " +
                        "FROM ponderacion WHERE id_asignacion = ? " +
                        "ORDER BY id_ponderacion LIMIT ? OFFSET ?";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idAsignacion);
            ps.setInt(2, tamano);
            ps.setInt(3, (pagina - 1) * tamano);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(convertir(rs));
                }
            }
        }

        return lista;
    }

    public int contar(int idAsignacion) throws SQLException {

        String sql = "SELECT COUNT(*) FROM ponderacion WHERE id_asignacion = ?";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idAsignacion);

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    public Ponderacion buscarPorId(int idPonderacion) throws SQLException {

        String sql =
                "SELECT id_ponderacion, id_asignacion, nombre, porcentaje, nota_maxima " +
                        "FROM ponderacion WHERE id_ponderacion = ?";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idPonderacion);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return convertir(rs);
                }
            }
        }

        return null;
    }

    // Suma de lo ya asignado al curso, sin contar la ponderacion que se esta editando
    public BigDecimal sumarPorcentajes(int idAsignacion, int idExcluir)
            throws SQLException {

        String sql =
                "SELECT COALESCE(SUM(porcentaje), 0) FROM ponderacion " +
                        "WHERE id_asignacion = ? AND id_ponderacion <> ?";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idAsignacion);
            ps.setInt(2, idExcluir);

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getBigDecimal(1);
            }
        }
    }

    public void crear(int idAsignacion, String nombre, BigDecimal porcentaje,
                      BigDecimal notaMaxima) throws SQLException {

        String sql =
                "INSERT INTO ponderacion (id_asignacion, nombre, porcentaje, nota_maxima) " +
                        "VALUES (?, ?, ?, ?)";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idAsignacion);
            ps.setString(2, nombre);
            ps.setBigDecimal(3, porcentaje);
            ps.setBigDecimal(4, notaMaxima);
            ps.executeUpdate();
        }
    }

    public void editar(int idPonderacion, String nombre, BigDecimal porcentaje,
                       BigDecimal notaMaxima) throws SQLException {

        String sql =
                "UPDATE ponderacion SET nombre = ?, porcentaje = ?, nota_maxima = ? " +
                        "WHERE id_ponderacion = ?";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, nombre);
            ps.setBigDecimal(2, porcentaje);
            ps.setBigDecimal(3, notaMaxima);
            ps.setInt(4, idPonderacion);
            ps.executeUpdate();
        }
    }

    public boolean tieneNotas(int idPonderacion) throws SQLException {

        String sql = "SELECT 1 FROM nota WHERE id_ponderacion = ? LIMIT 1";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idPonderacion);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public void eliminar(int idPonderacion) throws SQLException {

        String sql = "DELETE FROM ponderacion WHERE id_ponderacion = ?";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idPonderacion);
            ps.executeUpdate();
        }
    }

    private Ponderacion convertir(ResultSet rs) throws SQLException {
        return new Ponderacion(
                rs.getInt("id_ponderacion"),
                rs.getInt("id_asignacion"),
                rs.getString("nombre"),
                rs.getBigDecimal("porcentaje"),
                rs.getBigDecimal("nota_maxima")
        );
    }
}