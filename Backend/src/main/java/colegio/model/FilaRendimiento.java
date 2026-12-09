package colegio.model;

import java.math.BigDecimal;

public class FilaRendimiento {

    private String carnet;
    private String estudiante;
    private String grado;
    private String seccion;
    private String curso;
    private BigDecimal nota;
    private String estado;

    public FilaRendimiento(String carnet, String estudiante, String grado, String seccion,
                           String curso, BigDecimal nota, String estado) {

        this.carnet = carnet;
        this.estudiante = estudiante;
        this.grado = grado;
        this.seccion = seccion;
        this.curso = curso;
        this.nota = nota;
        this.estado = estado;
    }

    public String getCarnet() {
        return carnet;
    }

    public String getEstudiante() {
        return estudiante;
    }

    public String getGrado() {
        return grado;
    }

    public String getSeccion() {
        return seccion;
    }

    public String getCurso() {
        return curso;
    }

    public BigDecimal getNota() {
        return nota;
    }

    public String getEstado() {
        return estado;
    }
}
