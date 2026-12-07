package colegio.model;

import java.math.BigDecimal;

public class Multa {

    private int idMulta;
    private String libro;
    private String tipo;
    private String documento;
    private String prestatario;
    private int diasAtraso;
    private BigDecimal monto;
    private String fechaGeneracion;

    public Multa(int idMulta, String libro, String tipo, String documento,
                 String prestatario, int diasAtraso, BigDecimal monto,
                 String fechaGeneracion) {

        this.idMulta = idMulta;
        this.libro = libro;
        this.tipo = tipo;
        this.documento = documento;
        this.prestatario = prestatario;
        this.diasAtraso = diasAtraso;
        this.monto = monto;
        this.fechaGeneracion = fechaGeneracion;
    }

    public int getIdMulta() {
        return idMulta;
    }

    public String getLibro() {
        return libro;
    }

    public String getTipo() {
        return tipo;
    }

    public String getDocumento() {
        return documento;
    }

    public String getPrestatario() {
        return prestatario;
    }

    public int getDiasAtraso() {
        return diasAtraso;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public String getFechaGeneracion() {
        return fechaGeneracion;
    }
}