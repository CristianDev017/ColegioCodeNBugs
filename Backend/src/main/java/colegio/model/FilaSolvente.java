package colegio.model;

import java.math.BigDecimal;

public class FilaSolvente {

    private String carnet;
    private String estudiante;
    private String grado;
    private String seccion;
    private String estado;
    private int mensualidadesPendientes;
    private BigDecimal monto;

    public FilaSolvente(String carnet, String estudiante, String grado, String seccion,
                        String estado, int mensualidadesPendientes, BigDecimal monto) {

        this.carnet = carnet;
        this.estudiante = estudiante;
        this.grado = grado;
        this.seccion = seccion;
        this.estado = estado;
        this.mensualidadesPendientes = mensualidadesPendientes;
        this.monto = monto;
    }

    public String getCarnet() {
        return carnet;
    }

    public String getEstudiante() {
        return estudiante;
    }

    public String getGrado() {
        return grado;
    }

    public String getSeccion() {
        return seccion;
    }

    // SOLVENTE, MOROSO o SIN TARIFA
    public String getEstado() {
        return estado;
    }

    public int getMensualidadesPendientes() {
        return mensualidadesPendientes;
    }

    // Total que debe: mensualidades vencidas mas la inscripcion si no se ha pagado
    public BigDecimal getMonto() {
        return monto;
    }
}