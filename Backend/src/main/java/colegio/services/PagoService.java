package colegio.services;

import colegio.dao.ActividadExtraDAO;
import colegio.dao.PagoDAO;
import colegio.dto.PeticionPago;
import colegio.exception.ConflictoException;
import colegio.exception.DatosInvalidosException;
import colegio.exception.NoEncontradoException;
import colegio.model.ActividadExtra;
import colegio.model.DatosCobro;
import colegio.model.Pago;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class PagoService {

    private final PagoDAO dao = new PagoDAO();
    private final ActividadExtraDAO actividadDao = new ActividadExtraDAO();

    public List<Pago> listar(String buscar, int pagina, int tamano)
            throws SQLException {
        return dao.listar(limpiarBusqueda(buscar), pagina, tamano);
    }

    public int contar(String buscar) throws SQLException {
        return dao.contar(limpiarBusqueda(buscar));
    }

    public List<Map<String, Object>> listarInscripcionesPagables()
            throws SQLException {
        return dao.listarInscripcionesPagables();
    }

    public List<Map<String, Object>> listarActividadesActivas()
            throws SQLException {
        return dao.listarActividadesActivas();
    }

    public BigDecimal registrar(PeticionPago datos, int idUsuario)
            throws SQLException, DatosInvalidosException,
            NoEncontradoException, ConflictoException {

        if (datos == null) {
            throw new DatosInvalidosException("Datos incompletos");
        }

        datos.validar();

        DatosCobro cobro = dao.obtenerDatosCobro(datos.getIdInscripcion());

        if (cobro == null) {
            throw new NoEncontradoException("Inscripcion no encontrada");
        }

        if (!cobro.getEstadoInscripcion().equals("ACTIVA")) {
            throw new ConflictoException("La inscripcion no esta activa");
        }

        if (cobro.getEstadoCiclo().equals("CERRADO")) {
            throw new ConflictoException("No se pueden registrar pagos de un ciclo cerrado");
        }

        BigDecimal monto;
        int cupoActividad = 0;

        // El monto sale de la tarifa o de la actividad, no se escribe a mano
        if (datos.getConcepto().equals("INSCRIPCION")) {
            monto = cobro.getMontoInscripcion();

        } else if (datos.getConcepto().equals("MENSUALIDAD")) {
            monto = cobro.getMontoMensualidad();

            if (!mesDelCiclo(cobro.getFechaInicio(), cobro.getFechaFin(), datos.getMes())) {
                throw new ConflictoException("Ese mes no pertenece al ciclo escolar");
            }

        } else {
            ActividadExtra actividad = actividadDao.buscarPorId(datos.getIdActividad());

            if (actividad == null) {
                throw new NoEncontradoException("Actividad no encontrada");
            }

            if (!actividad.isActivo()) {
                throw new ConflictoException("La actividad esta inactiva");
            }

            monto = actividad.getCosto();
            cupoActividad = actividad.getCupoTotal();
        }

        if (monto == null) {
            throw new ConflictoException("El grado no tiene tarifa en este ciclo escolar");
        }

        if (monto.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ConflictoException("El monto a cobrar debe ser mayor que cero");
        }

        int resultado = dao.crear(
                cobro.getIdEstudiante(),
                cobro.getIdCiclo(),
                datos.getIdActividad(),
                idUsuario,
                datos.getConcepto(),
                datos.getMes(),
                monto,
                cupoActividad
        );

        if (resultado == PagoDAO.DUPLICADO) {
            throw new ConflictoException("Ese pago ya fue registrado");
        }

        if (resultado == PagoDAO.SIN_CUPO) {
            throw new ConflictoException("La actividad ya no tiene cupo disponible");
        }

        return monto;
    }

    private boolean mesDelCiclo(String inicio, String fin, int mes) {

        LocalDate fecha = LocalDate.parse(inicio).withDayOfMonth(1);
        LocalDate limite = LocalDate.parse(fin);

        while (!fecha.isAfter(limite)) {
            if (fecha.getMonthValue() == mes) {
                return true;
            }
            fecha = fecha.plusMonths(1);
        }

        return false;
    }

    private String limpiarBusqueda(String buscar) {
        if (buscar == null) {
            return "";
        }
        return buscar.trim();
    }
}