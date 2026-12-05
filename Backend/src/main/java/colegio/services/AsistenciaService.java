package colegio.services;

import colegio.dao.AsistenciaDAO;
import colegio.dto.PeticionAsistencia;
import colegio.exception.ConflictoException;
import colegio.exception.DatosInvalidosException;
import colegio.exception.NoEncontradoException;
import colegio.model.AsistenciaAlumno;
import colegio.model.HistorialAsistencia;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class AsistenciaService {

    private final AsistenciaDAO dao = new AsistenciaDAO();
    private final CursoDocenteService cursoService = new CursoDocenteService();

    // Solo se toma asistencia del dia de hoy, la fecha la pone el servidor
    public LocalDate hoy() {
        return LocalDate.now();
    }

    public List<AsistenciaAlumno> listar(int idAsignacion, int idUsuario,
                                         String buscar, int pagina, int tamano)
            throws SQLException, DatosInvalidosException, NoEncontradoException {

        cursoService.buscarCurso(idAsignacion, idUsuario);
        return dao.listar(idAsignacion, hoy(), limpiarBusqueda(buscar), pagina, tamano);
    }

    public int contar(int idAsignacion, int idUsuario, String buscar)
            throws SQLException, DatosInvalidosException, NoEncontradoException {
        return cursoService.contarAlumnos(idAsignacion, idUsuario, buscar);
    }

    public List<HistorialAsistencia> listarHistorial(int idAsignacion, int idUsuario,
                                                     String buscar, int pagina, int tamano)
            throws SQLException, DatosInvalidosException, NoEncontradoException {

        cursoService.buscarCurso(idAsignacion, idUsuario);
        return dao.listarHistorial(idAsignacion, limpiarBusqueda(buscar), pagina, tamano);
    }

    public int contarHistorial(int idAsignacion, int idUsuario, String buscar)
            throws SQLException, DatosInvalidosException, NoEncontradoException {

        cursoService.buscarCurso(idAsignacion, idUsuario);
        return dao.contarHistorial(idAsignacion, limpiarBusqueda(buscar));
    }

    public void guardar(PeticionAsistencia datos, int idUsuario)
            throws SQLException, DatosInvalidosException, NoEncontradoException,
            ConflictoException {

        if (datos == null) {
            throw new DatosInvalidosException("Datos incompletos");
        }

        datos.validar();

        cursoService.buscarCurso(datos.getIdAsignacion(), idUsuario);

        int enNomina = dao.contarEnNomina(datos.getIdAsignacion(), datos.getRegistros());

        if (enNomina != datos.getRegistros().size()) {
            throw new DatosInvalidosException(
                    "Hay estudiantes que no pertenecen a la seccion"
            );
        }

        int yaRegistradas = dao.contarRegistradas(
                datos.getIdAsignacion(), hoy(), datos.getRegistros()
        );

        if (yaRegistradas > 0) {
            throw new ConflictoException(
                    "La asistencia de hoy ya fue registrada y no se puede modificar"
            );
        }

        dao.guardar(datos.getIdAsignacion(), hoy(), datos.getRegistros());
    }

    private String limpiarBusqueda(String buscar) {
        if (buscar == null) {
            return "";
        }
        return buscar.trim();
    }
}