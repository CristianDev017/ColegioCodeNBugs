
package colegio.model;

import java.math.BigDecimal;

public class Tarifa {

    private int idTarifa;
    private int idGrado;
    private int idCiclo;
    private String grado;
    private String nivel;
    private String carrera;
    private int anio;
    private BigDecimal montoInscripcion;
    private BigDecimal montoMensualidad;
    private int diaVencimiento;

    public Tarifa(int idTarifa, int idGrado, int idCiclo,
                  String grado, String nivel, String carrera,
                  int anio, BigDecimal montoInscripcion,
                  BigDecimal montoMensualidad, int diaVencimiento) {

        this.idTarifa = idTarifa;
        this.idGrado = idGrado;
        this.idCiclo = idCiclo;
        this.grado = grado;
        this.nivel = nivel;
        this.carrera = carrera;
        this.anio = anio;
        this.montoInscripcion = montoInscripcion;
        this.montoMensualidad = montoMensualidad;
        this.diaVencimiento = diaVencimiento;
    }

    public int getIdTarifa() {
        return idTarifa;
    }

    public int getIdGrado() {
        return idGrado;
    }

    public int getIdCiclo() {
        return idCiclo;
    }

    public String getGrado() {
        return grado;
    }

    public String getNivel() {
        return nivel;
    }

    public String getCarrera() {
        return carrera;
    }

    public int getAnio() {
        return anio;
    }

    public BigDecimal getMontoInscripcion() {
        return montoInscripcion;
    }

    public BigDecimal getMontoMensualidad() {
        return montoMensualidad;
    }

    public int getDiaVencimiento() {
        return diaVencimiento;
    }
}
