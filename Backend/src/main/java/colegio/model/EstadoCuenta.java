package colegio.model;

import java.math.BigDecimal;
import java.util.List;

public class EstadoCuenta {

    private int idInscripcion;
    private String carnet;
    private String estudiante;
    private int anio;
    private String grado;
    private String seccion;
    private boolean sinTarifa;
    private BigDecimal inscripcionPendiente;
    private BigDecimal montoMensualidad;
    private List<Integer> mesesPendientes;
    private BigDecimal saldo;
    private boolean solvente;
    private Integer idSolvencia;

    public EstadoCuenta(int idInscripcion, String carnet, String estudiante,
                        int anio, String grado, String seccion,
                        boolean sinTarifa, BigDecimal inscripcionPendiente,
                        BigDecimal montoMensualidad, List<Integer> mesesPendientes,
                        BigDecimal saldo, boolean solvente, Integer idSolvencia) {

        this.idInscripcion = idInscripcion;
        this.carnet = carnet;
        this.estudiante = estudiante;
        this.anio = anio;
        this.grado = grado;
        this.seccion = seccion;
        this.sinTarifa = sinTarifa;
        this.inscripcionPendiente = inscripcionPendiente;
        this.montoMensualidad = montoMensualidad;
        this.mesesPendientes = mesesPendientes;
        this.saldo = saldo;
        this.solvente = solvente;
        this.idSolvencia = idSolvencia;
    }

    public int getIdInscripcion() {
        return idInscripcion;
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

    public String getGrado() {
        return grado;
    }

    public String getSeccion() {
        return seccion;
    }

    public boolean isSinTarifa() {
        return sinTarifa;
    }

    public BigDecimal getInscripcionPendiente() {
        return inscripcionPendiente;
    }

    public BigDecimal getMontoMensualidad() {
        return montoMensualidad;
    }

    public List<Integer> getMesesPendientes() {
        return mesesPendientes;
    }

    public BigDecimal getSaldo() {
        return saldo;
    }

    public boolean isSolvente() {
        return solvente;
    }

    public Integer getIdSolvencia() {
        return idSolvencia;
    }
}