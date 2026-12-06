package colegio.dto;

import colegio.exception.DatosInvalidosException;

import java.math.BigDecimal;

public class PeticionPonderacion {

    private int idAsignacion;
    private String nombre;
    private BigDecimal punteo;

    public int getIdAsignacion() {
        return idAsignacion;
    }

    public String getNombre() {
        return nombre == null ? null : nombre.trim();
    }

    public BigDecimal getPunteo() {
        return punteo;
    }

    // Al crear tambien hay que indicar a que curso pertenece
    public void validar() throws DatosInvalidosException {

        if (idAsignacion <= 0) {
            throw new DatosInvalidosException("Selecciona el curso");
        }

        validarDatos();
    }

    public void validarDatos() throws DatosInvalidosException {

        String nombreLimpio = getNombre();

        if (nombreLimpio == null || nombreLimpio.isEmpty()) {
            throw new DatosInvalidosException("El nombre de la actividad es obligatorio");
        }

        if (nombreLimpio.length() > 60) {
            throw new DatosInvalidosException("El nombre no puede pasar de 60 caracteres");
        }

        if (punteo == null || punteo.compareTo(BigDecimal.ZERO) <= 0
                || punteo.compareTo(new BigDecimal("100")) > 0) {
            throw new DatosInvalidosException("El punteo debe ser mayor que 0 y maximo 100");
        }

        if (punteo.scale() > 2) {
            throw new DatosInvalidosException("El punteo admite maximo 2 decimales");
        }
    }
}