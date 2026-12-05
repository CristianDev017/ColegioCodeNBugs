package colegio.dto;

import colegio.exception.DatosInvalidosException;

import java.math.BigDecimal;

public class PeticionPonderacion {

    private int idAsignacion;
    private String nombre;
    private BigDecimal porcentaje;
    private BigDecimal notaMaxima;

    public int getIdAsignacion() {
        return idAsignacion;
    }

    public String getNombre() {
        return nombre == null ? null : nombre.trim();
    }

    public BigDecimal getPorcentaje() {
        return porcentaje;
    }

    public BigDecimal getNotaMaxima() {
        return notaMaxima;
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

        if (porcentaje == null || porcentaje.compareTo(BigDecimal.ZERO) <= 0
                || porcentaje.compareTo(new BigDecimal("100")) > 0) {
            throw new DatosInvalidosException("El porcentaje debe ser mayor que 0 y maximo 100");
        }

        if (porcentaje.scale() > 2) {
            throw new DatosInvalidosException("El porcentaje admite maximo 2 decimales");
        }

        if (notaMaxima == null || notaMaxima.compareTo(BigDecimal.ZERO) <= 0
                || notaMaxima.compareTo(new BigDecimal("999.99")) > 0) {
            throw new DatosInvalidosException("La nota maxima debe ser mayor que 0 y maximo 999.99");
        }

        if (notaMaxima.scale() > 2) {
            throw new DatosInvalidosException("La nota maxima admite maximo 2 decimales");
        }
    }
}