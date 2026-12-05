package colegio.dto;

import java.math.BigDecimal;

public class RegistroNota {

    private int idInscripcion;
    private BigDecimal valor;

    public int getIdInscripcion() {
        return idInscripcion;
    }

    public BigDecimal getValor() {
        return valor;
    }
}