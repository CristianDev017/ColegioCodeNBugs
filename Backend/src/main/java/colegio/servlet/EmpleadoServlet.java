
package colegio.servlet;

import colegio.dto.PeticionEmpleado;
import colegio.exception.ConflictoException;
import colegio.exception.DatosInvalidosException;
import colegio.exception.NoEncontradoException;
import colegio.services.EmpleadoService;
import colegio.services.Permisos;
import colegio.util.Json;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;

@WebServlet("/api/empleados/*")
public class EmpleadoServlet extends HttpServlet {

    private final EmpleadoService service = new EmpleadoService();
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response) throws IOException {

        if (!verificarPermiso(request, response)) {
            return;
        }

        try {
            String ruta = request.getPathInfo();

            if (ruta == null || ruta.equals("/")) {
                int pagina = leerParametro(request, "pagina", 1);
                int tamano = leerParametro(request, "tamano", 10);

                if (pagina < 1 || tamano < 1 || tamano > 50) {
                    throw new DatosInvalidosException("Pagina o tamaño invalido");
                }

                int total = service.contar();
                Json.escribir(response, 200, Map.of(
                        "datos", service.listar(pagina, tamano),
                        "total", total,
                        "pagina", pagina,
                        "tamano", tamano
                ));
                return;
            }

            int idEmpleado = obtenerId(ruta);

            Json.escribir(
                    response, 200, service.buscarPorId(idEmpleado)
            );

        } catch (DatosInvalidosException e) {
            Json.error(response, 400, e.getMessage());
        } catch (NoEncontradoException e) {
            Json.error(response, 404, e.getMessage());
        } catch (SQLException e) {
            e.printStackTrace();
            Json.error(response, 500, "Error al consultar empleados");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response) throws IOException {

        if (!verificarPermiso(request, response)) {
            return;
        }

        String ruta = request.getPathInfo();

        if (ruta != null && !ruta.equals("/")) {
            Json.error(response, 404, "Ruta no encontrada");
            return;
        }

        try {
            PeticionEmpleado datos = gson.fromJson(
                    request.getReader(), PeticionEmpleado.class
            );

            service.crear(datos);

            Json.escribir(response, 201, Map.of(
                    "mensaje", "Empleado creado correctamente"
            ));

        } catch (DatosInvalidosException | JsonParseException e) {
            Json.error(response, 400, e.getMessage());
        } catch (ConflictoException e) {
            Json.error(response, 409, e.getMessage());
        } catch (SQLException e) {
            e.printStackTrace();
            Json.error(response, 500, "Error al crear empleado");
        }
    }

    @Override
    protected void doPut(HttpServletRequest request,
                         HttpServletResponse response) throws IOException {

        if (!verificarPermiso(request, response)) {
            return;
        }

        try {
            String ruta = request.getPathInfo();

            if (ruta == null || ruta.equals("/")) {
                throw new DatosInvalidosException(
                        "Indica el empleado"
                );
            }

            if (ruta.endsWith("/estado")) {

                int idEmpleado = obtenerId(
                        ruta.substring(0, ruta.length() - 7)
                );

                EstadoEmpleado datos = gson.fromJson(
                        request.getReader(), EstadoEmpleado.class
                );

                if (datos == null || datos.estado == null) {
                    throw new DatosInvalidosException(
                            "Indica el estado del empleado"
                    );
                }

                service.cambiarEstado(idEmpleado, datos.estado);

                Json.escribir(response, 200, Map.of(
                        "mensaje", "Estado actualizado correctamente"
                ));
                return;
            }

            int idEmpleado = obtenerId(ruta);

            PeticionEmpleado datos = gson.fromJson(
                    request.getReader(), PeticionEmpleado.class
            );

            service.editar(idEmpleado, datos);

            Json.escribir(response, 200, Map.of(
                    "mensaje", "Empleado actualizado correctamente"
            ));

        } catch (DatosInvalidosException | JsonParseException e) {
            Json.error(response, 400, e.getMessage());
        } catch (NoEncontradoException e) {
            Json.error(response, 404, e.getMessage());
        } catch (ConflictoException e) {
            Json.error(response, 409, e.getMessage());
        } catch (SQLException e) {
            e.printStackTrace();
            Json.error(response, 500, "Error al actualizar empleado");
        }
    }

    private int leerParametro(HttpServletRequest request, String nombre, int defecto)
            throws DatosInvalidosException {

        String valor = request.getParameter(nombre);
        if (valor == null || valor.isBlank()) {
            return defecto;
        }
        try {
            return Integer.parseInt(valor);
        } catch (NumberFormatException e) {
            throw new DatosInvalidosException("Parametro invalido: " + nombre);
        }
    }

    private int obtenerId(String ruta) throws DatosInvalidosException {

        if (ruta == null || !ruta.startsWith("/")) {
            throw new DatosInvalidosException(
                    "ID de empleado invalido"
            );
        }

        String numero = ruta.substring(1);

        if (numero.isEmpty() || numero.contains("/")) {
            throw new DatosInvalidosException(
                    "ID de empleado invalido"
            );
        }

        try {
            int id = Integer.parseInt(numero);

            if (id <= 0) {
                throw new DatosInvalidosException(
                        "ID de empleado invalido"
                );
            }

            return id;

        } catch (NumberFormatException e) {
            throw new DatosInvalidosException(
                    "ID de empleado invalido"
            );
        }
    }

    private boolean verificarPermiso(HttpServletRequest request,
                                     HttpServletResponse response)
            throws IOException {

        String rol = (String) request.getAttribute("rol");

        if (!Permisos.tienePermiso(rol, "ADMIN")) {
            Json.error(response, 403,
                    "No tienes permiso para administrar empleados");
            return false;
        }

        return true;
    }

    private static class EstadoEmpleado {
        String estado;
    }
}
