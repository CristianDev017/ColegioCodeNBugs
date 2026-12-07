package colegio.model;

public class Prestatario {

    private String tipo;
    private String documento;
    private String nombre;

    public Prestatario(String tipo, String documento, String nombre) {
        this.tipo = tipo;
        this.documento = documento;
        this.nombre = nombre;
    }

    // Estudiante o Maestro
    public String getTipo() {
        return tipo;
    }

    // Carne del estudiante o DPI del maestro
    public String getDocumento() {
        return documento;
    }

    public String getNombre() {
        return nombre;
    }
}