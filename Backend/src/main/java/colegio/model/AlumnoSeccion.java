package colegio.model;

public class AlumnoSeccion {

    private int idInscripcion;
    private String carnet;
    private String estudiante;

    public AlumnoSeccion(int idInscripcion, String carnet, String estudiante) {
        this.idInscripcion = idInscripcion;
        this.carnet = carnet;
        this.estudiante = estudiante;
    }

    public int getIdInscripcion() {
        return idInscripcion;
    }

    public String getCarnet() {
        return carnet;
    }

    public String getEstudiante() {
        return estudiante;
    }
}