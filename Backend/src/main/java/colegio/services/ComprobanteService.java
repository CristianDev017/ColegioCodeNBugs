package colegio.services;

import colegio.dao.ComprobanteDAO;
import colegio.dto.PeticionComprobante;
import colegio.exception.ConflictoException;
import colegio.exception.DatosInvalidosException;
import colegio.exception.NoEncontradoException;
import colegio.model.Comprobante;

import java.sql.SQLException;
import java.util.List;

public class ComprobanteService {

    private final ComprobanteDAO dao = new ComprobanteDAO();

    public List<Comprobante> listar(String buscar, int pagina, int tamano)
            throws SQLException {
        return dao.listar(limpiarBusqueda(buscar), pagina, tamano);
    }

    public int contar(String buscar) throws SQLException {
        return dao.contar(limpiarBusqueda(buscar));
    }

    public Comprobante buscarPorPago(int idPago)
            throws SQLException, DatosInvalidosException, NoEncontradoException {

        if (idPago <= 0) {
            throw new DatosInvalidosException("ID de pago invalido");
        }

        Comprobante comprobante = dao.buscarPorPago(idPago);

        if (comprobante == null) {
            throw new NoEncontradoException("Pago no encontrado");
        }

        if (comprobante.getNumero() == null) {
            throw new NoEncontradoException("El pago todavia no tiene comprobante");
        }

        return comprobante;
    }

    public String generar(PeticionComprobante datos)
            throws SQLException, DatosInvalidosException,
            NoEncontradoException, ConflictoException {

        if (datos == null) {
            throw new DatosInvalidosException("Datos incompletos");
        }

        datos.validar();

        Comprobante pago = dao.buscarPorPago(datos.getIdPago());

        if (pago == null) {
            throw new NoEncontradoException("Pago no encontrado");
        }

        if (pago.getNumero() != null) {
            throw new ConflictoException("El pago ya tiene comprobante");
        }

        try {
            return dao.generar(datos.getIdPago());

        } catch (SQLException e) {
            // 1062 es llave duplicada, pasa si lo generan dos personas a la vez
            if (e.getErrorCode() == 1062) {
                throw new ConflictoException("El pago ya tiene comprobante");
            }
            throw e;
        }
    }

    private String limpiarBusqueda(String buscar) {
        if (buscar == null) {
            return "";
        }
        return buscar.trim();
    }
}