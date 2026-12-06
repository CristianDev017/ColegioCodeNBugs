package colegio.services;

import colegio.dao.LibroDAO;
import colegio.dto.PeticionLibro;
import colegio.exception.ConflictoException;
import colegio.exception.DatosInvalidosException;
import colegio.exception.NoEncontradoException;
import colegio.model.Libro;

import java.sql.SQLException;
import java.util.List;

public class LibroService {

    private final LibroDAO dao = new LibroDAO();

    public List<Libro> listar(String buscar, int pagina, int tamano)
            throws SQLException {
        return dao.listar(limpiarBusqueda(buscar), pagina, tamano);
    }

    public int contar(String buscar) throws SQLException {
        return dao.contar(limpiarBusqueda(buscar));
    }

    public Libro buscarPorId(int idLibro)
            throws SQLException, DatosInvalidosException, NoEncontradoException {

        if (idLibro <= 0) {
            throw new DatosInvalidosException("ID de libro invalido");
        }

        Libro libro = dao.buscarPorId(idLibro);

        if (libro == null) {
            throw new NoEncontradoException("Libro no encontrado");
        }

        return libro;
    }

    public void crear(PeticionLibro datos)
            throws SQLException, DatosInvalidosException, ConflictoException {

        if (datos == null) {
            throw new DatosInvalidosException("Datos incompletos");
        }

        datos.validar();
        verificarRepetido(datos, 0);

        dao.crear(datos.getTitulo(), datos.getAutor(),
                datos.getEditorial(), datos.getCantidadTotal());
    }

    public void editar(int idLibro, PeticionLibro datos)
            throws SQLException, DatosInvalidosException,
            NoEncontradoException, ConflictoException {

        if (datos == null) {
            throw new DatosInvalidosException("Datos incompletos");
        }

        datos.validar();

        Libro actual = buscarPorId(idLibro);
        verificarRepetido(datos, idLibro);

        // Los que estan prestados ahora no se pueden quitar del total
        int prestados = actual.getCantidadTotal() - actual.getCantidadDisponible();

        if (datos.getCantidadTotal() < prestados) {
            throw new ConflictoException(
                    "La cantidad no puede ser menor a los libros prestados (" + prestados + ")"
            );
        }

        dao.editar(idLibro, datos.getTitulo(), datos.getAutor(),
                datos.getEditorial(), datos.getCantidadTotal());
    }

    public void cambiarEstado(int idLibro, Boolean activo)
            throws SQLException, DatosInvalidosException, NoEncontradoException {

        if (activo == null) {
            throw new DatosInvalidosException("Indica el estado del libro");
        }

        buscarPorId(idLibro);
        dao.cambiarEstado(idLibro, activo);
    }

    private void verificarRepetido(PeticionLibro datos, int idExcluir)
            throws SQLException, ConflictoException {

        if (dao.existeLibro(datos.getTitulo(), datos.getAutor(),
                datos.getEditorial(), idExcluir)) {
            throw new ConflictoException("Ya existe un libro con ese titulo, autor y editorial");
        }
    }

    private String limpiarBusqueda(String buscar) {
        if (buscar == null) {
            return "";
        }
        return buscar.trim();
    }
}