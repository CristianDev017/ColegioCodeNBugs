package colegio.model;

public class Estudiante {

    private int idEstudiante;
    private int idUsuario;
    private String carnet;
    private String nombres;
    private String apellidos;
    private String dpi;
    private String fechaNacimiento;
    private String genero;
    private String direccion;
    private String estado;

    public Estudiante(int idEstudiante, int idUsuario, String carnet,
                      String nombres, String apellidos, String dpi,
                      String fechaNacimiento, String genero,
                      String direccion, String estado) {

        this.idEstudiante = idEstudiante;
        this.idUsuario = idUsuario;
        this.carnet = carnet;
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.dpi = dpi;
        this.fechaNacimiento = fechaNacimiento;
        this.genero = genero;
        this.direccion = direccion;
        this.estado = estado;
    }

    public int getIdEstudiante() {
        return idEstudiante;
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public String getCarnet() {
        return carnet;
    }

    public String getNombres() {
        return nombres;
    }

    public String getApellidos() {
        return apellidos;
    }

    public String getDpi() {
        return dpi;
    }

    public String getFechaNacimiento() {
        return fechaNacimiento;
    }

    public String getGenero() {
        return genero;
    }

    public String getDireccion() {
        return direccion;
    }

    public String getEstado() {
        return estado;
    }
}