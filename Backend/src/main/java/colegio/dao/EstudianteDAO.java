package colegio.dao;

import colegio.conexion.Conexion;
import colegio.dto.PeticionEncargado;
import colegio.dto.PeticionEstudiante;
import colegio.model.Estudiante;

import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

public class EstudianteDAO {

    private final UsuarioDAO usuarioDao = new UsuarioDAO();
    private final FichaMedicaDAO fichaDao = new FichaMedicaDAO();
    private final EncargadoDAO encargadoDao = new EncargadoDAO();

    public List<Estudiante> listar(String buscar, int pagina, int tamano) throws SQLException {

        List<Estudiante> estudiantes = new ArrayList<>();
        String sql = "SELECT * FROM estudiante" + filtro(buscar)
                + " ORDER BY apellidos, nombres LIMIT ? OFFSET ?";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            int posicion = colocarFiltro(ps, buscar);
            ps.setInt(posicion, tamano);
            ps.setInt(posicion + 1, (pagina - 1) * tamano);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    estudiantes.add(convertirEstudiante(rs));
                }
            }
        }
        return estudiantes;
    }

    public int contar(String buscar) throws SQLException {

        String sql = "SELECT COUNT(*) FROM estudiante" + filtro(buscar);

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            colocarFiltro(ps, buscar);

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    public Estudiante buscarPorId(int idEstudiante) throws SQLException {
        try (Connection con = Conexion.obtenerConexion()) {
            return buscarPorId(con, idEstudiante);
        }
    }

    public Estudiante buscarPorId(Connection con, int idEstudiante) throws SQLException {

        String sql = "SELECT * FROM estudiante WHERE id_estudiante = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idEstudiante);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return convertirEstudiante(rs);
                }
            }
        }
        return null;
    }

    public Estudiante buscarPorCarnet(String carnet) throws SQLException {

        String sql = "SELECT * FROM estudiante WHERE carnet = ?";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, carnet);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return convertirEstudiante(rs);
                }
            }
        }
        return null;
    }

    public boolean existeDpi(String dpi, int idExcluir) throws SQLException {

        String sql = "SELECT 1 FROM estudiante WHERE dpi = ? AND id_estudiante <> ?";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, dpi);
            ps.setInt(2, idExcluir);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public String crear(PeticionEstudiante datos) throws SQLException {

        try (Connection con = Conexion.obtenerConexion()) {

            con.setAutoCommit(false);

            try {
                int idRol = buscarIdRol(con, "ESTUDIANTE");
                String carnet = generarCarnet(con);

                String password = Base64.getEncoder().encodeToString(
                        carnet.getBytes(StandardCharsets.UTF_8)
                );

                int idUsuario = usuarioDao.crear(con, idRol, carnet, datos.getCorreo(), password);
                int idEstudiante = insertar(con, idUsuario, carnet, datos);

                fichaDao.crear(con, idEstudiante, datos);

                PeticionEncargado encargado = datos.getEncargado();
                int idEncargado = encargadoDao.buscarOCrear(con, encargado);
                encargadoDao.vincular(con, idEstudiante, idEncargado, encargado.getParentesco(), true);

                con.commit();
                return carnet;

            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    public void editar(int idEstudiante, PeticionEstudiante datos) throws SQLException {

        try (Connection con = Conexion.obtenerConexion()) {

            con.setAutoCommit(false);

            try {
                String sql = "UPDATE estudiante SET nombres = ?, apellidos = ?, "
                        + "dpi = ?, fecha_nacimiento = ?, genero = ?, direccion = ? "
                        + "WHERE id_estudiante = ?";

                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setString(1, datos.getNombres());
                    ps.setString(2, datos.getApellidos());
                    ponerTexto(ps, 3, datos.getDpi());
                    ps.setString(4, datos.getFechaNacimiento());
                    ps.setString(5, datos.getGenero());
                    ponerTexto(ps, 6, datos.getDireccion());
                    ps.setInt(7, idEstudiante);
                    ps.executeUpdate();
                }

                fichaDao.editar(con, idEstudiante, datos);

                con.commit();

            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    public void cambiarEstado(int idEstudiante, String estado) throws SQLException {

        try (Connection con = Conexion.obtenerConexion()) {

            con.setAutoCommit(false);

            try {
                Estudiante estudiante = buscarPorId(con, idEstudiante);

                String sql = "UPDATE estudiante SET estado = ? WHERE id_estudiante = ?";

                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setString(1, estado);
                    ps.setInt(2, idEstudiante);
                    ps.executeUpdate();
                }

                if (!estado.equals("GRADUADO")) {
                    String estadoCuenta = estado.equals("ACTIVO") ? "ACTIVO" : "INACTIVO";
                    usuarioDao.cambiarEstado(con, estudiante.getIdUsuario(), estadoCuenta);
                }

                con.commit();

            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    private String filtro(String buscar) {
        if (buscar == null || buscar.isEmpty()) {
            return "";
        }
        return " WHERE CONCAT(nombres, ' ', apellidos) LIKE ? OR carnet LIKE ? OR dpi LIKE ?";
    }

    private int colocarFiltro(PreparedStatement ps, String buscar) throws SQLException {
        if (buscar == null || buscar.isEmpty()) {
            return 1;
        }

        String patron = "%" + buscar + "%";
        ps.setString(1, patron);
        ps.setString(2, patron);
        ps.setString(3, patron);
        return 4;
    }

    private int buscarIdRol(Connection con, String rol) throws SQLException {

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

    private String generarCarnet(Connection con) throws SQLException {

        String anio = String.valueOf(LocalDate.now().getYear());
        String sql = "SELECT MAX(carnet) FROM estudiante WHERE carnet LIKE ? FOR UPDATE";
        int siguiente = 1;

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, anio + "-%");

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                String ultimo = rs.getString(1);

                if (ultimo != null) {
                    siguiente = Integer.parseInt(ultimo.substring(5)) + 1;
                }
            }
        }

        return anio + "-" + String.format("%04d", siguiente);
    }

    private int insertar(Connection con, int idUsuario, String carnet,
                         PeticionEstudiante datos) throws SQLException {

        String sql = "INSERT INTO estudiante (id_usuario, carnet, nombres, apellidos, "
                + "dpi, fecha_nacimiento, genero, direccion) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, idUsuario);
            ps.setString(2, carnet);
            ps.setString(3, datos.getNombres());
            ps.setString(4, datos.getApellidos());
            ponerTexto(ps, 5, datos.getDpi());
            ps.setString(6, datos.getFechaNacimiento());
            ps.setString(7, datos.getGenero());
            ponerTexto(ps, 8, datos.getDireccion());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }

        throw new SQLException("No se pudo obtener el ID del estudiante");
    }

    private void ponerTexto(PreparedStatement ps, int posicion, String valor)
            throws SQLException {

        if (valor == null) {
            ps.setNull(posicion, Types.VARCHAR);
        } else {
            ps.setString(posicion, valor);
        }
    }

    private Estudiante convertirEstudiante(ResultSet rs) throws SQLException {

        return new Estudiante(
                rs.getInt("id_estudiante"),
                rs.getInt("id_usuario"),
                rs.getString("carnet"),
                rs.getString("nombres"),
                rs.getString("apellidos"),
                rs.getString("dpi"),
                rs.getString("fecha_nacimiento"),
                rs.getString("genero"),
                rs.getString("direccion"),
                rs.getString("estado")
        );
    }
}