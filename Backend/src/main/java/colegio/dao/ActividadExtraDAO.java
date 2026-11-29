
package colegio.dao;

import colegio.conexion.Conexion;
import colegio.model.ActividadExtra;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ActividadExtraDAO {

    public List<ActividadExtra> listar(int pagina, int tamano)
            throws SQLException {

        List<ActividadExtra> actividades = new ArrayList<>();

        String sql =
                "SELECT id_actividad, nombre, costo, cupo_total, activo " +
                        "FROM actividad_extra " +
                        "ORDER BY nombre, id_actividad LIMIT ? OFFSET ?";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, tamano);
            ps.setInt(2, (pagina - 1) * tamano);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    actividades.add(convertir(rs));
                }
            }
        }

        return actividades;
    }

    public int contar() throws SQLException {

        String sql = "SELECT COUNT(*) FROM actividad_extra";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            rs.next();
            return rs.getInt(1);
        }
    }

    public ActividadExtra buscarPorId(int idActividad)
            throws SQLException {

        String sql =
                "SELECT id_actividad, nombre, costo, cupo_total, activo " +
                        "FROM actividad_extra WHERE id_actividad = ?";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idActividad);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return convertir(rs);
                }
            }
        }

        return null;
    }

    public boolean existeNombre(String nombre, int idExcluir)
            throws SQLException {

        String sql =
                "SELECT 1 FROM actividad_extra " +
                        "WHERE nombre = ? AND id_actividad <> ?";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, nombre);
            ps.setInt(2, idExcluir);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public void crear(String nombre, BigDecimal costo, int cupoTotal)
            throws SQLException {

        String sql =
                "INSERT INTO actividad_extra " +
                        "(nombre, costo, cupo_total) VALUES (?, ?, ?)";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, nombre);
            ps.setBigDecimal(2, costo);
            ps.setInt(3, cupoTotal);

            ps.executeUpdate();
        }
    }

    public boolean editar(int idActividad, String nombre,
                          BigDecimal costo, int cupoTotal)
            throws SQLException {

        String sql =
                "UPDATE actividad_extra " +
                        "SET nombre = ?, costo = ?, cupo_total = ? " +
                        "WHERE id_actividad = ?";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, nombre);
            ps.setBigDecimal(2, costo);
            ps.setInt(3, cupoTotal);
            ps.setInt(4, idActividad);

            return ps.executeUpdate() > 0;
        }
    }

    public boolean cambiarEstado(int idActividad, boolean activo)
            throws SQLException {

        String sql =
                "UPDATE actividad_extra SET activo = ? " +
                        "WHERE id_actividad = ?";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setBoolean(1, activo);
            ps.setInt(2, idActividad);

            return ps.executeUpdate() > 0;
        }
    }

    private ActividadExtra convertir(ResultSet rs)
            throws SQLException {

        return new ActividadExtra(
                rs.getInt("id_actividad"),
                rs.getString("nombre"),
                rs.getBigDecimal("costo"),
                rs.getInt("cupo_total"),
                rs.getBoolean("activo")
        );
    }
}
