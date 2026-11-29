
package colegio.services;

import colegio.dao.ActividadExtraDAO;
import colegio.dto.PeticionActividadExtra;
import colegio.exception.ConflictoException;
import colegio.exception.DatosInvalidosException;
import colegio.exception.NoEncontradoException;
import colegio.model.ActividadExtra;

import java.sql.SQLException;
import java.util.List;

public class ActividadExtraService {

    private final ActividadExtraDAO dao = new ActividadExtraDAO();

    public List<ActividadExtra> listar(int pagina, int tamano)
            throws SQLException {
        return dao.listar(pagina, tamano);
    }

    public int contar() throws SQLException {
        return dao.contar();
    }

    public ActividadExtra buscarPorId(int idActividad)
            throws SQLException, DatosInvalidosException,
            NoEncontradoException {

        if (idActividad <= 0) {
            throw new DatosInvalidosException("ID de actividad invalido");
        }

        ActividadExtra actividad = dao.buscarPorId(idActividad);

        if (actividad == null) {
            throw new NoEncontradoException("Actividad no encontrada");
        }

        return actividad;
    }

    public void crear(PeticionActividadExtra datos)
            throws SQLException, DatosInvalidosException,
            ConflictoException {

        validar(datos, 0);

        try {
            dao.crear(
                    datos.getNombre(),
                    datos.getCosto(),
                    datos.getCupoTotal()
            );

        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new ConflictoException(
                        "Ya existe una actividad con ese nombre"
                );
            }
            throw e;
        }
    }

    public void editar(int idActividad, PeticionActividadExtra datos)
            throws SQLException, DatosInvalidosException,
            NoEncontradoException, ConflictoException {

        buscarPorId(idActividad);
        validar(datos, idActividad);

        try {
            dao.editar(
                    idActividad,
                    datos.getNombre(),
                    datos.getCosto(),
                    datos.getCupoTotal()
            );

        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new ConflictoException(
                        "Ya existe una actividad con ese nombre"
                );
            }
            throw e;
        }
    }

    public void cambiarEstado(int idActividad, boolean activo)
            throws SQLException, DatosInvalidosException,
            NoEncontradoException {

        buscarPorId(idActividad);
        dao.cambiarEstado(idActividad, activo);
    }

    private void validar(PeticionActividadExtra datos, int idExcluir)
            throws SQLException, DatosInvalidosException,
            ConflictoException {

        if (datos == null) {
            throw new DatosInvalidosException(
                    "Ingresa los datos de la actividad"
            );
        }

        datos.validar();

        if (dao.existeNombre(datos.getNombre(), idExcluir)) {
            throw new ConflictoException(
                    "Ya existe una actividad con ese nombre"
            );
        }
    }
}
