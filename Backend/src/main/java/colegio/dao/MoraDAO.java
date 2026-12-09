package colegio.dao;

import colegio.conexion.Conexion;
import colegio.model.Prestamo;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MoraDAO {

    // Prestamos que siguen activos y ya pasaron su fecha esperada
    private static final String DESDE =
            "FROM prestamo p " +
                    "JOIN libro l ON l.id_libro = p.id_libro " +
                    "LEFT JOIN estudiante es ON es.id_estudiante = p.id_estudiante " +
                    "LEFT JOIN empleado em ON em.id_empleado = p.id_empleado " +
                    "WHERE p.estado = 'ACTIVO' AND p.fecha_esperada < CURDATE() ";

    private static final String MULTA_DIA =
            "COALESCE((SELECT multa_por_dia FROM config_biblioteca " +
                    "ORDER BY id_config DESC LIMIT 1), 0)";

    public List<Prestamo> listar(int pagina, int tamano) throws SQLException {

        List<Prestamo> lista = new ArrayList<>();

        String sql =
                "SELECT p.id_prestamo, l.titulo, " +
                        "IF(p.id_estudiante IS NULL, 'Maestro', 'Estudiante') AS tipo, " +
                        "COALESCE(es.carnet, em.dpi) AS documento, " +
                        "COALESCE(CONCAT(es.nombres, ' ', es.apellidos), " +
                        "CONCAT(em.nombres, ' ', em.apellidos)) AS prestatario, " +
                        "p.fecha_prestamo, p.fecha_esperada, p.fecha_devolucion, p.estado, " +
                        "DATEDIFF(CURDATE(), p.fecha_esperada) AS dias_atraso, " +
                        "DATEDIFF(CURDATE(), p.fecha_esperada) * " + MULTA_DIA + " AS multa " +
                        DESDE + "ORDER BY dias_atraso DESC, p.id_prestamo LIMIT ? OFFSET ?";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, tamano);
            ps.setInt(2, (pagina - 1) * tamano);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Prestamo(
                            rs.getInt("id_prestamo"), rs.getString("titulo"),
                            rs.getString("tipo"), rs.getString("documento"),
                            rs.getString("prestatario"), rs.getString("fecha_prestamo"),
                            rs.getString("fecha_esperada"), rs.getString("fecha_devolucion"),
                            rs.getString("estado"), rs.getInt("dias_atraso"),
                            rs.getBigDecimal("multa")
                    ));
                }
            }
        }

        return lista;
    }

    public int contar() throws SQLException {

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) " + DESDE);
             ResultSet rs = ps.executeQuery()) {

            rs.next();
            return rs.getInt(1);
        }
    }

    public BigDecimal sumarRecargos() throws SQLException {

        String sql = "SELECT COALESCE(SUM(DATEDIFF(CURDATE(), p.fecha_esperada)), 0) * " +
                MULTA_DIA + " " + DESDE;

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            rs.next();
            return rs.getBigDecimal(1);
        }
    }
}
