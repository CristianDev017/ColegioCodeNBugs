
package colegio.services;

import colegio.dao.AsignacionMaestroDAO;
import colegio.dto.PeticionAsignacionMaestro;
import colegio.exception.ConflictoException;
import colegio.exception.DatosInvalidosException;
import colegio.exception.NoEncontradoException;
import colegio.model.AsignacionMaestro;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class AsignacionMaestroService {

    private final AsignacionMaestroDAO dao =
            new AsignacionMaestroDAO();

    public List<AsignacionMaestro> listar(int pagina, int tamano)
            throws SQLException {
        return dao.listar(pagina, tamano);
    }

    public int contar() throws SQLException {
        return dao.contar();
    }

    public List<Map<String, Object>> listarMaestros()
            throws SQLException {
        return dao.listarMaestros();
    }

    public List<Map<String, Object>> listarCursos()
            throws SQLException {
        return dao.listarCursos();
    }

    public void crear(PeticionAsignacionMaestro datos)
            throws SQLException, DatosInvalidosException,
            ConflictoException {

        validar(datos, 0);

        try {
            dao.crear(datos.getIdEmpleado(),
                    datos.getIdCurriculoCurso(), datos.getIdSeccion());

        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new ConflictoException(
                        "Este curso ya tiene un maestro asignado en la seccion"
                );
            }
            throw e;
        }
    }

    public void editar(int idAsignacion,
                       PeticionAsignacionMaestro datos)
            throws SQLException, DatosInvalidosException,
            NoEncontradoException, ConflictoException {

        if (idAsignacion <= 0) {
            throw new DatosInvalidosException(
                    "ID de asignacion invalido"
            );
        }

        if (!dao.existeAsignacion(idAsignacion)) {
            throw new NoEncontradoException(
                    "Asignacion no encontrada"
            );
        }

        validar(datos, idAsignacion);

        try {
            dao.editar(
                    idAsignacion,
                    datos.getIdEmpleado(),
                    datos.getIdCurriculoCurso(),
                    datos.getIdSeccion()
            );

        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new ConflictoException(
                        "Este curso ya tiene un maestro asignado en la seccion"
                );
            }
            throw e;
        }
    }

    public void eliminar(int idAsignacion)
            throws SQLException, DatosInvalidosException,
            NoEncontradoException, ConflictoException {

        if (idAsignacion <= 0) {
            throw new DatosInvalidosException(
                    "ID de asignacion invalido"
            );
        }

        try {
            if (!dao.eliminar(idAsignacion)) {
                throw new NoEncontradoException(
                        "Asignacion no encontrada"
                );
            }

        } catch (SQLException e) {
            if (e.getErrorCode() == 1451) {
                throw new ConflictoException(
                        "No se puede eliminar una asignacion que ya tiene registros asociados"
                );
            }
            throw e;
        }
    }

    private void validar(PeticionAsignacionMaestro datos,
                         int idExcluir)
            throws SQLException, DatosInvalidosException,
            ConflictoException {

        if (datos == null) {
            throw new DatosInvalidosException(
                    "Ingresa los datos de la asignacion"
            );
        }

        datos.validar();

        if (!dao.esMaestro(datos.getIdEmpleado())) {
            throw new DatosInvalidosException(
                    "El empleado no es un maestro"
            );
        }

        if (!dao.mismaSeccionYCurriculo(
                datos.getIdCurriculoCurso(),
                datos.getIdSeccion())) {

            throw new DatosInvalidosException(
                    "El curso y la seccion no corresponden al mismo grado y ciclo"
            );
        }

        if (dao.existeDuplicado(
                datos.getIdCurriculoCurso(),
                datos.getIdSeccion(),
                idExcluir)) {

            throw new ConflictoException(
                    "Este curso ya tiene un maestro asignado en la seccion"
            );
        }
    }
}
