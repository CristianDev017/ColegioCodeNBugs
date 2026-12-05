package colegio.servlet;

import colegio.exception.DatosInvalidosException;
import colegio.exception.NoEncontradoException;
import colegio.services.CursoDocenteService;
import colegio.services.Permisos;
import colegio.util.Json;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;

@WebServlet("/api/mis-cursos/*")
public class MisCursosServlet extends HttpServlet {

    private final CursoDocenteService service = new CursoDocenteService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        if (!verificarPermiso(request, response)) {
            return;
        }

        try {
            int idUsuario = (Integer) request.getAttribute("usuarioId");
            String ruta = request.getPathInfo();

            if (ruta == null || ruta.equals("/")) {
                int pagina = leerParametro(request, "pagina", 1);
                int tamano = leerParametro(request, "tamano", 10);

                if (pagina < 1 || tamano < 1 || tamano > 50) {
                    throw new DatosInvalidosException("Pagina o tamaño invalido");
                }

                int total = service.contar(idUsuario);

                Json.escribir(response, 200, Map.of(
                        "datos", service.listar(idUsuario, pagina, tamano),
                        "total", total,
                        "pagina", pagina,
                        "tamano", tamano
                ));
                return;
            }

            if (ruta.equals("/alumnos")) {
                int idAsignacion = leerParametro(request, "idAsignacion", 0);
                int pagina = leerParametro(request, "pagina", 1);
                int tamano = leerParametro(request, "tamano", 10);
                String buscar = request.getParameter("buscar");

                if (pagina < 1 || tamano < 1 || tamano > 50) {
                    throw new DatosInvalidosException("Pagina o tamaño invalido");
                }

                int total = service.contarAlumnos(idAsignacion, idUsuario, buscar);

                Json.escribir(response, 200, Map.of(
                        "datos", service.listarAlumnos(idAsignacion, idUsuario, buscar, pagina, tamano),
                        "total", total,
                        "pagina", pagina,
                        "tamano", tamano
                ));
                return;
            }

            if (!ruta.matches("/\\d+")) {
                Json.error(response, 404, "Ruta no encontrada");
                return;
            }

            int idAsignacion = Integer.parseInt(ruta.substring(1));
            Json.escribir(response, 200, service.buscarCurso(idAsignacion, idUsuario));

        } catch (DatosInvalidosException e) {
            Json.error(response, 400, e.getMessage());
        } catch (NoEncontradoException e) {
            Json.error(response, 404, e.getMessage());
        } catch (NumberFormatException e) {
            Json.error(response, 400, "ID de asignacion invalido");
        } catch (SQLException e) {
            e.printStackTrace();
            Json.error(response, 500, "Error al consultar los cursos");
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
            Json.error(response, 403, "No tienes permiso para consultar cursos");
            return false;
        }

        return true;
    }
}