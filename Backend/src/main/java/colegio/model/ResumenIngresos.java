package colegio.model;

import java.math.BigDecimal;

public class ResumenIngresos {

    private BigDecimal total;
    private BigDecimal inscripciones;
    private BigDecimal mensualidades;
    private BigDecimal actividades;

    public ResumenIngresos(BigDecimal total, BigDecimal inscripciones,
                           BigDecimal mensualidades, BigDecimal actividades) {

        this.total = total;
        this.inscripciones = inscripciones;
        this.mensualidades = mensualidades;
        this.actividades = actividades;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public BigDecimal getInscripciones() {
        return inscripciones;
    }

    public BigDecimal getMensualidades() {
        return mensualidades;
    }

    public BigDecimal getActividades() {
        return actividades;
    }
}