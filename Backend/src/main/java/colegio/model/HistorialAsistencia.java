package colegio.model;

public class HistorialAsistencia {

    private String fecha;
    private String carnet;
    private String estudiante;
    private String estado;

    public HistorialAsistencia(String fecha, String carnet,
                               String estudiante, String estado) {

        this.fecha = fecha;
        this.carnet = carnet;
        this.estudiante = estudiante;
        this.estado = estado;
    }

    public String getFecha() {
        return fecha;
    }

    public String getCarnet() {
        return carnet;
    }

    public String getEstudiante() {
        return estudiante;
    }

    public String getEstado() {
        return estado;
    }
}