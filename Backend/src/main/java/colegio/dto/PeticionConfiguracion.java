package colegio.dto;

import colegio.exception.DatosInvalidosException;

import java.math.BigDecimal;

public class PeticionConfiguracion {

    private int diasPrestamo;
    private BigDecimal multaPorDia;

    public int getDiasPrestamo() {
        return diasPrestamo;
    }

    public BigDecimal getMultaPorDia() {
        return multaPorDia;
    }

    public void validar() throws DatosInvalidosException {

        if (diasPrestamo < 1 || diasPrestamo > 365) {
            throw new DatosInvalidosException("Los dias de prestamo deben ser de 1 a 365");
        }

        if (multaPorDia == null || multaPorDia.signum() < 0) {
            throw new DatosInvalidosException("La multa por dia no puede ser negativa");
        }

        if (multaPorDia.compareTo(new BigDecimal("1000")) > 0) {
            throw new DatosInvalidosException("La multa por dia es demasiado alta");
        }
    }
}