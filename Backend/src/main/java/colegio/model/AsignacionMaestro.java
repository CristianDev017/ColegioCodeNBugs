
package colegio.model;

public class AsignacionMaestro {

    private int idAsignacion;
    private int idEmpleado;
    private String maestro;
    private int idCurriculoCurso;
    private String curso;
    private int idSeccion;
    private String seccion;
    private String grado;
    private String nivel;
    private String carrera;
    private int anio;

    public AsignacionMaestro(int idAsignacion, int idEmpleado,
                             String maestro, int idCurriculoCurso,
                             String curso, int idSeccion, String seccion,
                             String grado, String nivel, String carrera,
                             int anio) {

        this.idAsignacion = idAsignacion;
        this.idEmpleado = idEmpleado;
        this.maestro = maestro;
        this.idCurriculoCurso = idCurriculoCurso;
        this.curso = curso;
        this.idSeccion = idSeccion;
        this.seccion = seccion;
        this.grado = grado;
        this.nivel = nivel;
        this.carrera = carrera;
        this.anio = anio;
    }

    public int getIdAsignacion() {
        return idAsignacion;
    }

    public int getIdEmpleado() {
        return idEmpleado;
    }

    public String getMaestro() {
        return maestro;
    }

    public int getIdCurriculoCurso() {
        return idCurriculoCurso;
    }

    public String getCurso() {
        return curso;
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

    public int getAnio() {
        return anio;
    }
}
