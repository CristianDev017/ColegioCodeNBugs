package colegio.model;

public class CursoDocente {

    private int idAsignacion;
    private String curso;
    private String nivel;
    private String grado;
    private String carrera;
    private String seccion;
    private int anio;
    private String estadoCiclo;
    private int totalAlumnos;

    public CursoDocente(int idAsignacion, String curso, String nivel,
                        String grado, String carrera, String seccion,
                        int anio, String estadoCiclo, int totalAlumnos) {

        this.idAsignacion = idAsignacion;
        this.curso = curso;
        this.nivel = nivel;
        this.grado = grado;
        this.carrera = carrera;
        this.seccion = seccion;
        this.anio = anio;
        this.estadoCiclo = estadoCiclo;
        this.totalAlumnos = totalAlumnos;
    }

    public int getIdAsignacion() {
        return idAsignacion;
    }

    public String getCurso() {
        return curso;
    }

    public String getNivel() {
        return nivel;
    }

    public String getGrado() {
        return grado;
    }

    public String getCarrera() {
        return carrera;
    }

    public String getSeccion() {
        return seccion;
    }

    public int getAnio() {
        return anio;
    }

    public String getEstadoCiclo() {
        return estadoCiclo;
    }

    public int getTotalAlumnos() {
        return totalAlumnos;
    }
}