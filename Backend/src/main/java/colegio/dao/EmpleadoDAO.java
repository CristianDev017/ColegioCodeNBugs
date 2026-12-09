
package colegio.dao;

import colegio.conexion.Conexion;
import colegio.dto.PeticionEmpleado;
import colegio.model.Empleado;

import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

public class EmpleadoDAO {

    private static final String CONSULTA_EMPLEADOS =
            "SELECT e.*, u.username AS username, u.correo AS correo "
                    + "FROM empleado e LEFT JOIN usuario u ON u.id_usuario = e.id_usuario ";

    public List<Empleado> listar(int pagina, int tamano) throws SQLException {

        List<Empleado> empleados = new ArrayList<>();
        String sql = CONSULTA_EMPLEADOS
                + "ORDER BY e.id_empleado LIMIT ? OFFSET ?";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, tamano);
            ps.setInt(2, (pagina - 1) * tamano);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    empleados.add(convertirEmpleado(rs));
                }
            }
        }
        return empleados;
    }

    public int contar() throws SQLException {
        String sql = "SELECT COUNT(*) FROM empleado";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    public Empleado buscarPorId(int idEmpleado) throws SQLException {

        String sql = CONSULTA_EMPLEADOS + "WHERE e.id_empleado = ?";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idEmpleado);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return convertirEmpleado(rs);
                }
            }
        }

        return null;
    }

    public Empleado buscarPorId(Connection con, int idEmpleado) throws SQLException {
        String sql = CONSULTA_EMPLEADOS + "WHERE e.id_empleado = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idEmpleado);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return convertirEmpleado(rs);
                }
            }
        }
        return null;
    }

    public boolean existeDpi(String dpi, int idExcluir) throws SQLException {

        String sql = "SELECT 1 FROM empleado " +
                "WHERE dpi = ? AND id_empleado <> ?";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, dpi);
            ps.setInt(2, idExcluir);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean existeDpi(Connection con, String dpi, int idExcluir) throws SQLException {
        String sql = "SELECT 1 FROM empleado WHERE dpi = ? AND id_empleado <> ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, dpi);
            ps.setInt(2, idExcluir);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean existeUsername(Connection con, String username, int idUsuarioExcluir)
            throws SQLException {
        String sql = "SELECT 1 FROM usuario WHERE username = ? AND id_usuario <> ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setInt(2, idUsuarioExcluir);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean existeCorreo(Connection con, String correo, int idUsuarioExcluir)
            throws SQLException {
        String sql = "SELECT 1 FROM usuario WHERE correo = ? AND id_usuario <> ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, correo);
            ps.setInt(2, idUsuarioExcluir);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public void crear(PeticionEmpleado datos, String rol)
            throws SQLException {

        try (Connection con = Conexion.obtenerConexion()) {

            con.setAutoCommit(false);

            try {
                Integer idUsuario = null;

                if (rol != null) {
                    int idRol = buscarIdRol(con, rol);
                    idUsuario = crearUsuario(con, datos, idRol);
                }

                String sql =
                        "INSERT INTO empleado " +
                                "(id_usuario, nombres, apellidos, dpi, " +
                                "fecha_nacimiento, telefono, direccion, puesto, " +
                                "fecha_contratacion, salario) " +
                                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    colocarDatos(ps, datos, idUsuario);
                    ps.executeUpdate();
                }

                con.commit();

            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    private int buscarIdRol(Connection con, String rol)
            throws SQLException {

        String sql = "SELECT id_rol FROM rol WHERE nombre = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, rol);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id_rol");
                }
            }
        }

        throw new SQLException("No existe el rol " + rol);
    }

    private int crearUsuario(Connection con, PeticionEmpleado datos, int idRol)
            throws SQLException {

        String sql =
                "INSERT INTO usuario (id_rol, username, correo, password) " +
                        "VALUES (?, ?, ?, ?)";

        String passwordCodificada = Base64.getEncoder().encodeToString(
                datos.getPassword().getBytes(StandardCharsets.UTF_8)
        );

        try (PreparedStatement ps = con.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, idRol);
            ps.setString(2, datos.getUsername());
            ps.setString(3, datos.getCorreo());
            ps.setString(4, passwordCodificada);

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }

        throw new SQLException("No se pudo obtener el ID del usuario");
    }

    public boolean editar(Connection con, int idEmpleado, PeticionEmpleado datos)
            throws SQLException {

        String sql = "UPDATE empleado SET " +
                "nombres = ?, apellidos = ?, dpi = ?, fecha_nacimiento = ?, telefono = ?, " +
                "direccion = ?, puesto = ?, fecha_contratacion = ?, " +
                "salario = ? WHERE id_empleado = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, datos.getNombres());
            ps.setString(2, datos.getApellidos());
            ps.setString(3, datos.getDpi());
            ps.setString(4, datos.getFechaNacimiento());
            ps.setString(5, datos.getTelefono());
            ps.setString(6, datos.getDireccion());
            ps.setString(7, datos.getPuesto());
            ps.setString(8, datos.getFechaContratacion());
            ps.setBigDecimal(9, datos.getSalario());
            ps.setInt(10, idEmpleado);

            return ps.executeUpdate() > 0;
        }
    }

    public boolean editarCuenta(Connection con, int idUsuario, String username,
                                String correo, String password) throws SQLException {
        String sql = password == null
                ? "UPDATE usuario SET username = ?, correo = ? WHERE id_usuario = ?"
                : "UPDATE usuario SET username = ?, correo = ?, password = ? WHERE id_usuario = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, correo);
            if (password == null) {
                ps.setInt(3, idUsuario);
            } else {
                ps.setString(3, password);
                ps.setInt(4, idUsuario);
            }
            return ps.executeUpdate() > 0;
        }
    }

    public boolean cambiarEstado(int idEmpleado, String estado)
            throws SQLException {

        String sql =
                "UPDATE empleado SET estado = ? WHERE id_empleado = ?";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, estado);
            ps.setInt(2, idEmpleado);

            return ps.executeUpdate() > 0;
        }
    }

    private void colocarDatos(PreparedStatement ps,
                              PeticionEmpleado datos,
                              Integer idUsuario) throws SQLException {

        if (idUsuario == null) {
            ps.setNull(1, Types.INTEGER);
        } else {
            ps.setInt(1, idUsuario);
        }

        ps.setString(2, datos.getNombres());
        ps.setString(3, datos.getApellidos());
        ps.setString(4, datos.getDpi());
        ps.setString(5, datos.getFechaNacimiento());
        ps.setString(6, datos.getTelefono());
        ps.setString(7, datos.getDireccion());
        ps.setString(8, datos.getPuesto());
        ps.setString(9, datos.getFechaContratacion());
        ps.setBigDecimal(10, datos.getSalario());
    }

    private Empleado convertirEmpleado(ResultSet rs) throws SQLException {

        int idUsuario = rs.getInt("id_usuario");
        Integer usuario = rs.wasNull() ? null : idUsuario;

        return new Empleado(
                rs.getInt("id_empleado"),
                usuario,
                rs.getString("username"),
                rs.getString("correo"),
                rs.getString("nombres"),
                rs.getString("apellidos"),
                rs.getString("dpi"),
                rs.getString("fecha_nacimiento"),
                rs.getString("telefono"),
                rs.getString("direccion"),
                rs.getString("puesto"),
                rs.getString("fecha_contratacion"),
                rs.getBigDecimal("salario"),
                rs.getString("estado")
        );
    }
}
