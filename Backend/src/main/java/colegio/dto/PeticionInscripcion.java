package colegio.dto;

import colegio.exception.DatosInvalidosException;

public class PeticionInscripcion {

    private String carnet;
    private int idSeccion;

    public String getCarnet() {
        return carnet;
    }

    public int getIdSeccion() {
        return idSeccion;
    }

    public void validar() throws DatosInvalidosException {

        if (carnet == null || carnet.trim().isEmpty()) {
            throw new DatosInvalidosException("El carne del estudiante es obligatorio");
        }

        carnet = carnet.trim();

        if (carnet.length() > 20) {
            throw new DatosInvalidosException("El carne no es valido");
        }

        validarSeccion();
    }

    public void validarSeccion() throws DatosInvalidosException {

        if (idSeccion <= 0) {
            throw new DatosInvalidosException("Selecciona una seccion");
        }
    }
}