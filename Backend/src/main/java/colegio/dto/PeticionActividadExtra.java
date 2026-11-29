
package colegio.dto;

import colegio.exception.DatosInvalidosException;

import java.math.BigDecimal;

public class PeticionActividadExtra {

    private String nombre;
    private BigDecimal costo;
    private int cupoTotal;

    public String getNombre() {
        return nombre;
    }

    public BigDecimal getCosto() {
        return costo;
    }

    public int getCupoTotal() {
        return cupoTotal;
    }

    public void validar() throws DatosInvalidosException {

        if (nombre == null || nombre.trim().isEmpty()) {
            throw new DatosInvalidosException(
                    "El nombre de la actividad es obligatorio"
            );
        }

        nombre = nombre.trim();

        if (nombre.length() > 100) {
            throw new DatosInvalidosException(
                    "El nombre es demasiado largo"
            );
        }

        if (costo == null || costo.compareTo(BigDecimal.ZERO) < 0) {
            throw new DatosInvalidosException("Costo invalido");
        }

        if (costo.scale() > 2) {
            throw new DatosInvalidosException(
                    "El costo debe tener como maximo dos decimales"
            );
        }

        if (cupoTotal <= 0) {
            throw new DatosInvalidosException(
                    "El cupo debe ser mayor que cero"
            );
        }
    }
}
