package colegio.dao;

import colegio.conexion.Conexion;
import colegio.dto.PeticionEncargado;
import colegio.model.EncargadoEstudiante;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class EncargadoDAO {

    public List<EncargadoEstudiante> listarPorEstudiante(int idEstudiante) throws SQLException {

        List<EncargadoEstudiante> encargados = new ArrayList<>();

        String sql = "SELECT e.id_encargado, e.nombres, e.apellidos, e.dpi, "
                + "e.telefono, e.correo, e.direccion, ee.parentesco, ee.es_principal "
                + "FROM estudiante_encargado ee "
                + "JOIN encargado e ON e.id_encargado = ee.id_encargado "
                + "WHERE ee.id_estudiante = ? "
                + "ORDER BY ee.es_principal DESC, e.apellidos";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idEstudiante);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    encargados.add(new EncargadoEstudiante(
                            rs.getInt("id_encargado"),
                            rs.getString("nombres"),
                            rs.getString("apellidos"),
                            rs.getString("dpi"),
                            rs.getString("telefono"),
                            rs.getString("correo"),
                            rs.getString("direccion"),
                            rs.getString("parentesco"),
                            rs.getBoolean("es_principal")
                    ));
                }
            }
        }
        return encargados;
    }

    public int buscarOCrear(Connection con, PeticionEncargado encargado) throws SQLException {

        String sqlBuscar = "SELECT id_encargado FROM encargado WHERE dpi = ?";

        try (PreparedStatement ps = con.prepareStatement(sqlBuscar)) {
            ps.setString(1, encargado.getDpi());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id_encargado");
                }
            }
        }

        String sqlCrear = "INSERT INTO encargado (nombres, apellidos, dpi, telefono, "
                + "correo, direccion) VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = con.prepareStatement(sqlCrear, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, encargado.getNombres());
            ps.setString(2, encargado.getApellidos());
            ps.setString(3, encargado.getDpi());
            ps.setString(4, encargado.getTelefono());
            ponerTexto(ps, 5, encargado.getCorreo());
            ponerTexto(ps, 6, encargado.getDireccion());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }

        throw new SQLException("No se pudo obtener el ID del encargado");
    }

    public void vincular(Connection con, int idEstudiante, int idEncargado,
                         String parentesco, boolean principal) throws SQLException {

        String sql = "INSERT INTO estudiante_encargado "
                + "(id_estudiante, id_encargado, parentesco, es_principal) "
                + "VALUES (?, ?, ?, ?)";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idEstudiante);
            ps.setInt(2, idEncargado);
            ps.setString(3, parentesco);
            ps.setBoolean(4, principal);
            ps.executeUpdate();
        }
    }

    private void ponerTexto(PreparedStatement ps, int posicion, String valor)
            throws SQLException {

        if (valor == null) {
            ps.setNull(posicion, Types.VARCHAR);
        } else {
            ps.setString(posicion, valor);
        }
    }
}