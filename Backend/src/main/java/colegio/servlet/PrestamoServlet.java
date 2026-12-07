package colegio.servlet;

import colegio.dto.PeticionConfiguracion;
import colegio.dto.PeticionPrestamo;
import colegio.exception.ConflictoException;
import colegio.exception.DatosInvalidosException;
import colegio.exception.NoEncontradoException;
import colegio.model.Devolucion;
import colegio.services.Permisos;
import colegio.services.PrestamoService;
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

@WebServlet("/api/prestamos/*")
public class PrestamoServlet extends HttpServlet {

    private final PrestamoService service = new PrestamoService();
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        if (!verificarPermiso(request, response)) {
            return;
        }

        String ruta = request.getPathInfo();

        boolean libros = ruta != null && ruta.equals("/libros");
        boolean prestatarios = ruta != null && ruta.equals("/prestatarios");
        boolean multas = ruta != null && ruta.equals("/multas");
        boolean configuracion = ruta != null && ruta.equals("/configuracion");

        if (ruta != null && !ruta.equals("/") && !libros && !prestatarios && !multas
                && !configuracion) {
            Json.error(response, 404, "Ruta no encontrada");
            return;
        }

        try {
            if (libros) {
                Json.escribir(response, 200, service.listarLibrosDisponibles());
                return;
            }

            if (configuracion) {
                Json.escribir(response, 200, service.obtenerConfiguracion());
                return;
            }

            if (multas) {
                Json.escribir(response, 200, service.listarMultasPendientes());
                return;
            }

            if (prestatarios) {
                Json.escribir(response, 200, service.listarPrestatarios());
                return;
            }

            int pagina = leerParametro(request, "pagina", 1);
            int tamano = leerParametro(request, "tamano", 10);
            String buscar = request.getParameter("buscar");
            String estado = request.getParameter("estado");

            if (pagina < 1 || tamano < 1 || tamano > 50) {
                throw new DatosInvalidosException("Pagina o tamaño invalido");
            }

            int total = service.contar(buscar, estado);

            Json.escribir(response, 200, Map.of(
                    "datos", service.listar(buscar, estado, pagina, tamano),
                    "total", total,
                    "pagina", pagina,
                    "tamano", tamano
            ));

        } catch (DatosInvalidosException e) {
            Json.error(response, 400, e.getMessage());
        } catch (NoEncontradoException e) {
            Json.error(response, 404, e.getMessage());
        } catch (SQLException e) {
            e.printStackTrace();
            Json.error(response, 500, "Error al consultar los prestamos");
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

            PeticionPrestamo datos = gson.fromJson(
                    request.getReader(), PeticionPrestamo.class
            );

            service.crear(datos, idUsuario);

            Json.escribir(response, 201, Map.of(
                    "mensaje", "Prestamo registrado correctamente"
            ));

        } catch (DatosInvalidosException | JsonParseException e) {
            Json.error(response, 400, e.getMessage());
        } catch (NoEncontradoException e) {
            Json.error(response, 404, e.getMessage());
        } catch (ConflictoException e) {
            Json.error(response, 409, e.getMessage());
        } catch (SQLException e) {
            e.printStackTrace();
            Json.error(response, 500, "Error al registrar el prestamo");
        }
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        if (!verificarPermiso(request, response)) {
            return;
        }

        String ruta = request.getPathInfo();

        if (ruta != null && ruta.equals("/configuracion")) {
            guardarConfiguracion(request, response);
            return;
        }

        if (ruta != null && ruta.matches("/multa/\\d+")) {
            pagarMulta(response, ruta);
            return;
        }

        if (ruta == null || !ruta.matches("/devolucion/\\d+")) {
            Json.error(response, 404, "Ruta no encontrada");
            return;
        }

        try {
            int idPrestamo = Integer.parseInt(ruta.substring(12));

            Devolucion devolucion = service.devolver(idPrestamo);

            String mensaje = "Devolucion registrada correctamente";

            if (devolucion.getDiasAtraso() > 0) {
                mensaje = "Devolucion registrada con " + devolucion.getDiasAtraso() +
                        " dias de atraso. Multa: Q" + devolucion.getMulta();
            }

            Json.escribir(response, 200, Map.of("mensaje", mensaje));

        } catch (DatosInvalidosException | NumberFormatException e) {
            Json.error(response, 400, e.getMessage());
        } catch (NoEncontradoException e) {
            Json.error(response, 404, e.getMessage());
        } catch (ConflictoException e) {
            Json.error(response, 409, e.getMessage());
        } catch (SQLException e) {
            e.printStackTrace();
            Json.error(response, 500, "Error al registrar la devolucion");
        }
    }

    private void guardarConfiguracion(HttpServletRequest request,
                                      HttpServletResponse response) throws IOException {

        try {
            PeticionConfiguracion datos = gson.fromJson(
                    request.getReader(), PeticionConfiguracion.class
            );

            service.guardarConfiguracion(datos);

            Json.escribir(response, 200, Map.of("mensaje", "Configuracion guardada correctamente"));

        } catch (DatosInvalidosException | JsonParseException e) {
            Json.error(response, 400, e.getMessage());
        } catch (SQLException e) {
            e.printStackTrace();
            Json.error(response, 500, "Error al guardar la configuracion");
        }
    }

    private void pagarMulta(HttpServletResponse response, String ruta)
            throws IOException {

        try {
            int idMulta = Integer.parseInt(ruta.substring(7));

            service.pagarMulta(idMulta);

            Json.escribir(response, 200, Map.of("mensaje", "Multa pagada correctamente"));

        } catch (DatosInvalidosException | NumberFormatException e) {
            Json.error(response, 400, e.getMessage());
        } catch (NoEncontradoException e) {
            Json.error(response, 404, e.getMessage());
        } catch (ConflictoException e) {
            Json.error(response, 409, e.getMessage());
        } catch (SQLException e) {
            e.printStackTrace();
            Json.error(response, 500, "Error al registrar el pago de la multa");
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
            Json.error(response, 403, "No tienes permiso para administrar los prestamos");
            return false;
        }

        return true;
    }
}