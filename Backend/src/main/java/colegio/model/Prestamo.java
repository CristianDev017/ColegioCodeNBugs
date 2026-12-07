package colegio.model;

import java.math.BigDecimal;

public class Prestamo {

    private int idPrestamo;
    private String libro;
    private String tipo;
    private String documento;
    private String prestatario;
    private String fechaPrestamo;
    private String fechaEsperada;
    private String fechaDevolucion;
    private String estado;
    private int diasAtraso;
    private BigDecimal multa;

    public Prestamo(int idPrestamo, String libro, String tipo, String documento,
                    String prestatario, String fechaPrestamo, String fechaEsperada,
                    String fechaDevolucion, String estado, int diasAtraso,
                    BigDecimal multa) {

        this.idPrestamo = idPrestamo;
        this.libro = libro;
        this.tipo = tipo;
        this.documento = documento;
        this.prestatario = prestatario;
        this.fechaPrestamo = fechaPrestamo;
        this.fechaEsperada = fechaEsperada;
        this.fechaDevolucion = fechaDevolucion;
        this.estado = estado;
        this.diasAtraso = diasAtraso;
        this.multa = multa;
    }

    public int getIdPrestamo() {
        return idPrestamo;
    }

    public String getLibro() {
        return libro;
    }

    // Estudiante o Maestro
    public String getTipo() {
        return tipo;
    }

    // Carne del estudiante o DPI del maestro
    public String getDocumento() {
        return documento;
    }

    public String getPrestatario() {
        return prestatario;
    }

    public String getFechaPrestamo() {
        return fechaPrestamo;
    }

    public String getFechaEsperada() {
        return fechaEsperada;
    }

    // null mientras no se haya devuelto
    public String getFechaDevolucion() {
        return fechaDevolucion;
    }

    public String getEstado() {
        return estado;
    }

    public int getDiasAtraso() {
        return diasAtraso;
    }

    // Si sigue prestado es lo que se debe hasta hoy, si ya se devolvio es la multa generada
    public BigDecimal getMulta() {
        return multa;
    }
}