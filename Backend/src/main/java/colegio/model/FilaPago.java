package colegio.model;

import java.math.BigDecimal;

public class FilaPago {

    private String carnet;
    private String estudiante;
    private String fechaPago;
    private String concepto;
    private String descripcion;
    private BigDecimal monto;
    private String registradoPor;

    public FilaPago(String carnet, String estudiante, String fechaPago, String concepto,
                    String descripcion, BigDecimal monto, String registradoPor) {

        this.carnet = carnet;
        this.estudiante = estudiante;
        this.fechaPago = fechaPago;
        this.concepto = concepto;
        this.descripcion = descripcion;
        this.monto = monto;
        this.registradoPor = registradoPor;
    }

    public String getCarnet() {
        return carnet;
    }

    public String getEstudiante() {
        return estudiante;
    }

    public String getFechaPago() {
        return fechaPago;
    }

    // INSCRIPCION, MENSUALIDAD o ACTIVIDAD
    public String getConcepto() {
        return concepto;
    }

    // Periodo cancelado o nombre de la actividad
    public String getDescripcion() {
        return descripcion;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    // Usuario de secretaria que registro el pago
    public String getRegistradoPor() {
        return registradoPor;
    }
}