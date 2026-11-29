
package colegio.services;

import colegio.dao.TarifaDAO;
import colegio.dto.PeticionTarifa;
import colegio.exception.ConflictoException;
import colegio.exception.DatosInvalidosException;
import colegio.exception.NoEncontradoException;
import colegio.model.Tarifa;

import java.sql.SQLException;
import java.util.List;

public class TarifaService {

    private final TarifaDAO dao = new TarifaDAO();

    public List<Tarifa> listar(int pagina, int tamano)
            throws SQLException {
        return dao.listar(pagina, tamano);
    }

    public int contar() throws SQLException {
        return dao.contar();
    }

    public Tarifa buscarPorId(int idTarifa)
            throws SQLException, DatosInvalidosException,
            NoEncontradoException {

        if (idTarifa <= 0) {
            throw new DatosInvalidosException("ID de tarifa invalido");
        }

        Tarifa tarifa = dao.buscarPorId(idTarifa);

        if (tarifa == null) {
            throw new NoEncontradoException("Tarifa no encontrada");
        }

        return tarifa;
    }

    public void crear(PeticionTarifa datos)
            throws SQLException, DatosInvalidosException,
            ConflictoException {

        validar(datos, 0);

        try {
            dao.crear(
                    datos.getIdGrado(),
                    datos.getIdCiclo(),
                    datos.getMontoInscripcion(),
                    datos.getMontoMensualidad(),
                    datos.getDiaVencimiento()
            );
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new ConflictoException(
                        "Ya existe una tarifa para ese grado y ciclo"
                );
            }
            throw e;
        }
    }

    public void editar(int idTarifa, PeticionTarifa datos)
            throws SQLException, DatosInvalidosException,
            NoEncontradoException, ConflictoException {

        buscarPorId(idTarifa);
        validar(datos, idTarifa);

        try {
            dao.editar(
                    idTarifa,
                    datos.getIdGrado(),
                    datos.getIdCiclo(),
                    datos.getMontoInscripcion(),
                    datos.getMontoMensualidad(),
                    datos.getDiaVencimiento()
            );
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new ConflictoException(
                        "Ya existe una tarifa para ese grado y ciclo"
                );
            }
            throw e;
        }
    }

    private void validar(PeticionTarifa datos, int idExcluir)
            throws SQLException, DatosInvalidosException,
            ConflictoException {

        if (datos == null) {
            throw new DatosInvalidosException(
                    "Ingresa los datos de la tarifa"
            );
        }

        datos.validar();

        if (!dao.existeGrado(datos.getIdGrado())) {
            throw new DatosInvalidosException("El grado no existe");
        }

        if (!dao.existeCiclo(datos.getIdCiclo())) {
            throw new DatosInvalidosException("El ciclo escolar no existe");
        }

        if (dao.existeDuplicado(
                datos.getIdGrado(), datos.getIdCiclo(), idExcluir)) {
            throw new ConflictoException(
                    "Ya existe una tarifa para ese grado y ciclo"
            );
        }
    }
}
