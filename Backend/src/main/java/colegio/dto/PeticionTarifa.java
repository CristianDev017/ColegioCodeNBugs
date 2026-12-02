
package colegio.dto;

import colegio.exception.DatosInvalidosException;

import java.math.BigDecimal;

public class PeticionTarifa {

    private int idGrado;
    private int idCiclo;
    private BigDecimal montoInscripcion;
    private BigDecimal montoMensualidad;
    private int diaVencimiento;

    public int getIdGrado() {
        return idGrado;
    }

    public int getIdCiclo() {
        return idCiclo;
    }

    public BigDecimal getMontoInscripcion() {
        return montoInscripcion;
    }

    public BigDecimal getMontoMensualidad() {
        return montoMensualidad;
    }

    public int getDiaVencimiento() {
        return diaVencimiento;
    }

    public void validar() throws DatosInvalidosException {

        if (idGrado <= 0) {
            throw new DatosInvalidosException("Selecciona un grado");
        }

        if (idCiclo <= 0) {
            throw new DatosInvalidosException("Selecciona un ciclo escolar");
        }

        if (montoInscripcion == null ||
                montoInscripcion.compareTo(BigDecimal.ZERO) < 0) {
            throw new DatosInvalidosException("Monto de inscripcion invalido");
        }

        if (montoMensualidad == null ||
                montoMensualidad.compareTo(BigDecimal.ZERO) < 0) {
            throw new DatosInvalidosException("Monto de mensualidad invalido");
        }

        if (montoInscripcion.scale() > 2 || montoMensualidad.scale() > 2) {
            throw new DatosInvalidosException(
                    "Los montos deben tener como maximo dos decimales"
            );
        }

        if (diaVencimiento < 1 || diaVencimiento > 31) {
            throw new DatosInvalidosException(
                    "El dia de vencimiento debe estar entre 1 y 31"
            );
        }
    }
}
