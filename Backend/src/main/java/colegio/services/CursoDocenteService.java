package colegio.services;

import colegio.dao.CursoDocenteDAO;
import colegio.exception.DatosInvalidosException;
import colegio.exception.NoEncontradoException;
import colegio.model.AlumnoSeccion;
import colegio.model.CursoDocente;

import java.sql.SQLException;
import java.util.List;

public class CursoDocenteService {

    private final CursoDocenteDAO dao = new CursoDocenteDAO();

    public List<CursoDocente> listar(int idUsuario, int pagina, int tamano)
            throws SQLException {
        return dao.listar(idUsuario, pagina, tamano);
    }

    public int contar(int idUsuario) throws SQLException {
        return dao.contar(idUsuario);
    }

    public CursoDocente buscarCurso(int idAsignacion, int idUsuario)
            throws SQLException, DatosInvalidosException, NoEncontradoException {

        if (idAsignacion <= 0) {
            throw new DatosInvalidosException("ID de asignacion invalido");
        }

        CursoDocente curso = dao.buscarPropio(idAsignacion, idUsuario);

        // Si es de otro maestro se responde igual que si no existiera
        if (curso == null) {
            throw new NoEncontradoException("Curso no encontrado");
        }

        return curso;
    }

    public List<AlumnoSeccion> listarAlumnos(int idAsignacion, int idUsuario,
                                             String buscar, int pagina, int tamano)
            throws SQLException, DatosInvalidosException, NoEncontradoException {

        buscarCurso(idAsignacion, idUsuario);
        return dao.listarAlumnos(idAsignacion, limpiarBusqueda(buscar), pagina, tamano);
    }

    public int contarAlumnos(int idAsignacion, int idUsuario, String buscar)
            throws SQLException, DatosInvalidosException, NoEncontradoException {

        buscarCurso(idAsignacion, idUsuario);
        return dao.contarAlumnos(idAsignacion, limpiarBusqueda(buscar));
    }

    private String limpiarBusqueda(String buscar) {
        if (buscar == null) {
            return "";
        }
        return buscar.trim();
    }
}