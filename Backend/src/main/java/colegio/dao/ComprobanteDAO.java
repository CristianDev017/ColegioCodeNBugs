package colegio.dao;

import colegio.conexion.Conexion;
import colegio.model.Comprobante;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ComprobanteDAO {

    private static final String CONSULTA =
            "SELECT p.id_pago, c.id_comprobante, c.numero, c.fecha_emision, " +
                    "e.carnet, CONCAT(e.nombres, ' ', e.apellidos) AS estudiante, " +
                    "ce.anio, p.concepto, p.mes, a.nombre AS actividad, " +
                    "p.monto, p.fecha_pago " +
                    "FROM pago p " +
                    "JOIN estudiante e ON e.id_estudiante = p.id_estudiante " +
                    "JOIN ciclo_escolar ce ON ce.id_ciclo = p.id_ciclo " +
                    "LEFT JOIN actividad_extra a ON a.id_actividad = p.id_actividad " +
                    "LEFT JOIN comprobante c ON c.id_pago = p.id_pago ";

    // Lista todos los pagos, con su comprobante si ya lo tienen
    public List<Comprobante> listar(String buscar, int pagina, int tamano)
            throws SQLException {

        List<Comprobante> lista = new ArrayList<>();

        String sql = CONSULTA + filtro(buscar) +
                "ORDER BY p.fecha_pago DESC, p.id_pago DESC " +
                "LIMIT ? OFFSET ?";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            int posicion = colocarFiltro(ps, buscar);
            ps.setInt(posicion, tamano);
            ps.setInt(posicion + 1, (pagina - 1) * tamano);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(convertir(rs));
                }
            }
        }

        return lista;
    }

    public int contar(String buscar) throws SQLException {

        String sql =
                "SELECT COUNT(*) FROM pago p " +
                        "JOIN estudiante e ON e.id_estudiante = p.id_estudiante " +
                        filtro(buscar);

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            colocarFiltro(ps, buscar);

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    public Comprobante buscarPorPago(int idPago) throws SQLException {

        String sql = CONSULTA + "WHERE p.id_pago = ?";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idPago);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return convertir(rs);
                }
            }
        }

        return null;
    }

    public String generar(int idPago) throws SQLException {

        try (Connection con = Conexion.obtenerConexion()) {

            con.setAutoCommit(false);

            try {
                String numero = generarNumero(con);

                String sql =
                        "INSERT INTO comprobante (id_pago, numero) VALUES (?, ?)";

                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setInt(1, idPago);
                    ps.setString(2, numero);
                    ps.executeUpdate();
                }

                con.commit();
                return numero;

            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    // Formato 2026-1, en adewlnte
    private String generarNumero(Connection con) throws SQLException {

        String anio = String.valueOf(LocalDate.now().getYear());

        // Se compara como numero porque como texto el 10 queda antes que el 9
        String sql = "SELECT MAX(CAST(SUBSTRING(numero, 6) AS UNSIGNED)) "
                + "FROM comprobante WHERE numero LIKE ? FOR UPDATE";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, anio + "-%");

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return anio + "-" + (rs.getInt(1) + 1);
            }
        }
    }

    private String filtro(String buscar) {
        if (buscar == null || buscar.isEmpty()) {
            return "";
        }
        return "WHERE CONCAT(e.nombres, ' ', e.apellidos) LIKE ? OR e.carnet LIKE ? ";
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

    private Comprobante convertir(ResultSet rs) throws SQLException {

        int idComprobante = rs.getInt("id_comprobante");
        Integer comprobante = rs.wasNull() ? null : idComprobante;

        int mes = rs.getInt("mes");
        Integer mesPago = rs.wasNull() ? null : mes;

        return new Comprobante(
                rs.getInt("id_pago"),
                comprobante,
                rs.getString("numero"),
                rs.getString("fecha_emision"),
                rs.getString("carnet"),
                rs.getString("estudiante"),
                rs.getInt("anio"),
                rs.getString("concepto"),
                mesPago,
                rs.getString("actividad"),
                rs.getBigDecimal("monto"),
                rs.getString("fecha_pago")
        );
    }
}