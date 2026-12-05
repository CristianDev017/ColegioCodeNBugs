package colegio.services;

import colegio.dao.NotaDAO;
import colegio.dao.PonderacionDAO;
import colegio.dto.PeticionNota;
import colegio.dto.RegistroNota;
import colegio.exception.ConflictoException;
import colegio.exception.DatosInvalidosException;
import colegio.exception.NoEncontradoException;
import colegio.model.CursoDocente;
import colegio.model.NotaAlumno;
import colegio.model.Ponderacion;

import java.sql.SQLException;
import java.util.List;

public class NotaService {

    private final NotaDAO dao = new NotaDAO();
    private final PonderacionDAO ponderacionDao = new PonderacionDAO();
    private final CursoDocenteService cursoService = new CursoDocenteService();

    public List<NotaAlumno> listar(int idPonderacion, int idUsuario, String buscar,
                                   int pagina, int tamano)
            throws SQLException, DatosInvalidosException, NoEncontradoException {

        buscarPonderacion(idPonderacion, idUsuario);
        return dao.listar(idPonderacion, limpiarBusqueda(buscar), pagina, tamano);
    }

    public int contar(int idPonderacion, int idUsuario, String buscar)
            throws SQLException, DatosInvalidosException, NoEncontradoException {

        Ponderacion ponderacion = buscarPonderacion(idPonderacion, idUsuario);
        return cursoService.contarAlumnos(ponderacion.getIdAsignacion(), idUsuario, buscar);
    }

    public void guardar(PeticionNota datos, int idUsuario)
            throws SQLException, DatosInvalidosException,
            NoEncontradoException, ConflictoException {

        if (datos == null) {
            throw new DatosInvalidosException("Datos incompletos");
        }

        datos.validar();

        Ponderacion ponderacion = buscarPonderacion(datos.getIdPonderacion(), idUsuario);
        CursoDocente curso = cursoService.buscarCurso(ponderacion.getIdAsignacion(), idUsuario);

        // Las notas solo se ingresan mientras el ciclo esta activo
        if (!"ACTIVO".equals(curso.getEstadoCiclo())) {
            throw new ConflictoException(
                    "Solo se pueden ingresar notas durante el ciclo escolar activo"
            );
        }

        for (RegistroNota registro : datos.getRegistros()) {
            if (registro.getValor().compareTo(ponderacion.getNotaMaxima()) > 0) {
                throw new DatosInvalidosException(
                        "Una nota no puede pasar de " + ponderacion.getNotaMaxima()
                );
            }
        }

        int enNomina = dao.contarEnNomina(datos.getIdPonderacion(), datos.getRegistros());

        if (enNomina != datos.getRegistros().size()) {
            throw new DatosInvalidosException(
                    "Hay estudiantes que no pertenecen a la seccion"
            );
        }

        dao.guardar(datos.getIdPonderacion(), idUsuario, datos.getRegistros());
    }

    // Busca la actividad y comprueba que su curso sea del maestro
    private Ponderacion buscarPonderacion(int idPonderacion, int idUsuario)
            throws SQLException, DatosInvalidosException, NoEncontradoException {

        if (idPonderacion <= 0) {
            throw new DatosInvalidosException("ID de actividad invalido");
        }

        Ponderacion ponderacion = ponderacionDao.buscarPorId(idPonderacion);

        if (ponderacion == null) {
            throw new NoEncontradoException("Actividad no encontrada");
        }

        cursoService.buscarCurso(ponderacion.getIdAsignacion(), idUsuario);

        return ponderacion;
    }

    private String limpiarBusqueda(String buscar) {
        if (buscar == null) {
            return "";
        }
        return buscar.trim();
    }
}