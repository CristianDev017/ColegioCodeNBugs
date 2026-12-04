package colegio.services;

import colegio.dao.SolvenciaDAO;
import colegio.dto.PeticionSolvencia;
import colegio.exception.ConflictoException;
import colegio.exception.DatosInvalidosException;
import colegio.exception.NoEncontradoException;
import colegio.model.DatosCuenta;
import colegio.model.EstadoCuenta;
import colegio.model.Solvencia;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class SolvenciaService {

    private final SolvenciaDAO dao = new SolvenciaDAO();

    public List<EstadoCuenta> listar(String buscar, int pagina, int tamano)
            throws SQLException {

        List<EstadoCuenta> lista = new ArrayList<>();

        for (DatosCuenta datos : dao.listar(limpiarBusqueda(buscar), pagina, tamano)) {
            lista.add(calcular(datos));
        }

        return lista;
    }

    public int contar(String buscar) throws SQLException {
        return dao.contar(limpiarBusqueda(buscar));
    }

    public Solvencia buscarConstancia(int idSolvencia)
            throws SQLException, DatosInvalidosException, NoEncontradoException {

        if (idSolvencia <= 0) {
            throw new DatosInvalidosException("ID de solvencia invalido");
        }

        Solvencia solvencia = dao.buscarPorId(idSolvencia);

        if (solvencia == null) {
            throw new NoEncontradoException("Solvencia no encontrada");
        }

        return solvencia;
    }

    public Solvencia generar(PeticionSolvencia peticion, int idUsuario)
            throws SQLException, DatosInvalidosException,
            NoEncontradoException, ConflictoException {

        if (peticion == null) {
            throw new DatosInvalidosException("Datos incompletos");
        }

        peticion.validar();

        DatosCuenta datos = dao.buscarCuenta(peticion.getIdInscripcion());

        if (datos == null) {
            throw new NoEncontradoException("Inscripcion activa no encontrada");
        }

        EstadoCuenta cuenta = calcular(datos);

        if (cuenta.isSinTarifa()) {
            throw new ConflictoException("El grado no tiene tarifa en este ciclo escolar");
        }

        if (!cuenta.isSolvente()) {
            throw new ConflictoException(
                    "El estudiante tiene un saldo pendiente de Q" + cuenta.getSaldo()
            );
        }

        int idSolvencia = dao.crear(datos.getIdEstudiante(), datos.getIdCiclo(), idUsuario);

        return dao.buscarPorId(idSolvencia);
    }

    private EstadoCuenta calcular(DatosCuenta datos) throws SQLException {

        List<Integer> pendientes = new ArrayList<>();

        if (datos.getMontoMensualidad() == null) {
            return new EstadoCuenta(
                    datos.getIdInscripcion(), datos.getCarnet(), datos.getEstudiante(),
                    datos.getAnio(), datos.getGrado(), datos.getSeccion(),
                    true, BigDecimal.ZERO, null, pendientes, BigDecimal.ZERO, false,
                    datos.getIdSolvencia()
            );
        }

        BigDecimal inscripcion = BigDecimal.ZERO;

        if (!dao.inscripcionPagada(datos.getIdEstudiante(), datos.getIdCiclo())) {
            inscripcion = datos.getMontoInscripcion();
        }

        List<Integer> pagados = dao.listarMesesPagados(
                datos.getIdEstudiante(), datos.getIdCiclo()
        );

        LocalDate hoy = LocalDate.now();
        LocalDate mes = LocalDate.parse(datos.getFechaInicio()).withDayOfMonth(1);
        LocalDate fin = LocalDate.parse(datos.getFechaFin());

        while (!mes.isAfter(fin)) {
            // Si el mes tiene menos dias que el dia de vencimiento se usa el ultimo dia
            int dia = Math.min(datos.getDiaVencimiento(), mes.lengthOfMonth());
            LocalDate vencimiento = mes.withDayOfMonth(dia);

            if (hoy.isAfter(vencimiento) && !pagados.contains(mes.getMonthValue())) {
                pendientes.add(mes.getMonthValue());
            }

            mes = mes.plusMonths(1);
        }

        BigDecimal saldo = inscripcion.add(
                datos.getMontoMensualidad().multiply(BigDecimal.valueOf(pendientes.size()))
        );

        boolean solvente = saldo.compareTo(BigDecimal.ZERO) == 0;

        return new EstadoCuenta(
                datos.getIdInscripcion(), datos.getCarnet(), datos.getEstudiante(),
                datos.getAnio(), datos.getGrado(), datos.getSeccion(),
                false, inscripcion, datos.getMontoMensualidad(), pendientes,
                saldo, solvente, datos.getIdSolvencia()
        );
    }

    private String limpiarBusqueda(String buscar) {
        if (buscar == null) {
            return "";
        }
        return buscar.trim();
    }
}