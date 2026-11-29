
package colegio.model;

import java.math.BigDecimal;

public class ActividadExtra {

    private int idActividad;
    private String nombre;
    private BigDecimal costo;
    private int cupoTotal;
    private boolean activo;

    public ActividadExtra(int idActividad, String nombre,
                          BigDecimal costo, int cupoTotal,
                          boolean activo) {

        this.idActividad = idActividad;
        this.nombre = nombre;
        this.costo = costo;
        this.cupoTotal = cupoTotal;
        this.activo = activo;
    }

    public int getIdActividad() {
        return idActividad;
    }

    public String getNombre() {
        return nombre;
    }

    public BigDecimal getCosto() {
        return costo;
    }

    public int getCupoTotal() {
        return cupoTotal;
    }

    public boolean isActivo() {
        return activo;
    }
}
