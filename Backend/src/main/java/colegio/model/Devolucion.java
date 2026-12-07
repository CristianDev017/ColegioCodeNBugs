package colegio.model;

import java.math.BigDecimal;

public class Devolucion {

    private int diasAtraso;
    private BigDecimal multa;

    public Devolucion(int diasAtraso, BigDecimal multa) {
        this.diasAtraso = diasAtraso;
        this.multa = multa;
    }

    public int getDiasAtraso() {
        return diasAtraso;
    }

    // 0 si se devolvio a tiempo
    public BigDecimal getMulta() {
        return multa;
    }
}