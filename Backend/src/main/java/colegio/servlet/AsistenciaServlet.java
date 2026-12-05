package colegio.servlet;

import colegio.dto.PeticionAsistencia;
import colegio.exception.ConflictoException;
import colegio.exception.DatosInvalidosException;
import colegio.exception.NoEncontradoException;
import colegio.services.AsistenciaService;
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

@WebServlet("/api/asistencia/*")
public class AsistenciaServlet extends HttpServlet {

    private final AsistenciaService service = new AsistenciaService();
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        if (!verificarPermiso(request, response)) {
            return;
        }

        String ruta = request.getPathInfo();

        boolean historial = ruta != null && ruta.equals("/historial");

        if (ruta != null && !ruta.equals("/") && !historial) {
            Json.error(response, 404, "Ruta no encontrada");
            return;
        }

        try {
            int idUsuario = (Integer) request.getAttribute("usuarioId");
            int idAsignacion = leerParametro(request, "idAsignacion", 0);
            int pagina = leerParametro(request, "pagina", 1);
            int tamano = leerParametro(request, "tamano", 10);
            String buscar = request.getParameter("buscar");

            if (pagina < 1 || tamano < 1 || tamano > 50) {
                throw new DatosInvalidosException("Pagina o tamaño invalido");
            }

            if (historial) {
                Json.escribir(response, 200, Map.of(
                        "datos", service.listarHistorial(idAsignacion, idUsuario, buscar, pagina, tamano),
                        "total", service.contarHistorial(idAsignacion, idUsuario, buscar),
                        "pagina", pagina,
                        "tamano", tamano
                ));
                return;
            }

            int total = service.contar(idAsignacion, idUsuario, buscar);

            Json.escribir(response, 200, Map.of(
                    "datos", service.listar(idAsignacion, idUsuario, buscar, pagina, tamano),
                    "total", total,
                    "pagina", pagina,
                    "tamano", tamano,
                    "fecha", service.hoy().toString()
            ));

        } catch (DatosInvalidosException e) {
            Json.error(response, 400, e.getMessage());
        } catch (NoEncontradoException e) {
            Json.error(response, 404, e.getMessage());
        } catch (SQLException e) {
            e.printStackTrace();
            Json.error(response, 500, "Error al consultar la asistencia");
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

            PeticionAsistencia datos = gson.fromJson(
                    request.getReader(), PeticionAsistencia.class
            );

            service.guardar(datos, idUsuario);

            Json.escribir(response, 200, Map.of(
                    "mensaje", "Asistencia guardada correctamente"
            ));

        } catch (DatosInvalidosException | JsonParseException e) {
            Json.error(response, 400, e.getMessage());
        } catch (NoEncontradoException e) {
            Json.error(response, 404, e.getMessage());
        } catch (ConflictoException e) {
            Json.error(response, 409, e.getMessage());
        } catch (SQLException e) {
            e.printStackTrace();
            Json.error(response, 500, "Error al guardar la asistencia");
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
            Json.error(response, 403, "No tienes permiso para registrar asistencia");
            return false;
        }

        return true;
    }
}