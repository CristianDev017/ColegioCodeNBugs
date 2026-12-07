package colegio.services;

import colegio.dao.LibroDAO;
import colegio.dao.PrestamoDAO;
import colegio.dto.PeticionConfiguracion;
import colegio.dto.PeticionPrestamo;
import colegio.exception.ConflictoException;
import colegio.exception.DatosInvalidosException;
import colegio.exception.NoEncontradoException;
import colegio.model.Configuracion;
import colegio.model.Devolucion;
import colegio.model.Libro;
import colegio.model.Multa;
import colegio.model.Prestamo;
import colegio.model.Prestatario;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class PrestamoService {

    private final PrestamoDAO dao = new PrestamoDAO();
    private final LibroDAO libroDao = new LibroDAO();

    public List<Prestamo> listar(String buscar, String estado, int pagina, int tamano)
            throws SQLException, DatosInvalidosException {
        return dao.listar(limpiarBusqueda(buscar), validarEstado(estado), pagina, tamano);
    }

    public int contar(String buscar, String estado)
            throws SQLException, DatosInvalidosException {
        return dao.contar(limpiarBusqueda(buscar), validarEstado(estado));
    }

    public List<Libro> listarLibrosDisponibles() throws SQLException {
        return dao.listarLibrosDisponibles();
    }

    public List<Prestatario> listarPrestatarios() throws SQLException {
        return dao.listarPrestatarios();
    }

    public Configuracion obtenerConfiguracion()
            throws SQLException, NoEncontradoException {

        Configuracion configuracion = dao.buscarConfiguracion();

        if (configuracion == null) {
            throw new NoEncontradoException("Falta la configuracion de la biblioteca");
        }

        return configuracion;
    }

    public void guardarConfiguracion(PeticionConfiguracion datos)
            throws SQLException, DatosInvalidosException {

        if (datos == null) {
            throw new DatosInvalidosException("Datos incompletos");
        }

        datos.validar();

        dao.guardarConfiguracion(datos.getDiasPrestamo(), datos.getMultaPorDia());
    }

    public void crear(PeticionPrestamo datos, int idUsuario)
            throws SQLException, DatosInvalidosException,
            NoEncontradoException, ConflictoException {

        if (datos == null) {
            throw new DatosInvalidosException("Datos incompletos");
        }

        datos.validar();

        Libro libro = libroDao.buscarPorId(datos.getIdLibro());

        if (libro == null) {
            throw new NoEncontradoException("Libro no encontrado");
        }

        if (!libro.isActivo()) {
            throw new ConflictoException("El libro esta inactivo");
        }

        if (libro.getCantidadDisponible() <= 0) {
            throw new ConflictoException("No hay ejemplares disponibles de este libro");
        }

        // Primero se busca como carne de estudiante y despues como DPI de maestro
        int idEstudiante = dao.buscarEstudiantePorCarnet(datos.getCodigo());
        int idEmpleado = 0;

        if (idEstudiante == 0) {
            idEmpleado = dao.buscarMaestroPorDpi(datos.getCodigo());
        }

        if (idEstudiante == 0 && idEmpleado == 0) {
            throw new NoEncontradoException(
                    "No hay un estudiante o maestro activo con ese carne o DPI"
            );
        }

        int dias = dao.buscarDiasPrestamo();

        if (dias <= 0) {
            throw new ConflictoException("Falta la configuracion de la biblioteca");
        }

        LocalDate hoy = LocalDate.now();

        boolean guardado = dao.crear(
                datos.getIdLibro(), idEstudiante, idEmpleado, idUsuario,
                hoy, hoy.plusDays(dias)
        );

        if (!guardado) {
            throw new ConflictoException("No hay ejemplares disponibles de este libro");
        }
    }

    public Devolucion devolver(int idPrestamo)
            throws SQLException, DatosInvalidosException,
            NoEncontradoException, ConflictoException {

        if (idPrestamo <= 0) {
            throw new DatosInvalidosException("ID de prestamo invalido");
        }

        String estado = dao.buscarEstado(idPrestamo);

        if (estado == null) {
            throw new NoEncontradoException("Prestamo no encontrado");
        }

        if (estado.equals("DEVUELTO")) {
            throw new ConflictoException("Este libro ya fue devuelto");
        }

        BigDecimal multaPorDia = dao.buscarMultaPorDia();

        if (multaPorDia == null) {
            throw new ConflictoException("Falta la configuracion de la biblioteca");
        }

        Devolucion devolucion = dao.devolver(idPrestamo, LocalDate.now(), multaPorDia);

        if (devolucion == null) {
            throw new ConflictoException("Este libro ya fue devuelto");
        }

        return devolucion;
    }

    public List<Multa> listarMultasPendientes() throws SQLException {
        return dao.listarMultasPendientes();
    }

    public void pagarMulta(int idMulta)
            throws SQLException, DatosInvalidosException,
            NoEncontradoException, ConflictoException {

        if (idMulta <= 0) {
            throw new DatosInvalidosException("ID de multa invalido");
        }

        String estado = dao.buscarEstadoMulta(idMulta);

        if (estado == null) {
            throw new NoEncontradoException("Multa no encontrada");
        }

        if (!dao.pagarMulta(idMulta)) {
            throw new ConflictoException("Esta multa ya fue pagada");
        }
    }

    private String validarEstado(String estado) throws DatosInvalidosException {

        if (estado == null || estado.isBlank()) {
            return "";
        }

        if (!estado.equals("ACTIVO") && !estado.equals("DEVUELTO")) {
            throw new DatosInvalidosException("Estado invalido");
        }

        return estado;
    }

    private String limpiarBusqueda(String buscar) {
        if (buscar == null) {
            return "";
        }
        return buscar.trim();
    }
}