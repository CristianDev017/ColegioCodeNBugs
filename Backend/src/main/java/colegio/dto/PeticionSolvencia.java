package colegio.dto;

import colegio.exception.DatosInvalidosException;

public class PeticionSolvencia {

    private int idInscripcion;

    public int getIdInscripcion() {
        return idInscripcion;
    }

    public void validar() throws DatosInvalidosException {

        if (idInscripcion <= 0) {
            throw new DatosInvalidosException("Selecciona la inscripcion del estudiante");
        }
    }
}