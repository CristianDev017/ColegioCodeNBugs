package colegio.model;

import java.math.BigDecimal;

public class Comprobante {

    private int idPago;
    private Integer idComprobante;
    private String numero;
    private String fechaEmision;
    private String carnet;
    private String estudiante;
    private int anio;
    private String concepto;
    private Integer mes;
    private String actividad;
    private BigDecimal monto;
    private String fechaPago;

    public Comprobante(int idPago, Integer idComprobante, String numero,
                       String fechaEmision, String carnet, String estudiante,
                       int anio, String concepto, Integer mes, String actividad,
                       BigDecimal monto, String fechaPago) {

        this.idPago = idPago;
        this.idComprobante = idComprobante;
        this.numero = numero;
        this.fechaEmision = fechaEmision;
        this.carnet = carnet;
        this.estudiante = estudiante;
        this.anio = anio;
        this.concepto = concepto;
        this.mes = mes;
        this.actividad = actividad;
        this.monto = monto;
        this.fechaPago = fechaPago;
    }

    public int getIdPago() {
        return idPago;
    }

    // Es null si al pago todavia no se le genera comprobante
    public Integer getIdComprobante() {
        return idComprobante;
    }

    public String getNumero() {
        return numero;
    }

    public String getFechaEmision() {
        return fechaEmision;
    }

    public String getCarnet() {
        return carnet;
    }

    public String getEstudiante() {
        return estudiante;
    }

    public int getAnio() {
        return anio;
    }

    public String getConcepto() {
        return concepto;
    }

    public Integer getMes() {
        return mes;
    }

    public String getActividad() {
        return actividad;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public String getFechaPago() {
        return fechaPago;
    }
}