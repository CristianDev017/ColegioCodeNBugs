package colegio.model;

import java.math.BigDecimal;

public class Ponderacion {

    private int idPonderacion;
    private int idAsignacion;
    private String nombre;
    private BigDecimal punteo;

    public Ponderacion(int idPonderacion, int idAsignacion, String nombre,
                       BigDecimal punteo) {

        this.idPonderacion = idPonderacion;
        this.idAsignacion = idAsignacion;
        this.nombre = nombre;
        this.punteo = punteo;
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

    public BigDecimal getPunteo() {
        return punteo;
    }
}