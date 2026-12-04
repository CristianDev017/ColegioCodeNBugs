package colegio.model;

import java.math.BigDecimal;

public class DatosCuenta {

    private int idInscripcion;
    private int idEstudiante;
    private String carnet;
    private String estudiante;
    private int idCiclo;
    private int anio;
    private String grado;
    private String seccion;
    private String fechaInicio;
    private String fechaFin;
    private BigDecimal montoInscripcion;
    private BigDecimal montoMensualidad;
    private Integer diaVencimiento;
    private Integer idSolvencia;

    public DatosCuenta(int idInscripcion, int idEstudiante, String carnet,
                       String estudiante, int idCiclo, int anio, String grado,
                       String seccion, String fechaInicio, String fechaFin,
                       BigDecimal montoInscripcion, BigDecimal montoMensualidad,
                       Integer diaVencimiento, Integer idSolvencia) {

        this.idInscripcion = idInscripcion;
        this.idEstudiante = idEstudiante;
        this.carnet = carnet;
        this.estudiante = estudiante;
        this.idCiclo = idCiclo;
        this.anio = anio;
        this.grado = grado;
        this.seccion = seccion;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.montoInscripcion = montoInscripcion;
        this.montoMensualidad = montoMensualidad;
        this.diaVencimiento = diaVencimiento;
        this.idSolvencia = idSolvencia;
    }

    public int getIdInscripcion() {
        return idInscripcion;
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

    public String getGrado() {
        return grado;
    }

    public String getSeccion() {
        return seccion;
    }

    public String getFechaInicio() {
        return fechaInicio;
    }

    public String getFechaFin() {
        return fechaFin;
    }

    // Los tres datos de la tarifa son null si el grado no tiene tarifa
    public BigDecimal getMontoInscripcion() {
        return montoInscripcion;
    }

    public BigDecimal getMontoMensualidad() {
        return montoMensualidad;
    }

    public Integer getDiaVencimiento() {
        return diaVencimiento;
    }

    // Ultima solvencia emitida en el ciclo, null si no tiene
    public Integer getIdSolvencia() {
        return idSolvencia;
    }
}