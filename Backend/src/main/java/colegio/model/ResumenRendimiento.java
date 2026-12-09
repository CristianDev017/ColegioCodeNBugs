package colegio.model;

import java.math.BigDecimal;
import java.util.List;

public class ResumenRendimiento {

    private BigDecimal promedioGeneral;
    private int aprobados;
    private int reprobados;
    private List<Promedio> porCurso;
    private List<Promedio> masDificiles;
    private List<Promedio> mejoresPromedios;

    public ResumenRendimiento(BigDecimal promedioGeneral, int aprobados, int reprobados,
                              List<Promedio> porCurso, List<Promedio> masDificiles,
                              List<Promedio> mejoresPromedios) {

        this.promedioGeneral = promedioGeneral;
        this.aprobados = aprobados;
        this.reprobados = reprobados;
        this.porCurso = porCurso;
        this.masDificiles = masDificiles;
        this.mejoresPromedios = mejoresPromedios;
    }

    public BigDecimal getPromedioGeneral() {
        return promedioGeneral;
    }

    public int getAprobados() {
        return aprobados;
    }

    public int getReprobados() {
        return reprobados;
    }

    public List<Promedio> getPorCurso() {
        return porCurso;
    }

    public List<Promedio> getMasDificiles() {
        return masDificiles;
    }

    public List<Promedio> getMejoresPromedios() {
        return mejoresPromedios;
    }
}
