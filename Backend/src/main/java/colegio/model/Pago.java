package colegio.model;

import java.math.BigDecimal;

public class Pago {

    private int idPago;
    private int idEstudiante;
    private String carnet;
    private String estudiante;
    private int idCiclo;
    private int anio;
    private String concepto;
    private Integer mes;
    private Integer idActividad;
    private String actividad;
    private BigDecimal monto;
    private String fechaPago;
    private String usuario;

    public Pago(int idPago, int idEstudiante, String carnet, String estudiante,
                int idCiclo, int anio, String concepto, Integer mes,
                Integer idActividad, String actividad, BigDecimal monto,
                String fechaPago, String usuario) {

        this.idPago = idPago;
        this.idEstudiante = idEstudiante;
        this.carnet = carnet;
        this.estudiante = estudiante;
        this.idCiclo = idCiclo;
        this.anio = anio;
        this.concepto = concepto;
        this.mes = mes;
        this.idActividad = idActividad;
        this.actividad = actividad;
        this.monto = monto;
        this.fechaPago = fechaPago;
        this.usuario = usuario;
    }

    public int getIdPago() {
        return idPago;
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

    public String getConcepto() {
        return concepto;
    }

    public Integer getMes() {
        return mes;
    }

    public Integer getIdActividad() {
        return idActividad;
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

    public String getUsuario() {
        return usuario;
    }
}