package colegio.dto;

import colegio.exception.DatosInvalidosException;

public class PeticionComprobante {

    private int idPago;

    public int getIdPago() {
        return idPago;
    }

    public void validar() throws DatosInvalidosException {

        if (idPago <= 0) {
            throw new DatosInvalidosException("Selecciona el pago");
        }
    }
}