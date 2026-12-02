package colegio.model;

public class EncargadoEstudiante {

    private int idEncargado;
    private String nombres;
    private String apellidos;
    private String dpi;
    private String telefono;
    private String correo;
    private String direccion;
    private String parentesco;
    private boolean principal;

    public EncargadoEstudiante(int idEncargado, String nombres, String apellidos,
                               String dpi, String telefono, String correo,
                               String direccion, String parentesco,
                               boolean principal) {

        this.idEncargado = idEncargado;
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.dpi = dpi;
        this.telefono = telefono;
        this.correo = correo;
        this.direccion = direccion;
        this.parentesco = parentesco;
        this.principal = principal;
    }

    public int getIdEncargado() {
        return idEncargado;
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

    public String getTelefono() {
        return telefono;
    }

    public String getCorreo() {
        return correo;
    }

    public String getDireccion() {
        return direccion;
    }

    public String getParentesco() {
        return parentesco;
    }

    public boolean isPrincipal() {
        return principal;
    }
}