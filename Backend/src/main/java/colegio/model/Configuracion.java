package colegio.model;

import java.math.BigDecimal;

public class Configuracion {

    private int diasPrestamo;
    private BigDecimal multaPorDia;

    public Configuracion(int diasPrestamo, BigDecimal multaPorDia) {
        this.diasPrestamo = diasPrestamo;
        this.multaPorDia = multaPorDia;
    }

    public int getDiasPrestamo() {
        return diasPrestamo;
    }

    public BigDecimal getMultaPorDia() {
        return multaPorDia;
    }
}