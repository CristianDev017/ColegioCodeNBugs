package colegio.model;

import java.math.BigDecimal;

public class NotaAlumno {

    private int idInscripcion;
    private String carnet;
    private String estudiante;
    private BigDecimal valor;

    public NotaAlumno(int idInscripcion, String carnet, String estudiante,
                      BigDecimal valor) {

        this.idInscripcion = idInscripcion;
        this.carnet = carnet;
        this.estudiante = estudiante;
        this.valor = valor;
    }

    public int getIdInscripcion() {
        return idInscripcion;
    }

    public String getCarnet() {
        return carnet;
    }

    public String getEstudiante() {
        return estudiante;
    }

    // null si todavia no tiene nota en esa actividad
    public BigDecimal getValor() {
        return valor;
    }
}