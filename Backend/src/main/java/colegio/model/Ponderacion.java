package colegio.model;

import java.math.BigDecimal;

public class Ponderacion {

    private int idPonderacion;
    private int idAsignacion;
    private String nombre;
    private BigDecimal porcentaje;
    private BigDecimal notaMaxima;

    public Ponderacion(int idPonderacion, int idAsignacion, String nombre,
                       BigDecimal porcentaje, BigDecimal notaMaxima) {

        this.idPonderacion = idPonderacion;
        this.idAsignacion = idAsignacion;
        this.nombre = nombre;
        this.porcentaje = porcentaje;
        this.notaMaxima = notaMaxima;
    }

    public int getIdPonderacion() {
        return idPonderacion;
    }

    public int getIdAsignacion() {
        return idAsignacion;
    }

    public String getNombre() {
        return nombre;
    }

    public BigDecimal getPorcentaje() {
        return porcentaje;
    }

    public BigDecimal getNotaMaxima() {
        return notaMaxima;
    }
}