
package colegio.dto;

import colegio.exception.DatosInvalidosException;

public class PeticionAsignacionMaestro {

    private int idEmpleado;
    private int idCurriculoCurso;
    private int idSeccion;

    public int getIdEmpleado() {
        return idEmpleado;
    }

    public int getIdCurriculoCurso() {
        return idCurriculoCurso;
    }

    public int getIdSeccion() {
        return idSeccion;
    }

    public void validar() throws DatosInvalidosException {

        if (idEmpleado <= 0) {
            throw new DatosInvalidosException("Selecciona un maestro");
        }

        if (idCurriculoCurso <= 0) {
            throw new DatosInvalidosException("Selecciona un curso");
        }

        if (idSeccion <= 0) {
            throw new DatosInvalidosException("Selecciona una seccion");
        }
    }
}
