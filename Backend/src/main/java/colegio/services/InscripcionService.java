package colegio.services;

import colegio.dao.EstudianteDAO;
import colegio.dao.InscripcionDAO;
import colegio.dao.SeccionDAO;
import colegio.dto.PeticionInscripcion;
import colegio.exception.ConflictoException;
import colegio.exception.DatosInvalidosException;
import colegio.exception.NoEncontradoException;
import colegio.model.Estudiante;
import colegio.model.Inscripcion;
import colegio.model.Seccion;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class InscripcionService {

    private final InscripcionDAO dao = new InscripcionDAO();
    private final EstudianteDAO estudianteDao = new EstudianteDAO();
    private final SeccionDAO seccionDao = new SeccionDAO();

    public List<Inscripcion> listar(String buscar, int pagina, int tamano)
            throws SQLException {
        return dao.listar(limpiarBusqueda(buscar), pagina, tamano);
    }

    public int contar(String buscar) throws SQLException {
        return dao.contar(limpiarBusqueda(buscar));
    }

    public List<Map<String, Object>> listarSeccionesDisponibles()
            throws SQLException {
        return dao.listarSeccionesDisponibles();
    }

    public List<Map<String, Object>> listarEstudiantesDisponibles(String buscar, int idSeccion)
            throws SQLException {
        return dao.listarEstudiantesDisponibles(limpiarBusqueda(buscar), idSeccion);
    }

    public void crear(PeticionInscripcion datos, int idUsuario)
            throws SQLException, DatosInvalidosException,
            NoEncontradoException, ConflictoException {

        if (datos == null) {
            throw new DatosInvalidosException("Datos incompletos");
        }

        datos.validar();

        Estudiante estudiante = estudianteDao.buscarPorCarnet(datos.getCarnet());

        if (estudiante == null) {
            throw new NoEncontradoException("No existe un estudiante con ese carne");
        }

        if (!estudiante.getEstado().equals("ACTIVO")) {
            throw new ConflictoException("Solo se pueden inscribir estudiantes activos");
        }

        Seccion seccion = validarSeccion(datos.getIdSeccion());

        if (dao.existeEnCiclo(estudiante.getIdEstudiante(), seccion.getIdCiclo())) {
            throw new ConflictoException(
                    "El estudiante ya esta inscrito en ese ciclo escolar"
            );
        }

        try {
            if (!dao.crear(estudiante.getIdEstudiante(), seccion.getIdSeccion(), idUsuario)) {
                throw new ConflictoException("La seccion ya no tiene cupo disponible");
            }
        } catch (SQLException e) {
            // 1062 es llave duplicada, pasa si dos personas inscriben a la vez
            if (e.getErrorCode() == 1062) {
                throw new ConflictoException(
                        "El estudiante ya esta inscrito en ese ciclo escolar"
                );
            }
            throw e;
        }
    }

    public void cambiarSeccion(int idInscripcion, PeticionInscripcion datos)
            throws SQLException, DatosInvalidosException,
            NoEncontradoException, ConflictoException {

        if (datos == null) {
            throw new DatosInvalidosException("Datos incompletos");
        }

        datos.validarSeccion();

        Inscripcion inscripcion = buscarPorId(idInscripcion);

        if (inscripcion.getEstadoCiclo().equals("CERRADO")) {
            throw new ConflictoException(
                    "No puedes modificar inscripciones de un ciclo cerrado"
            );
        }

        if (!inscripcion.getEstado().equals("ACTIVA")) {
            throw new ConflictoException(
                    "Solo se puede cambiar de seccion una inscripcion activa"
            );
        }

        if (inscripcion.getIdSeccion() == datos.getIdSeccion()) {
            throw new ConflictoException("El estudiante ya esta en esa seccion");
        }

        Seccion nueva = validarSeccion(datos.getIdSeccion());

        // La inscripcion es de un ciclo, no se puede pasar a otro
        if (nueva.getIdCiclo() != inscripcion.getIdCiclo()) {
            throw new ConflictoException(
                    "La seccion debe ser del mismo ciclo escolar"
            );
        }

        if (!dao.cambiarSeccion(idInscripcion, nueva.getIdSeccion())) {
            throw new ConflictoException("La seccion ya no tiene cupo disponible");
        }
    }

    public void cambiarEstado(int idInscripcion, String estado)
            throws SQLException, DatosInvalidosException,
            NoEncontradoException, ConflictoException {

        if (estado == null
                || (!estado.equals("ACTIVA") && !estado.equals("RETIRADA"))) {
            throw new DatosInvalidosException("Estado invalido");
        }

        Inscripcion inscripcion = buscarPorId(idInscripcion);

        if (inscripcion.getEstadoCiclo().equals("CERRADO")) {
            throw new ConflictoException(
                    "No puedes modificar inscripciones de un ciclo cerrado"
            );
        }

        if (inscripcion.getEstado().equals(estado)) {
            throw new ConflictoException("La inscripcion ya tiene ese estado");
        }

        if (estado.equals("RETIRADA")) {
            dao.retirar(idInscripcion);
            return;
        }

        Estudiante estudiante = estudianteDao.buscarPorId(inscripcion.getIdEstudiante());

        if (estudiante == null || !estudiante.getEstado().equals("ACTIVO")) {
            throw new ConflictoException(
                    "Solo se pueden reactivar inscripciones de estudiantes activos"
            );
        }

        validarSeccion(inscripcion.getIdSeccion());

        if (!dao.reactivar(idInscripcion, inscripcion.getIdSeccion())) {
            throw new ConflictoException("La seccion ya no tiene cupo disponible");
        }
    }

    private Inscripcion buscarPorId(int idInscripcion)
            throws SQLException, DatosInvalidosException, NoEncontradoException {

        if (idInscripcion <= 0) {
            throw new DatosInvalidosException("ID de inscripcion invalido");
        }

        Inscripcion inscripcion = dao.buscarPorId(idInscripcion);

        if (inscripcion == null) {
            throw new NoEncontradoException("Inscripcion no encontrada");
        }

        return inscripcion;
    }

    // Revisa que la seccion exista y que se pueda inscribir en ella
    private Seccion validarSeccion(int idSeccion)
            throws SQLException, NoEncontradoException, ConflictoException {

        Seccion seccion = seccionDao.buscarPorId(idSeccion);

        if (seccion == null) {
            throw new NoEncontradoException("Seccion no encontrada");
        }

        if (!seccion.isActivo()) {
            throw new ConflictoException("La seccion esta inactiva");
        }

        String estadoCiclo = seccionDao.obtenerEstadoCicloGrado(seccion.getIdCicloGrado());

        if (estadoCiclo == null) {
            throw new ConflictoException(
                    "El grado de la seccion no esta habilitado en ese ciclo"
            );
        }

        if (estadoCiclo.equals("CERRADO")) {
            throw new ConflictoException(
                    "No se puede inscribir en un ciclo cerrado"
            );
        }

        return seccion;
    }

    private String limpiarBusqueda(String buscar) {
        if (buscar == null) {
            return "";
        }
        return buscar.trim();
    }
}