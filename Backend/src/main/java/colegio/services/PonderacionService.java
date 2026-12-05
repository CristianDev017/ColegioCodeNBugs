package colegio.services;

import colegio.dao.PonderacionDAO;
import colegio.dto.PeticionPonderacion;
import colegio.exception.ConflictoException;
import colegio.exception.DatosInvalidosException;
import colegio.exception.NoEncontradoException;
import colegio.model.Ponderacion;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class PonderacionService {

    private final PonderacionDAO dao = new PonderacionDAO();
    private final CursoDocenteService cursoService = new CursoDocenteService();

    public List<Ponderacion> listar(int idAsignacion, int idUsuario, int pagina, int tamano)
            throws SQLException, DatosInvalidosException, NoEncontradoException {

        cursoService.buscarCurso(idAsignacion, idUsuario);
        return dao.listar(idAsignacion, pagina, tamano);
    }

    public int contar(int idAsignacion, int idUsuario)
            throws SQLException, DatosInvalidosException, NoEncontradoException {

        cursoService.buscarCurso(idAsignacion, idUsuario);
        return dao.contar(idAsignacion);
    }

    public BigDecimal totalAsignado(int idAsignacion) throws SQLException {
        return dao.sumarPorcentajes(idAsignacion, 0);
    }

    public void crear(PeticionPonderacion datos, int idUsuario)
            throws SQLException, DatosInvalidosException,
            NoEncontradoException, ConflictoException {

        if (datos == null) {
            throw new DatosInvalidosException("Datos incompletos");
        }

        datos.validar();

        cursoService.buscarCurso(datos.getIdAsignacion(), idUsuario);
        verificarSuma(datos.getIdAsignacion(), 0, datos.getPorcentaje());

        dao.crear(datos.getIdAsignacion(), datos.getNombre(),
                datos.getPorcentaje(), datos.getNotaMaxima());
    }

    public void editar(int idPonderacion, PeticionPonderacion datos, int idUsuario)
            throws SQLException, DatosInvalidosException,
            NoEncontradoException, ConflictoException {

        if (datos == null) {
            throw new DatosInvalidosException("Datos incompletos");
        }

        datos.validarDatos();

        Ponderacion actual = buscarPropia(idPonderacion, idUsuario);
        verificarSuma(actual.getIdAsignacion(), idPonderacion, datos.getPorcentaje());

        dao.editar(idPonderacion, datos.getNombre(),
                datos.getPorcentaje(), datos.getNotaMaxima());
    }

    public void eliminar(int idPonderacion, int idUsuario)
            throws SQLException, DatosInvalidosException,
            NoEncontradoException, ConflictoException {

        buscarPropia(idPonderacion, idUsuario);

        if (dao.tieneNotas(idPonderacion)) {
            throw new ConflictoException("La actividad ya tiene notas registradas");
        }

        dao.eliminar(idPonderacion);
    }

    // Busca la ponderacion y comprueba que su curso sea del maestro
    private Ponderacion buscarPropia(int idPonderacion, int idUsuario)
            throws SQLException, DatosInvalidosException, NoEncontradoException {

        if (idPonderacion <= 0) {
            throw new DatosInvalidosException("ID de actividad invalido");
        }

        Ponderacion ponderacion = dao.buscarPorId(idPonderacion);

        if (ponderacion == null) {
            throw new NoEncontradoException("Actividad no encontrada");
        }

        cursoService.buscarCurso(ponderacion.getIdAsignacion(), idUsuario);

        return ponderacion;
    }

    private void verificarSuma(int idAsignacion, int idExcluir, BigDecimal nuevo)
            throws SQLException, ConflictoException {

        BigDecimal usado = dao.sumarPorcentajes(idAsignacion, idExcluir);
        BigDecimal disponible = new BigDecimal("100").subtract(usado);

        if (nuevo.compareTo(disponible) > 0) {
            throw new ConflictoException(
                    "La suma de porcentajes no puede pasar de 100. Disponible: " + disponible
            );
        }
    }
}