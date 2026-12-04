package colegio.model;

import java.math.BigDecimal;

public class DatosCobro {

    private int idEstudiante;
    private int idCiclo;
    private String estadoCiclo;
    private String fechaInicio;
    private String fechaFin;
    private String estadoInscripcion;
    private BigDecimal montoInscripcion;
    private BigDecimal montoMensualidad;

    public DatosCobro(int idEstudiante, int idCiclo, String estadoCiclo,
                      String fechaInicio, String fechaFin,
                      String estadoInscripcion, BigDecimal montoInscripcion,
                      BigDecimal montoMensualidad) {

        this.idEstudiante = idEstudiante;
        this.idCiclo = idCiclo;
        this.estadoCiclo = estadoCiclo;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.estadoInscripcion = estadoInscripcion;
        this.montoInscripcion = montoInscripcion;
        this.montoMensualidad = montoMensualidad;
    }

    public int getIdEstudiante() {
        return idEstudiante;
    }

    public int getIdCiclo() {
        return idCiclo;
    }

    public String getEstadoCiclo() {
        return estadoCiclo;
    }

    public String getFechaInicio() {
        return fechaInicio;
    }

    public String getFechaFin() {
        return fechaFin;
    }

    public String getEstadoInscripcion() {
        return estadoInscripcion;
    }

    // Es null si el grado no tiene tarifa en ese ciclo
    public BigDecimal getMontoInscripcion() {
        return montoInscripcion;
    }

    public BigDecimal getMontoMensualidad() {
        return montoMensualidad;
    }
}