package colegio.dto;

import colegio.exception.DatosInvalidosException;

public class PeticionPrestamo {

    private String codigo;
    private int idLibro;

    // Carne si es estudiante, DPI si es maestro
    public String getCodigo() {
        return codigo;
    }

    public int getIdLibro() {
        return idLibro;
    }

    public void validar() throws DatosInvalidosException {

        if (codigo == null || codigo.trim().isEmpty()) {
            throw new DatosInvalidosException("Ingresa el carne o el DPI");
        }

        codigo = codigo.trim();

        if (codigo.length() > 20) {
            throw new DatosInvalidosException("El carne o DPI es demasiado largo");
        }

        if (idLibro <= 0) {
            throw new DatosInvalidosException("Selecciona el libro");
        }
    }
}