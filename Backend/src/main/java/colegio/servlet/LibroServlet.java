package colegio.servlet;

import colegio.dto.PeticionLibro;
import colegio.exception.ConflictoException;
import colegio.exception.DatosInvalidosException;
import colegio.exception.NoEncontradoException;
import colegio.services.LibroService;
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

@WebServlet("/api/libros/*")
public class LibroServlet extends HttpServlet {

    private final LibroService service = new LibroService();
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

        } catch (DatosInvalidosException e) {
            Json.error(response, 400, e.getMessage());
        } catch (SQLException e) {
            e.printStackTrace();
            Json.error(response, 500, "Error al consultar los libros");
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
            PeticionLibro datos = gson.fromJson(
                    request.getReader(), PeticionLibro.class
            );

            service.crear(datos);

            Json.escribir(response, 201, Map.of(
                    "mensaje", "Libro registrado correctamente"
            ));

        } catch (DatosInvalidosException | JsonParseException e) {
            Json.error(response, 400, e.getMessage());
        } catch (ConflictoException e) {
            Json.error(response, 409, e.getMessage());
        } catch (SQLException e) {
            e.printStackTrace();
            Json.error(response, 500, "Error al registrar el libro");
        }
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        if (!verificarPermiso(request, response)) {
            return;
        }

        String ruta = request.getPathInfo();

        boolean estado = ruta != null && ruta.matches("/estado/\\d+");

        if (ruta == null || (!ruta.matches("/\\d+") && !estado)) {
            Json.error(response, 404, "Ruta no encontrada");
            return;
        }

        try {
            if (estado) {
                int idLibro = Integer.parseInt(ruta.substring(8));

                EstadoLibro datos = gson.fromJson(
                        request.getReader(), EstadoLibro.class
                );

                if (datos == null) {
                    throw new DatosInvalidosException("Indica el estado del libro");
                }

                service.cambiarEstado(idLibro, datos.activo);

                Json.escribir(response, 200, Map.of(
                        "mensaje", "Estado actualizado correctamente"
                ));
                return;
            }

            int idLibro = Integer.parseInt(ruta.substring(1));

            PeticionLibro datos = gson.fromJson(
                    request.getReader(), PeticionLibro.class
            );

            service.editar(idLibro, datos);

            Json.escribir(response, 200, Map.of(
                    "mensaje", "Libro actualizado correctamente"
            ));

        } catch (DatosInvalidosException | JsonParseException | NumberFormatException e) {
            Json.error(response, 400, e.getMessage());
        } catch (NoEncontradoException e) {
            Json.error(response, 404, e.getMessage());
        } catch (ConflictoException e) {
            Json.error(response, 409, e.getMessage());
        } catch (SQLException e) {
            e.printStackTrace();
            Json.error(response, 500, "Error al actualizar el libro");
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

        if (!Permisos.tienePermiso(rol, "BIBLIOTECARIO", "SUPER_ADMIN")) {
            Json.error(response, 403, "No tienes permiso para administrar los libros");
            return false;
        }

        return true;
    }

    private static class EstadoLibro {
        Boolean activo;
    }
}