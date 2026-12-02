package colegio.model;

public class Inscripcion {

    private int idInscripcion;
    private int idEstudiante;
    private String carnet;
    private String estudiante;
    private int idCiclo;
    private int anio;
    private String estadoCiclo;
    private int idSeccion;
    private String seccion;
    private String grado;
    private String nivel;
    private String carrera;
    private String fechaInscripcion;
    private String estado;

    public Inscripcion(int idInscripcion, int idEstudiante, String carnet,
                       String estudiante, int idCiclo, int anio,
                       String estadoCiclo, int idSeccion, String seccion,
                       String grado, String nivel, String carrera,
                       String fechaInscripcion, String estado) {

        this.idInscripcion = idInscripcion;
        this.idEstudiante = idEstudiante;
        this.carnet = carnet;
        this.estudiante = estudiante;
        this.idCiclo = idCiclo;
        this.anio = anio;
        this.estadoCiclo = estadoCiclo;
        this.idSeccion = idSeccion;
        this.seccion = seccion;
        this.grado = grado;
        this.nivel = nivel;
        this.carrera = carrera;
        this.fechaInscripcion = fechaInscripcion;
        this.estado = estado;
    }

    public int getIdInscripcion() {
        return idInscripcion;
    }

    public int getIdEstudiante() {
        return idEstudiante;
    }

    public String getCarnet() {
        return carnet;
    }

    public String getEstudiante() {
        return estudiante;
    }

    public int getIdCiclo() {
        return idCiclo;
    }

    public int getAnio() {
        return anio;
    }

    public String getEstadoCiclo() {
        return estadoCiclo;
    }

    public int getIdSeccion() {
        return idSeccion;
    }

    public String getSeccion() {
        return seccion;
    }

    public String getGrado() {
        return grado;
    }

    public String getNivel() {
        return nivel;
    }

    public String getCarrera() {
        return carrera;
    }

    public String getFechaInscripcion() {
        return fechaInscripcion;
    }

    public String getEstado() {
        return estado;
    }
}