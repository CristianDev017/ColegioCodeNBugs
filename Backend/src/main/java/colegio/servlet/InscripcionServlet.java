package colegio.servlet;

import colegio.dto.PeticionInscripcion;
import colegio.exception.ConflictoException;
import colegio.exception.DatosInvalidosException;
import colegio.exception.NoEncontradoException;
import colegio.services.InscripcionService;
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

@WebServlet("/api/inscripciones/*")
public class InscripcionServlet extends HttpServlet {

    private final InscripcionService service = new InscripcionService();
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        if (!verificarPermiso(request, response)) {
            return;
        }

        try {
            String ruta = request.getPathInfo();

            if (ruta == null || ruta.equals("/")) {
                int pagina = leerParametro(request, "pagina", 1);
                int tamano = leerParametro(request, "tamano", 10);
                String buscar = request.getParameter("buscar");

                if (pagina < 1 || tamano < 1 || tamano > 50) {
                    throw new DatosInvalidosException("Página o tamaño inválido");
                }

                int total = service.contar(buscar);

                Json.escribir(response, 200, Map.of(
                        "datos", service.listar(buscar, pagina, tamano),
                        "total", total,
                        "pagina", pagina,
                        "tamano", tamano
                ));
                return;
            }

            if (ruta.equals("/secciones")) {
                Json.escribir(response, 200, service.listarSeccionesDisponibles());
                return;
            }

            if (ruta.equals("/estudiantes")) {
                int idSeccion = leerParametro(request, "idSeccion", 0);

                Json.escribir(response, 200, service.listarEstudiantesDisponibles(
                        request.getParameter("buscar"), idSeccion
                ));
                return;
            }

            Json.error(response, 404, "Ruta no encontrada");

        } catch (DatosInvalidosException e) {
            Json.error(response, 400, e.getMessage());
        } catch (SQLException e) {
            e.printStackTrace();
            Json.error(response, 500, "Error al consultar las inscripciones");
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
            PeticionInscripcion datos = gson.fromJson(
                    request.getReader(), PeticionInscripcion.class
            );

            // Se guarda quien inscribio, viene del token
            int idUsuario = (Integer) request.getAttribute("usuarioId");

            service.crear(datos, idUsuario);

            Json.escribir(response, 201, Map.of(
                    "mensaje", "Estudiante inscrito correctamente"
            ));

        } catch (DatosInvalidosException | JsonParseException e) {
            Json.error(response, 400, e.getMessage());
        } catch (NoEncontradoException e) {
            Json.error(response, 404, e.getMessage());
        } catch (ConflictoException e) {
            Json.error(response, 409, e.getMessage());
        } catch (SQLException e) {
            e.printStackTrace();
            Json.error(response, 500, "Error al inscribir al estudiante");
        }
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        if (!verificarPermiso(request, response)) {
            return;
        }

        try {
            String ruta = request.getPathInfo();

            if (ruta == null || ruta.equals("/")) {
                throw new DatosInvalidosException("Indica la inscripcion");
            }

            if (ruta.endsWith("/estado")) {

                int id = obtenerId(ruta.substring(0, ruta.length() - 7));

                EstadoInscripcion datos = gson.fromJson(
                        request.getReader(), EstadoInscripcion.class
                );

                if (datos == null || datos.estado == null) {
                    throw new DatosInvalidosException("Indica el estado de la inscripcion");
                }

                service.cambiarEstado(id, datos.estado);

                Json.escribir(response, 200, Map.of(
                        "mensaje", "Estado actualizado correctamente"
                ));
                return;
            }

            int id = obtenerId(ruta);

            PeticionInscripcion datos = gson.fromJson(
                    request.getReader(), PeticionInscripcion.class
            );

            service.cambiarSeccion(id, datos);

            Json.escribir(response, 200, Map.of(
                    "mensaje", "Seccion actualizada correctamente"
            ));

        } catch (DatosInvalidosException | JsonParseException e) {
            Json.error(response, 400, e.getMessage());
        } catch (NoEncontradoException e) {
            Json.error(response, 404, e.getMessage());
        } catch (ConflictoException e) {
            Json.error(response, 409, e.getMessage());
        } catch (SQLException e) {
            e.printStackTrace();
            Json.error(response, 500, "Error al actualizar la inscripcion");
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
            throw new DatosInvalidosException("ID de inscripcion invalido");
        }

        String numero = ruta.substring(1);

        if (numero.isEmpty() || numero.contains("/")) {
            throw new DatosInvalidosException("ID de inscripcion invalido");
        }

        try {
            int id = Integer.parseInt(numero);

            if (id <= 0) {
                throw new DatosInvalidosException("ID de inscripcion invalido");
            }

            return id;

        } catch (NumberFormatException e) {
            throw new DatosInvalidosException("ID de inscripcion invalido");
        }
    }

    private boolean verificarPermiso(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        String rol = (String) request.getAttribute("rol");

        if (!Permisos.tienePermiso(rol, "SECRETARIA", "SUPER_ADMIN")) {
            Json.error(response, 403, "No tienes permiso para administrar inscripciones");
            return false;
        }

        return true;
    }

    private static class EstadoInscripcion {
        String estado;
    }
}