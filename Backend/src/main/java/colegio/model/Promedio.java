package colegio.model;

import java.math.BigDecimal;

public class Promedio {

    private String nombre;
    private BigDecimal promedio;

    public Promedio(String nombre, BigDecimal promedio) {
        this.nombre = nombre;
        this.promedio = promedio;
    }

    public String getNombre() {
        return nombre;
    }

    public BigDecimal getPromedio() {
        return promedio;
    }
}
