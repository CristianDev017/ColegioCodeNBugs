package colegio.model;

import java.math.BigDecimal;

public class ResumenPagos {

    private BigDecimal totalPagado;
    private BigDecimal saldoPendiente;
    private String estadoCuenta;

    public ResumenPagos(BigDecimal totalPagado, BigDecimal saldoPendiente,
                        String estadoCuenta) {

        this.totalPagado = totalPagado;
        this.saldoPendiente = saldoPendiente;
        this.estadoCuenta = estadoCuenta;
    }

    // Suma de los pagos que cumplen el filtro
    public BigDecimal getTotalPagado() {
        return totalPagado;
    }

    // Solo viene cuando se filtra por un estudiante
    public BigDecimal getSaldoPendiente() {
        return saldoPendiente;
    }

    // Solo viene cuando se filtra por un estudiante
    public String getEstadoCuenta() {
        return estadoCuenta;
    }
}