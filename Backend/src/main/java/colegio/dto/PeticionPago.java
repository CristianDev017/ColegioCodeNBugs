package colegio.dto;

import colegio.exception.DatosInvalidosException;

public class PeticionPago {

    private int idInscripcion;
    private String concepto;
    private Integer mes;
    private Integer idActividad;

    public int getIdInscripcion() {
        return idInscripcion;
    }

    public String getConcepto() {
        return concepto;
    }

    public Integer getMes() {
        return mes;
    }

    public Integer getIdActividad() {
        return idActividad;
    }

    public void validar() throws DatosInvalidosException {

        if (idInscripcion <= 0) {
            throw new DatosInvalidosException("Selecciona la inscripcion del estudiante");
        }

        if (concepto == null || (!concepto.equals("INSCRIPCION")
                && !concepto.equals("MENSUALIDAD")
                && !concepto.equals("ACTIVIDAD"))) {
            throw new DatosInvalidosException("Selecciona el concepto del pago");
        }

        if (concepto.equals("MENSUALIDAD")) {
            if (mes == null || mes < 1 || mes > 12) {
                throw new DatosInvalidosException("Selecciona el mes a pagar");
            }
            idActividad = null;

        } else if (concepto.equals("ACTIVIDAD")) {
            if (idActividad == null || idActividad <= 0) {
                throw new DatosInvalidosException("Selecciona la actividad");
            }
            mes = null;

        } else {
            mes = null;
            idActividad = null;
        }
    }
}