package colegio.dao;

import colegio.conexion.Conexion;
import colegio.dto.PeticionEstudiante;
import colegio.model.FichaMedica;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;

public class FichaMedicaDAO {

    public FichaMedica buscarPorEstudiante(int idEstudiante) throws SQLException {

        String sql = "SELECT * FROM ficha_medica WHERE id_estudiante = ?";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idEstudiante);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new FichaMedica(
                            rs.getInt("id_ficha"),
                            rs.getInt("id_estudiante"),
                            rs.getString("alergias"),
                            rs.getString("condiciones"),
                            rs.getString("contacto_emergencia"),
                            rs.getString("telefono_emergencia")
                    );
                }
            }
        }
        return null;
    }

    public void crear(Connection con, int idEstudiante, PeticionEstudiante datos)
            throws SQLException {

        String sql = "INSERT INTO ficha_medica (id_estudiante, alergias, condiciones, "
                + "contacto_emergencia, telefono_emergencia) VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idEstudiante);
            ponerTexto(ps, 2, datos.getAlergias());
            ponerTexto(ps, 3, datos.getCondiciones());
            ps.setString(4, datos.getContactoEmergencia());
            ps.setString(5, datos.getTelefonoEmergencia());
            ps.executeUpdate();
        }
    }

    public void editar(Connection con, int idEstudiante, PeticionEstudiante datos)
            throws SQLException {

        String sql = "UPDATE ficha_medica SET alergias = ?, condiciones = ?, "
                + "contacto_emergencia = ?, telefono_emergencia = ? "
                + "WHERE id_estudiante = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ponerTexto(ps, 1, datos.getAlergias());
            ponerTexto(ps, 2, datos.getCondiciones());
            ps.setString(3, datos.getContactoEmergencia());
            ps.setString(4, datos.getTelefonoEmergencia());
            ps.setInt(5, idEstudiante);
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