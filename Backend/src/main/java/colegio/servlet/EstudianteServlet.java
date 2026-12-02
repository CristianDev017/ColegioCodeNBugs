package colegio.servlet;

import colegio.dto.PeticionEstudiante;
import colegio.exception.ConflictoException;
import colegio.exception.DatosInvalidosException;
import colegio.exception.NoEncontradoException;
import colegio.services.EstudianteService;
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

@WebServlet("/api/estudiantes/*")
public class EstudianteServlet extends HttpServlet {

    private final EstudianteService service = new EstudianteService();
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
                    throw new DatosInvalidosException("Pagina o tamaño invalido");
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

            int idEstudiante = obtenerId(ruta);
            Json.escribir(response, 200, service.buscarPorId(idEstudiante));

        } catch (DatosInvalidosException e) {
            Json.error(response, 400, e.getMessage());
        } catch (NoEncontradoException e) {
            Json.error(response, 404, e.getMessage());
        } catch (SQLException e) {
            e.printStackTrace();
            Json.error(response, 500, "Error al consultar estudiantes");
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
            PeticionEstudiante datos = gson.fromJson(
                    request.getReader(), PeticionEstudiante.class
            );

            String carnet = service.crear(datos);

            Json.escribir(response, 201, Map.of(
                    "mensaje", "Estudiante registrado correctamente",
                    "carnet", carnet
            ));

        } catch (DatosInvalidosException | JsonParseException e) {
            Json.error(response, 400, e.getMessage());
        } catch (ConflictoException e) {
            Json.error(response, 409, e.getMessage());
        } catch (SQLException e) {
            e.printStackTrace();
            Json.error(response, 500, "Error al registrar el estudiante");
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
                throw new DatosInvalidosException("Indica el estudiante");
            }

            if (ruta.endsWith("/estado")) {

                int idEstudiante = obtenerId(ruta.substring(0, ruta.length() - 7));

                EstadoEstudiante datos = gson.fromJson(
                        request.getReader(), EstadoEstudiante.class
                );

                if (datos == null || datos.estado == null) {
                    throw new DatosInvalidosException("Indica el estado del estudiante");
                }

                service.cambiarEstado(idEstudiante, datos.estado);

                Json.escribir(response, 200, Map.of(
                        "mensaje", "Estado actualizado correctamente"
                ));
                return;
            }

            int idEstudiante = obtenerId(ruta);

            PeticionEstudiante datos = gson.fromJson(
                    request.getReader(), PeticionEstudiante.class
            );

            service.editar(idEstudiante, datos);

            Json.escribir(response, 200, Map.of(
                    "mensaje", "Estudiante actualizado correctamente"
            ));

        } catch (DatosInvalidosException | JsonParseException e) {
            Json.error(response, 400, e.getMessage());
        } catch (NoEncontradoException e) {
            Json.error(response, 404, e.getMessage());
        } catch (ConflictoException e) {
            Json.error(response, 409, e.getMessage());
        } catch (SQLException e) {
            e.printStackTrace();
            Json.error(response, 500, "Error al actualizar el estudiante");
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
            throw new DatosInvalidosException("ID de estudiante invalido");
        }

        String numero = ruta.substring(1);

        if (numero.isEmpty() || numero.contains("/")) {
            throw new DatosInvalidosException("ID de estudiante invalido");
        }

        try {
            int id = Integer.parseInt(numero);

            if (id <= 0) {
                throw new DatosInvalidosException("ID de estudiante invalido");
            }

            return id;

        } catch (NumberFormatException e) {
            throw new DatosInvalidosException("ID de estudiante invalido");
        }
    }

    private boolean verificarPermiso(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        String rol = (String) request.getAttribute("rol");

        if (!Permisos.tienePermiso(rol, "SECRETARIA", "SUPER_ADMIN")) {
            Json.error(response, 403, "No tienes permiso para administrar estudiantes");
            return false;
        }

        return true;
    }

    private static class EstadoEstudiante {
        String estado;
    }
}