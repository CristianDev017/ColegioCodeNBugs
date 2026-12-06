package colegio.model;

import java.math.BigDecimal;

public class NotaAlumno {

    private int idInscripcion;
    private String carnet;
    private String estudiante;
    private BigDecimal valor;
    private BigDecimal total;

    public NotaAlumno(int idInscripcion, String carnet, String estudiante,
                      BigDecimal valor, BigDecimal total) {

        this.idInscripcion = idInscripcion;
        this.carnet = carnet;
        this.estudiante = estudiante;
        this.valor = valor;
        this.total = total;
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

    // Suma de sus notas en todas las actividades del curso
    public BigDecimal getTotal() {
        return total;
    }
}