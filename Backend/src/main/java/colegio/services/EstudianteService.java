package colegio.services;

import colegio.dao.EncargadoDAO;
import colegio.dao.EstudianteDAO;
import colegio.dao.FichaMedicaDAO;
import colegio.dao.UsuarioDAO;
import colegio.dto.PeticionEstudiante;
import colegio.dto.RespuestaEstudiante;
import colegio.exception.ConflictoException;
import colegio.exception.DatosInvalidosException;
import colegio.exception.NoEncontradoException;
import colegio.model.Estudiante;

import java.sql.SQLException;
import java.util.List;

public class EstudianteService {

    private final EstudianteDAO dao = new EstudianteDAO();
    private final FichaMedicaDAO fichaDao = new FichaMedicaDAO();
    private final EncargadoDAO encargadoDao = new EncargadoDAO();
    private final UsuarioDAO usuarioDao = new UsuarioDAO();

    public List<Estudiante> listar(String buscar, int pagina, int tamano) throws SQLException {
        return dao.listar(limpiarBusqueda(buscar), pagina, tamano);
    }

    public int contar(String buscar) throws SQLException {
        return dao.contar(limpiarBusqueda(buscar));
    }

    public RespuestaEstudiante buscarPorId(int idEstudiante)
            throws SQLException, DatosInvalidosException, NoEncontradoException {

        if (idEstudiante <= 0) {
            throw new DatosInvalidosException("Id invalido");
        }

        Estudiante estudiante = dao.buscarPorId(idEstudiante);

        if (estudiante == null) {
            throw new NoEncontradoException("Estudiante no encontrado");
        }

        return new RespuestaEstudiante(
                estudiante,
                fichaDao.buscarPorEstudiante(idEstudiante),
                encargadoDao.listarPorEstudiante(idEstudiante)
        );
    }

    public String crear(PeticionEstudiante datos)
            throws SQLException, DatosInvalidosException, ConflictoException {

        if (datos == null) {
            throw new DatosInvalidosException("Datos incompletos");
        }

        datos.validar();
        datos.validarCuenta();
        datos.validarEncargado();

        if (datos.getDpi() != null && dao.existeDpi(datos.getDpi(), 0)) {
            throw new ConflictoException("Ya existe un estudiante con ese DPI");
        }

        if (usuarioDao.existeCorreo(datos.getCorreo(), 0)) {
            throw new ConflictoException("El correo ya esta en uso");
        }

        return dao.crear(datos);
    }

    public void editar(int idEstudiante, PeticionEstudiante datos)
            throws SQLException, DatosInvalidosException, NoEncontradoException, ConflictoException {

        if (idEstudiante <= 0) {
            throw new DatosInvalidosException("Id invalido");
        }

        if (datos == null) {
            throw new DatosInvalidosException("Datos incompletos");
        }

        datos.validar();

        if (dao.buscarPorId(idEstudiante) == null) {
            throw new NoEncontradoException("Estudiante no encontrado");
        }

        if (datos.getDpi() != null && dao.existeDpi(datos.getDpi(), idEstudiante)) {
            throw new ConflictoException("Ya existe un estudiante con ese DPI");
        }

        dao.editar(idEstudiante, datos);
    }

    public void cambiarEstado(int idEstudiante, String estado)
            throws SQLException, DatosInvalidosException, NoEncontradoException {

        if (idEstudiante <= 0) {
            throw new DatosInvalidosException("Id invalido");
        }

        if (estado == null
                || (!estado.equals("ACTIVO")
                && !estado.equals("INACTIVO")
                && !estado.equals("GRADUADO"))) {
            throw new DatosInvalidosException("Estado invalido");
        }

        if (dao.buscarPorId(idEstudiante) == null) {
            throw new NoEncontradoException("Estudiante no encontrado");
        }

        dao.cambiarEstado(idEstudiante, estado);
    }

    private String limpiarBusqueda(String buscar) {
        if (buscar == null) {
            return "";
        }
        return buscar.trim();
    }
}