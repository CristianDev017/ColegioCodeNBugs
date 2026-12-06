package colegio.dao;

import colegio.conexion.Conexion;
import colegio.model.Libro;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class LibroDAO {

    private static final String COLUMNAS =
            "SELECT id_libro, titulo, autor, editorial, " +
                    "cantidad_total, cantidad_disponible, activo FROM libro ";

    public List<Libro> listar(String buscar, int pagina, int tamano)
            throws SQLException {

        List<Libro> lista = new ArrayList<>();

        String sql = COLUMNAS + filtro(buscar) +
                "ORDER BY titulo, id_libro LIMIT ? OFFSET ?";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            int posicion = colocarFiltro(ps, buscar, 1);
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

        String sql = "SELECT COUNT(*) FROM libro " + filtro(buscar);

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            colocarFiltro(ps, buscar, 1);

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    public Libro buscarPorId(int idLibro) throws SQLException {

        String sql = COLUMNAS + "WHERE id_libro = ?";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idLibro);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return convertir(rs);
                }
            }
        }

        return null;
    }

    // Mismo titulo, autor y editorial, sin contar el libro que se edita
    public boolean existeLibro(String titulo, String autor, String editorial,
                               int idExcluir) throws SQLException {

        String sql =
                "SELECT 1 FROM libro WHERE titulo = ? AND autor = ? " +
                        "AND editorial = ? AND id_libro <> ?";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, titulo);
            ps.setString(2, autor);
            ps.setString(3, editorial);
            ps.setInt(4, idExcluir);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // Un libro nuevo empieza con todos sus ejemplares disponibles
    public void crear(String titulo, String autor, String editorial,
                      int cantidadTotal) throws SQLException {

        String sql =
                "INSERT INTO libro (titulo, autor, editorial, " +
                        "cantidad_total, cantidad_disponible) VALUES (?, ?, ?, ?, ?)";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, titulo);
            ps.setString(2, autor);
            ps.setString(3, editorial);
            ps.setInt(4, cantidadTotal);
            ps.setInt(5, cantidadTotal);
            ps.executeUpdate();
        }
    }

    // Los disponibles suben o bajan igual que el total
    public void editar(int idLibro, String titulo, String autor, String editorial,
                       int cantidadTotal) throws SQLException {

        String sql =
                "UPDATE libro SET titulo = ?, autor = ?, editorial = ?, " +
                        "cantidad_disponible = cantidad_disponible + (? - cantidad_total), " +
                        "cantidad_total = ? WHERE id_libro = ?";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, titulo);
            ps.setString(2, autor);
            ps.setString(3, editorial);
            ps.setInt(4, cantidadTotal);
            ps.setInt(5, cantidadTotal);
            ps.setInt(6, idLibro);
            ps.executeUpdate();
        }
    }

    public void cambiarEstado(int idLibro, boolean activo) throws SQLException {

        String sql = "UPDATE libro SET activo = ? WHERE id_libro = ?";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setBoolean(1, activo);
            ps.setInt(2, idLibro);
            ps.executeUpdate();
        }
    }

    private String filtro(String buscar) {
        if (buscar == null || buscar.isEmpty()) {
            return "";
        }
        return "WHERE (titulo LIKE ? OR autor LIKE ? OR editorial LIKE ?) ";
    }

    private int colocarFiltro(PreparedStatement ps, String buscar, int posicion)
            throws SQLException {

        if (buscar != null && !buscar.isEmpty()) {
            String patron = "%" + buscar + "%";
            ps.setString(posicion++, patron);
            ps.setString(posicion++, patron);
            ps.setString(posicion++, patron);
        }

        return posicion;
    }

    private Libro convertir(ResultSet rs) throws SQLException {
        return new Libro(
                rs.getInt("id_libro"),
                rs.getString("titulo"),
                rs.getString("autor"),
                rs.getString("editorial"),
                rs.getInt("cantidad_total"),
                rs.getInt("cantidad_disponible"),
                rs.getBoolean("activo")
        );
    }
}