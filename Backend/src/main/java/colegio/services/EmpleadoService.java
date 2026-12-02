
package colegio.services;

import colegio.dao.EmpleadoDAO;
import colegio.dto.PeticionEmpleado;
import colegio.exception.ConflictoException;
import colegio.exception.DatosInvalidosException;
import colegio.exception.NoEncontradoException;
import colegio.model.Empleado;

import java.sql.SQLException;
import java.util.List;

public class EmpleadoService {

    private final EmpleadoDAO dao = new EmpleadoDAO();

    public List<Empleado> listar(int pagina, int tamano) throws SQLException {
        return dao.listar(pagina, tamano);
    }

    public int contar() throws SQLException {
        return dao.contar();
    }

    public Empleado buscarPorId(int idEmpleado)
            throws SQLException, DatosInvalidosException,
            NoEncontradoException {

        if (idEmpleado <= 0) {
            throw new DatosInvalidosException("ID de empleado invalido");
        }

        Empleado empleado = dao.buscarPorId(idEmpleado);

        if (empleado == null) {
            throw new NoEncontradoException("Empleado no encontrado");
        }

        return empleado;
    }

    public void crear(PeticionEmpleado datos)
            throws SQLException, DatosInvalidosException,
            ConflictoException {

        if (datos == null) {
            throw new DatosInvalidosException(
                    "Debes ingresar los datos del empleado"
            );
        }

        datos.validar();

        if (dao.existeDpi(datos.getDpi(), 0)) {
            throw new ConflictoException(
                    "Ya existe un empleado con ese DPI"
            );
        }

        boolean crearCuenta = !datos.getPuesto().equals("Limpieza")
                || datos.tieneCuenta();

        String rol = null;

        if (crearCuenta) {
            datos.validarCuenta();
            rol = obtenerRol(datos.getPuesto());
        }

        try {
            dao.crear(datos, rol);
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new ConflictoException(
                        "El DPI, usuario o correo ya esta registrado"
                );
            }
            throw e;
        }
    }

    public void editar(int idEmpleado, PeticionEmpleado datos)
            throws SQLException, DatosInvalidosException,
            NoEncontradoException, ConflictoException {

        buscarPorId(idEmpleado);
        validarEdicion(datos, idEmpleado);

        try {
            dao.editar(idEmpleado, datos);
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new ConflictoException(
                        "El DPI o usuario ya esta registrado"
                );
            }
            throw e;
        }
    }

    public void cambiarEstado(int idEmpleado, String estado)
            throws SQLException, DatosInvalidosException,
            NoEncontradoException {

        buscarPorId(idEmpleado);

        if (estado == null ||
                (!estado.equals("ACTIVO") && !estado.equals("INACTIVO"))) {
            throw new DatosInvalidosException("Estado invalido");
        }

        dao.cambiarEstado(idEmpleado, estado);
    }

    private String obtenerRol(String puesto)
            throws DatosInvalidosException {

        return switch (puesto) {
            case "Maestro" -> "MAESTRO";
            case "Secretaría" -> "SECRETARIA";
            case "Biblioteca" -> "BIBLIOTECARIO";
            case "Mantenimiento", "Limpieza" -> "MANTENIMIENTO";
            case "Administrativo" -> "ADMIN";
            default -> throw new DatosInvalidosException(
                    "No existe un rol para ese puesto"
            );
        };
    }

    private void validarEdicion(PeticionEmpleado datos, int idExcluir)
            throws SQLException, DatosInvalidosException,
            ConflictoException {

        if (datos == null) {
            throw new DatosInvalidosException(
                    "Debes ingresar los datos del empleado"
            );
        }

        datos.validar();

        if (dao.existeDpi(datos.getDpi(), idExcluir)) {
            throw new ConflictoException(
                    "Ya existe un empleado con ese DPI"
            );
        }

        if (datos.getIdUsuario() != null) {

            if (!dao.existeUsuario(datos.getIdUsuario())) {
                throw new DatosInvalidosException(
                        "El usuario seleccionado no existe"
                );
            }

            if (dao.usuarioAsignado(datos.getIdUsuario(), idExcluir)) {
                throw new ConflictoException(
                        "El usuario ya esta asignado a otro empleado"
                );
            }
        }
    }
}
