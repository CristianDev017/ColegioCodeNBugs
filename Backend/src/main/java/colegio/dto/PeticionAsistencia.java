package colegio.dto;

import colegio.exception.DatosInvalidosException;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class PeticionAsistencia {

    private int idAsignacion;
    private List<RegistroAsistencia> registros;

    public int getIdAsignacion() {
        return idAsignacion;
    }

    public List<RegistroAsistencia> getRegistros() {
        return registros;
    }

    public void validar() throws DatosInvalidosException {

        if (idAsignacion <= 0) {
            throw new DatosInvalidosException("Selecciona el curso");
        }

        if (registros == null || registros.isEmpty()) {
            throw new DatosInvalidosException("No hay asistencia para guardar");
        }

        if (registros.size() > 50) {
            throw new DatosInvalidosException("Maximo 50 estudiantes por envio");
        }

        Set<Integer> vistos = new HashSet<>();

        for (RegistroAsistencia registro : registros) {

            if (registro == null || registro.getIdInscripcion() <= 0) {
                throw new DatosInvalidosException("Estudiante invalido");
            }

            if (!vistos.add(registro.getIdInscripcion())) {
                throw new DatosInvalidosException("Estudiante repetido en la lista");
            }

            String estado = registro.getEstado();

            if (estado == null || !(estado.equals("PRESENTE")
                    || estado.equals("AUSENTE") || estado.equals("TARDANZA"))) {
                throw new DatosInvalidosException("Estado de asistencia invalido");
            }
        }
    }
}