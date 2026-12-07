package colegio.dao;

import colegio.conexion.Conexion;
import colegio.model.Configuracion;
import colegio.model.Libro;
import colegio.model.Multa;
import colegio.model.Prestamo;
import colegio.model.Prestatario;

import colegio.model.Devolucion;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class PrestamoDAO {

    private static final String DESDE =
            "FROM prestamo p " +
                    "JOIN libro l ON l.id_libro = p.id_libro " +
                    "LEFT JOIN estudiante es ON es.id_estudiante = p.id_estudiante " +
                    "LEFT JOIN empleado em ON em.id_empleado = p.id_empleado " +
                    "LEFT JOIN multa m ON m.id_prestamo = p.id_prestamo ";

    public List<Prestamo> listar(String buscar, String estado, int pagina, int tamano)
            throws SQLException {

        List<Prestamo> lista = new ArrayList<>();

        String sql =
                "SELECT p.id_prestamo, l.titulo, " +
                        "IF(p.id_estudiante IS NULL, 'Maestro', 'Estudiante') AS tipo, " +
                        "COALESCE(es.carnet, em.dpi) AS documento, " +
                        "COALESCE(CONCAT(es.nombres, ' ', es.apellidos), " +
                        "CONCAT(em.nombres, ' ', em.apellidos)) AS prestatario, " +
                        "p.fecha_prestamo, p.fecha_esperada, p.fecha_devolucion, p.estado, " +
                        "GREATEST(DATEDIFF(COALESCE(p.fecha_devolucion, CURDATE()), " +
                        "p.fecha_esperada), 0) AS dias_atraso, " +
                        "IF(p.estado = 'ACTIVO', " +
                        "GREATEST(DATEDIFF(CURDATE(), p.fecha_esperada), 0) * " +
                        "COALESCE((SELECT multa_por_dia FROM config_biblioteca " +
                        "ORDER BY id_config DESC LIMIT 1), 0), " +
                        "COALESCE(m.monto, 0)) AS multa " +
                        DESDE + filtro(buscar, estado) +
                        "ORDER BY p.id_prestamo DESC LIMIT ? OFFSET ?";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            int posicion = colocarFiltro(ps, buscar, estado, 1);
            ps.setInt(posicion, tamano);
            ps.setInt(posicion + 1, (pagina - 1) * tamano);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Prestamo(
                            rs.getInt("id_prestamo"),
                            rs.getString("titulo"),
                            rs.getString("tipo"),
                            rs.getString("documento"),
                            rs.getString("prestatario"),
                            rs.getString("fecha_prestamo"),
                            rs.getString("fecha_esperada"),
                            rs.getString("fecha_devolucion"),
                            rs.getString("estado"),
                            rs.getInt("dias_atraso"),
                            rs.getBigDecimal("multa")
                    ));
                }
            }
        }

        return lista;
    }

    public int contar(String buscar, String estado) throws SQLException {

        String sql = "SELECT COUNT(*) " + DESDE + filtro(buscar, estado);

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            colocarFiltro(ps, buscar, estado, 1);

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    // Libros activos que todavia tienen ejemplares para prestar
    public List<Libro> listarLibrosDisponibles() throws SQLException {

        List<Libro> lista = new ArrayList<>();

        String sql =
                "SELECT id_libro, titulo, autor, editorial, " +
                        "cantidad_total, cantidad_disponible, activo FROM libro " +
                        "WHERE activo = 1 AND cantidad_disponible > 0 " +
                        "ORDER BY titulo, id_libro LIMIT 200";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(new Libro(
                        rs.getInt("id_libro"),
                        rs.getString("titulo"),
                        rs.getString("autor"),
                        rs.getString("editorial"),
                        rs.getInt("cantidad_total"),
                        rs.getInt("cantidad_disponible"),
                        rs.getBoolean("activo")
                ));
            }
        }

        return lista;
    }

    // Estudiantes y maestros activos para escoger en el formulario
    public List<Prestatario> listarPrestatarios() throws SQLException {

        List<Prestatario> lista = new ArrayList<>();

        String sql =
                "SELECT 'Estudiante' AS tipo, carnet AS documento, " +
                        "CONCAT(nombres, ' ', apellidos) AS nombre FROM estudiante " +
                        "WHERE estado = 'ACTIVO' " +
                        "UNION ALL " +
                        "SELECT 'Maestro', dpi, CONCAT(nombres, ' ', apellidos) FROM empleado " +
                        "WHERE puesto = 'Maestro' AND estado = 'ACTIVO' " +
                        "ORDER BY tipo, nombre LIMIT 2000";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(new Prestatario(
                        rs.getString("tipo"),
                        rs.getString("documento"),
                        rs.getString("nombre")
                ));
            }
        }

        return lista;
    }

    // Devuelve null si no hay configuracion guardada
    public Configuracion buscarConfiguracion() throws SQLException {

        String sql =
                "SELECT dias_prestamo, multa_por_dia FROM config_biblioteca " +
                        "ORDER BY id_config DESC LIMIT 1";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return new Configuracion(rs.getInt(1), rs.getBigDecimal(2));
            }
        }

        return null;
    }

    // Actualiza la configuracion que ya existe o crea la primera
    public void guardarConfiguracion(int diasPrestamo, BigDecimal multaPorDia)
            throws SQLException {

        String actualizar =
                "UPDATE config_biblioteca SET dias_prestamo = ?, multa_por_dia = ?, " +
                        "fecha_actualizacion = NOW() ORDER BY id_config DESC LIMIT 1";

        String insertar =
                "INSERT INTO config_biblioteca (dias_prestamo, multa_por_dia) VALUES (?, ?)";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement psActualizar = con.prepareStatement(actualizar);
             PreparedStatement psInsertar = con.prepareStatement(insertar)) {

            psActualizar.setInt(1, diasPrestamo);
            psActualizar.setBigDecimal(2, multaPorDia);

            if (psActualizar.executeUpdate() == 0) {
                psInsertar.setInt(1, diasPrestamo);
                psInsertar.setBigDecimal(2, multaPorDia);
                psInsertar.executeUpdate();
            }
        }
    }

    // Devuelve 0 si no hay configuracion guardada
    public int buscarDiasPrestamo() throws SQLException {

        String sql =
                "SELECT dias_prestamo FROM config_biblioteca " +
                        "ORDER BY id_config DESC LIMIT 1";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }
        }

        return 0;
    }

    // Devuelve 0 si no hay un estudiante activo con ese carne
    public int buscarEstudiantePorCarnet(String carnet) throws SQLException {

        String sql =
                "SELECT id_estudiante FROM estudiante " +
                        "WHERE carnet = ? AND estado = 'ACTIVO'";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, carnet);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }

        return 0;
    }

    // Devuelve 0 si no hay un maestro activo con ese DPI
    public int buscarMaestroPorDpi(String dpi) throws SQLException {

        String sql =
                "SELECT id_empleado FROM empleado " +
                        "WHERE dpi = ? AND puesto = 'Maestro' AND estado = 'ACTIVO'";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, dpi);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }

        return 0;
    }

    // Guarda el prestamo y baja un ejemplar disponible en la misma transaccion.
    // Devuelve false si el ultimo ejemplar ya se habia prestado
    public boolean crear(int idLibro, int idEstudiante, int idEmpleado,
                         int idUsuario, LocalDate fechaPrestamo,
                         LocalDate fechaEsperada)
            throws SQLException {

        String bajar =
                "UPDATE libro SET cantidad_disponible = cantidad_disponible - 1 " +
                        "WHERE id_libro = ? AND activo = 1 AND cantidad_disponible > 0";

        String insertar =
                "INSERT INTO prestamo (id_libro, id_estudiante, id_empleado, id_usuario, " +
                        "fecha_prestamo, fecha_esperada) " +
                        "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = Conexion.obtenerConexion()) {

            con.setAutoCommit(false);

            try (PreparedStatement psBajar = con.prepareStatement(bajar);
                 PreparedStatement psInsertar = con.prepareStatement(insertar)) {

                psBajar.setInt(1, idLibro);

                if (psBajar.executeUpdate() == 0) {
                    con.rollback();
                    return false;
                }

                psInsertar.setInt(1, idLibro);

                if (idEstudiante > 0) {
                    psInsertar.setInt(2, idEstudiante);
                    psInsertar.setNull(3, java.sql.Types.INTEGER);
                } else {
                    psInsertar.setNull(2, java.sql.Types.INTEGER);
                    psInsertar.setInt(3, idEmpleado);
                }

                psInsertar.setInt(4, idUsuario);
                psInsertar.setDate(5, Date.valueOf(fechaPrestamo));
                psInsertar.setDate(6, Date.valueOf(fechaEsperada));
                psInsertar.executeUpdate();

                con.commit();
                return true;

            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    // Devuelve null si el prestamo no existe
    public String buscarEstado(int idPrestamo) throws SQLException {

        String sql = "SELECT estado FROM prestamo WHERE id_prestamo = ?";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idPrestamo);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString(1);
                }
            }
        }

        return null;
    }

    // Devuelve null si no hay configuracion guardada
    public BigDecimal buscarMultaPorDia() throws SQLException {

        String sql =
                "SELECT multa_por_dia FROM config_biblioteca " +
                        "ORDER BY id_config DESC LIMIT 1";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getBigDecimal(1);
            }
        }

        return null;
    }

    // Marca el prestamo como devuelto, sube un ejemplar y, si hubo atraso,
    // guarda la multa. Devuelve null si el prestamo ya estaba devuelto
    public Devolucion devolver(int idPrestamo, LocalDate hoy, BigDecimal multaPorDia)
            throws SQLException {

        String marcar =
                "UPDATE prestamo SET fecha_devolucion = ?, estado = 'DEVUELTO' " +
                        "WHERE id_prestamo = ? AND estado = 'ACTIVO'";

        String datos =
                "SELECT id_libro, fecha_esperada FROM prestamo WHERE id_prestamo = ?";

        String subir =
                "UPDATE libro SET cantidad_disponible = cantidad_disponible + 1 " +
                        "WHERE id_libro = ?";

        String multar =
                "INSERT INTO multa (id_prestamo, dias_atraso, monto, fecha_generacion) " +
                        "VALUES (?, ?, ?, ?)";

        try (Connection con = Conexion.obtenerConexion()) {

            con.setAutoCommit(false);

            try (PreparedStatement psMarcar = con.prepareStatement(marcar);
                 PreparedStatement psDatos = con.prepareStatement(datos);
                 PreparedStatement psSubir = con.prepareStatement(subir);
                 PreparedStatement psMultar = con.prepareStatement(multar)) {

                psMarcar.setDate(1, Date.valueOf(hoy));
                psMarcar.setInt(2, idPrestamo);

                if (psMarcar.executeUpdate() == 0) {
                    con.rollback();
                    return null;
                }

                int idLibro;
                LocalDate esperada;

                psDatos.setInt(1, idPrestamo);

                try (ResultSet rs = psDatos.executeQuery()) {
                    rs.next();
                    idLibro = rs.getInt("id_libro");
                    esperada = rs.getDate("fecha_esperada").toLocalDate();
                }

                psSubir.setInt(1, idLibro);
                psSubir.executeUpdate();

                int dias = (int) Math.max(0, ChronoUnit.DAYS.between(esperada, hoy));
                BigDecimal monto = BigDecimal.ZERO;

                if (dias > 0) {
                    monto = multaPorDia.multiply(BigDecimal.valueOf(dias));

                    psMultar.setInt(1, idPrestamo);
                    psMultar.setInt(2, dias);
                    psMultar.setBigDecimal(3, monto);
                    psMultar.setDate(4, Date.valueOf(hoy));
                    psMultar.executeUpdate();
                }

                con.commit();
                return new Devolucion(dias, monto);

            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    // Multas que todavia no se han pagado
    public List<Multa> listarMultasPendientes() throws SQLException {

        List<Multa> lista = new ArrayList<>();

        String sql =
                "SELECT m.id_multa, l.titulo, " +
                        "IF(p.id_estudiante IS NULL, 'Maestro', 'Estudiante') AS tipo, " +
                        "COALESCE(es.carnet, em.dpi) AS documento, " +
                        "COALESCE(CONCAT(es.nombres, ' ', es.apellidos), " +
                        "CONCAT(em.nombres, ' ', em.apellidos)) AS prestatario, " +
                        "m.dias_atraso, m.monto, m.fecha_generacion " +
                        "FROM multa m " +
                        "JOIN prestamo p ON p.id_prestamo = m.id_prestamo " +
                        "JOIN libro l ON l.id_libro = p.id_libro " +
                        "LEFT JOIN estudiante es ON es.id_estudiante = p.id_estudiante " +
                        "LEFT JOIN empleado em ON em.id_empleado = p.id_empleado " +
                        "WHERE m.estado = 'PENDIENTE' " +
                        "ORDER BY m.id_multa";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(new Multa(
                        rs.getInt("id_multa"),
                        rs.getString("titulo"),
                        rs.getString("tipo"),
                        rs.getString("documento"),
                        rs.getString("prestatario"),
                        rs.getInt("dias_atraso"),
                        rs.getBigDecimal("monto"),
                        rs.getString("fecha_generacion")
                ));
            }
        }

        return lista;
    }

    // Devuelve null si la multa no existe
    public String buscarEstadoMulta(int idMulta) throws SQLException {

        String sql = "SELECT estado FROM multa WHERE id_multa = ?";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idMulta);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString(1);
                }
            }
        }

        return null;
    }

    // Devuelve false si la multa ya estaba pagada
    public boolean pagarMulta(int idMulta) throws SQLException {

        String sql =
                "UPDATE multa SET estado = 'PAGADA' " +
                        "WHERE id_multa = ? AND estado = 'PENDIENTE'";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idMulta);
            return ps.executeUpdate() > 0;
        }
    }

    private String filtro(String buscar, String estado) {
        boolean hayBusqueda = buscar != null && !buscar.isEmpty();
        boolean hayEstado = estado != null && !estado.isEmpty();

        if (!hayBusqueda && !hayEstado) {
            return "";
        }

        String condicion = "WHERE ";

        if (hayEstado) {
            condicion += "p.estado = ? ";
        }

        if (hayBusqueda) {
            condicion += (hayEstado ? "AND " : "") +
                    "(l.titulo LIKE ? OR es.carnet LIKE ? OR em.dpi LIKE ? " +
                    "OR CONCAT(es.nombres, ' ', es.apellidos) LIKE ? " +
                    "OR CONCAT(em.nombres, ' ', em.apellidos) LIKE ?) ";
        }

        return condicion;
    }

    private int colocarFiltro(PreparedStatement ps, String buscar, String estado,
                              int posicion) throws SQLException {

        if (estado != null && !estado.isEmpty()) {
            ps.setString(posicion++, estado);
        }

        if (buscar != null && !buscar.isEmpty()) {
            String patron = "%" + buscar + "%";

            for (int i = 0; i < 5; i++) {
                ps.setString(posicion++, patron);
            }
        }

        return posicion;
    }
}