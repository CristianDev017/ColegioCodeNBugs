
package colegio.services;

import colegio.conexion.Conexion;
import colegio.dao.EmpleadoDAO;
import colegio.dto.PeticionEmpleado;
import colegio.exception.ConflictoException;
import colegio.exception.DatosInvalidosException;
import colegio.exception.NoEncontradoException;
import colegio.model.Empleado;

import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Base64;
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

        boolean crearCuenta = !datos.getPuesto().equals("Administrativo")
                && (!datos.getPuesto().equals("Limpieza") || datos.tieneCuenta());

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

        if (idEmpleado <= 0) {
            throw new DatosInvalidosException("ID de empleado invalido");
        }
        if (datos == null) {
            throw new DatosInvalidosException(
                    "Debes ingresar los datos del empleado"
            );
        }
        datos.validar();

        try (Connection con = Conexion.obtenerConexion()) {
            con.setAutoCommit(false);

            try {
                Empleado empleado = dao.buscarPorId(con, idEmpleado);
                if (empleado == null) {
                    throw new NoEncontradoException("Empleado no encontrado");
                }

                if (dao.existeDpi(con, datos.getDpi(), idEmpleado)) {
                    throw new ConflictoException(
                            "Ya existe un empleado con ese DPI"
                    );
                }

                if (empleado.getIdUsuario() != null) {
                    datos.validarCuentaEdicion();

                    if (dao.existeUsername(con, datos.getUsername(), empleado.getIdUsuario())) {
                        throw new ConflictoException(
                                "El nombre de usuario ya esta registrado"
                        );
                    }
                    if (dao.existeCorreo(con, datos.getCorreo(), empleado.getIdUsuario())) {
                        throw new ConflictoException(
                                "El correo ya esta registrado"
                        );
                    }

                    String password = datos.getPassword() == null
                            || datos.getPassword().isBlank()
                            ? null
                            : Base64.getEncoder().encodeToString(
                            datos.getPassword().getBytes(StandardCharsets.UTF_8));
                    dao.editarCuenta(con, empleado.getIdUsuario(),
                            datos.getUsername(), datos.getCorreo(), password);
                }

                dao.editar(con, idEmpleado, datos);
                con.commit();

            } catch (SQLException | DatosInvalidosException
                     | NoEncontradoException | ConflictoException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new ConflictoException(
                        "El DPI, usuario o correo ya esta registrado"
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
            default -> throw new DatosInvalidosException(
                    "No existe un rol para ese puesto"
            );
        };
    }
}
