package colegio.model;

public class Solvencia {

    private int idSolvencia;
    private String fechaEmision;
    private String carnet;
    private String estudiante;
    private int anio;
    private String grado;
    private String seccion;

    public Solvencia(int idSolvencia, String fechaEmision, String carnet,
                     String estudiante, int anio, String grado, String seccion) {

        this.idSolvencia = idSolvencia;
        this.fechaEmision = fechaEmision;
        this.carnet = carnet;
        this.estudiante = estudiante;
        this.anio = anio;
        this.grado = grado;
        this.seccion = seccion;
    }

    public int getIdSolvencia() {
        return idSolvencia;
    }

    public String getFechaEmision() {
        return fechaEmision;
    }

    public String getCarnet() {
        return carnet;
    }

    public String getEstudiante() {
        return estudiante;
    }

    public int getAnio() {
        return anio;
    }

    public String getGrado() {
        return grado;
    }

    public String getSeccion() {
        return seccion;
    }
}