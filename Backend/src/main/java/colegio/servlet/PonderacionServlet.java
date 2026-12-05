package colegio.servlet;

import colegio.dto.PeticionPonderacion;
import colegio.exception.ConflictoException;
import colegio.exception.DatosInvalidosException;
import colegio.exception.NoEncontradoException;
import colegio.services.Permisos;
import colegio.services.PonderacionService;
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

@WebServlet("/api/ponderaciones/*")
public class PonderacionServlet extends HttpServlet {

    private final PonderacionService service = new PonderacionService();
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        if (!verificarPermiso(request, response)) {
            return;
        }

        String ruta = request.getPathInfo();

        if (ruta != null && !ruta.equals("/")) {
            Json.error(response, 404, "Ruta no encontrada");
            return;
        }

        try {
            int idUsuario = (Integer) request.getAttribute("usuarioId");
            int idAsignacion = leerParametro(request, "idAsignacion", 0);
            int pagina = leerParametro(request, "pagina", 1);
            int tamano = leerParametro(request, "tamano", 10);

            if (pagina < 1 || tamano < 1 || tamano > 50) {
                throw new DatosInvalidosException("Pagina o tamaño invalido");
            }

            int total = service.contar(idAsignacion, idUsuario);

            Json.escribir(response, 200, Map.of(
                    "datos", service.listar(idAsignacion, idUsuario, pagina, tamano),
                    "total", total,
                    "pagina", pagina,
                    "tamano", tamano,
                    "totalAsignado", service.totalAsignado(idAsignacion)
            ));

        } catch (DatosInvalidosException e) {
            Json.error(response, 400, e.getMessage());
        } catch (NoEncontradoException e) {
            Json.error(response, 404, e.getMessage());
        } catch (SQLException e) {
            e.printStackTrace();
            Json.error(response, 500, "Error al consultar las actividades");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        if (!verificarPermiso(request, response)) {
            return;
        }

        String ruta = request.getPathInfo();

        if (ruta != null && !ruta.equals("/")) {
            Json.error(response, 404, "Ruta no encontrada");
            return;
        }

        try {
            int idUsuario = (Integer) request.getAttribute("usuarioId");

            PeticionPonderacion datos = gson.fromJson(
                    request.getReader(), PeticionPonderacion.class
            );

            service.crear(datos, idUsuario);

            Json.escribir(response, 201, Map.of(
                    "mensaje", "Actividad creada correctamente"
            ));

        } catch (DatosInvalidosException | JsonParseException e) {
            Json.error(response, 400, e.getMessage());
        } catch (NoEncontradoException e) {
            Json.error(response, 404, e.getMessage());
        } catch (ConflictoException e) {
            Json.error(response, 409, e.getMessage());
        } catch (SQLException e) {
            e.printStackTrace();
            Json.error(response, 500, "Error al crear la actividad");
        }
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        if (!verificarPermiso(request, response)) {
            return;
        }

        String ruta = request.getPathInfo();

        if (ruta == null || !ruta.matches("/\\d+")) {
            Json.error(response, 404, "Ruta no encontrada");
            return;
        }

        try {
            int idUsuario = (Integer) request.getAttribute("usuarioId");
            int idPonderacion = Integer.parseInt(ruta.substring(1));

            PeticionPonderacion datos = gson.fromJson(
                    request.getReader(), PeticionPonderacion.class
            );

            service.editar(idPonderacion, datos, idUsuario);

            Json.escribir(response, 200, Map.of(
                    "mensaje", "Actividad actualizada correctamente"
            ));

        } catch (DatosInvalidosException | JsonParseException | NumberFormatException e) {
            Json.error(response, 400, e.getMessage());
        } catch (NoEncontradoException e) {
            Json.error(response, 404, e.getMessage());
        } catch (ConflictoException e) {
            Json.error(response, 409, e.getMessage());
        } catch (SQLException e) {
            e.printStackTrace();
            Json.error(response, 500, "Error al actualizar la actividad");
        }
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        if (!verificarPermiso(request, response)) {
            return;
        }

        String ruta = request.getPathInfo();

        if (ruta == null || !ruta.matches("/\\d+")) {
            Json.error(response, 404, "Ruta no encontrada");
            return;
        }

        try {
            int idUsuario = (Integer) request.getAttribute("usuarioId");
            int idPonderacion = Integer.parseInt(ruta.substring(1));

            service.eliminar(idPonderacion, idUsuario);

            Json.escribir(response, 200, Map.of(
                    "mensaje", "Actividad eliminada correctamente"
            ));

        } catch (DatosInvalidosException | NumberFormatException e) {
            Json.error(response, 400, e.getMessage());
        } catch (NoEncontradoException e) {
            Json.error(response, 404, e.getMessage());
        } catch (ConflictoException e) {
            Json.error(response, 409, e.getMessage());
        } catch (SQLException e) {
            e.printStackTrace();
            Json.error(response, 500, "Error al eliminar la actividad");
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

    private boolean verificarPermiso(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        String rol = (String) request.getAttribute("rol");

        if (!Permisos.tienePermiso(rol, "MAESTRO", "SUPER_ADMIN")) {
            Json.error(response, 403, "No tienes permiso para administrar actividades");
            return false;
        }

        return true;
    }
}