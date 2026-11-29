
package colegio.servlet;

import colegio.dto.PeticionAsignacionMaestro;
import colegio.exception.ConflictoException;
import colegio.exception.DatosInvalidosException;
import colegio.exception.NoEncontradoException;
import colegio.services.AsignacionMaestroService;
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

@WebServlet("/api/asignaciones/*")
public class AsignacionMaestroServlet extends HttpServlet {

    private final AsignacionMaestroService service =
            new AsignacionMaestroService();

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
                    throw new DatosInvalidosException(
                            "Pagina o tamaño invalido"
                    );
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

            if (ruta.equals("/maestros")) {
                Json.escribir(response, 200, service.listarMaestros());
                return;
            }

            if (ruta.equals("/cursos")) {
                Json.escribir(response, 200, service.listarCursos());
                return;
            }

            Json.error(response, 404, "Ruta no encontrada");

        } catch (DatosInvalidosException e) {
            Json.error(response, 400, e.getMessage());
        } catch (SQLException e) {
            e.printStackTrace();
            Json.error(response, 500,
                    "Error al consultar las asignaciones");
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
            PeticionAsignacionMaestro datos = gson.fromJson(
                    request.getReader(),
                    PeticionAsignacionMaestro.class
            );

            service.crear(datos);

            Json.escribir(response, 201, Map.of(
                    "mensaje", "Asignacion creada correctamente"
            ));

        } catch (DatosInvalidosException | JsonParseException e) {
            Json.error(response, 400, e.getMessage());
        } catch (ConflictoException e) {
            Json.error(response, 409, e.getMessage());
        } catch (SQLException e) {
            e.printStackTrace();
            Json.error(response, 500,
                    "Error al crear la asignacion");
        }
    }

    @Override
    protected void doPut(HttpServletRequest request,
                         HttpServletResponse response) throws IOException {

        if (!verificarPermiso(request, response)) {
            return;
        }

        try {
            int id = obtenerId(request.getPathInfo());

            PeticionAsignacionMaestro datos = gson.fromJson(
                    request.getReader(),
                    PeticionAsignacionMaestro.class
            );

            service.editar(id, datos);

            Json.escribir(response, 200, Map.of(
                    "mensaje", "Asignacion actualizada correctamente"
            ));

        } catch (DatosInvalidosException | JsonParseException e) {
            Json.error(response, 400, e.getMessage());
        } catch (NoEncontradoException e) {
            Json.error(response, 404, e.getMessage());
        } catch (ConflictoException e) {
            Json.error(response, 409, e.getMessage());
        } catch (SQLException e) {
            e.printStackTrace();
            Json.error(response, 500,
                    "Error al actualizar la asignacion");
        }
    }

    @Override
    protected void doDelete(HttpServletRequest request,
                            HttpServletResponse response) throws IOException {

        if (!verificarPermiso(request, response)) {
            return;
        }

        try {
            int id = obtenerId(request.getPathInfo());

            service.eliminar(id);

            Json.escribir(response, 200, Map.of(
                    "mensaje", "Asignacion eliminada correctamente"
            ));

        } catch (DatosInvalidosException e) {
            Json.error(response, 400, e.getMessage());
        } catch (NoEncontradoException e) {
            Json.error(response, 404, e.getMessage());
        } catch (ConflictoException e) {
            Json.error(response, 409, e.getMessage());
        } catch (SQLException e) {
            e.printStackTrace();
            Json.error(response, 500,
                    "Error al eliminar la asignacion");
        }
    }

    private int leerParametro(HttpServletRequest request,
                              String nombre, int defecto)
            throws DatosInvalidosException {

        String valor = request.getParameter(nombre);

        if (valor == null || valor.isBlank()) {
            return defecto;
        }

        try {
            return Integer.parseInt(valor);
        } catch (NumberFormatException e) {
            throw new DatosInvalidosException(
                    "Parametro invalido: " + nombre
            );
        }
    }

    private int obtenerId(String ruta)
            throws DatosInvalidosException {

        if (ruta == null || !ruta.startsWith("/")) {
            throw new DatosInvalidosException(
                    "ID de asignacion invalido"
            );
        }

        String numero = ruta.substring(1);

        if (numero.isEmpty() || numero.contains("/")) {
            throw new DatosInvalidosException(
                    "ID de asignacion invalido"
            );
        }

        try {
            int id = Integer.parseInt(numero);

            if (id <= 0) {
                throw new DatosInvalidosException(
                        "ID de asignacion invalido"
                );
            }

            return id;

        } catch (NumberFormatException e) {
            throw new DatosInvalidosException(
                    "ID de asignacion invalido"
            );
        }
    }

    private boolean verificarPermiso(HttpServletRequest request,
                                     HttpServletResponse response)
            throws IOException {

        String rol = (String) request.getAttribute("rol");

        if (!Permisos.tienePermiso(rol, "ADMIN")) {
            Json.error(response, 403,
                    "No tienes permiso para administrar asignaciones");
            return false;
        }

        return true;
    }
}
