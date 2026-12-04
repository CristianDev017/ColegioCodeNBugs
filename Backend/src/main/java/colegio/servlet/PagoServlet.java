package colegio.servlet;

import colegio.dto.PeticionPago;
import colegio.exception.ConflictoException;
import colegio.exception.DatosInvalidosException;
import colegio.exception.NoEncontradoException;
import colegio.services.PagoService;
import colegio.services.Permisos;
import colegio.util.Json;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.Map;

@WebServlet("/api/pagos/*")
public class PagoServlet extends HttpServlet {

    private final PagoService service = new PagoService();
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

            if (ruta.equals("/inscripciones")) {
                Json.escribir(response, 200, service.listarInscripcionesPagables());
                return;
            }

            if (ruta.equals("/actividades")) {
                Json.escribir(response, 200, service.listarActividadesActivas());
                return;
            }

            Json.error(response, 404, "Ruta no encontrada");

        } catch (DatosInvalidosException e) {
            Json.error(response, 400, e.getMessage());
        } catch (SQLException e) {
            e.printStackTrace();
            Json.error(response, 500, "Error al consultar los pagos");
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
            PeticionPago datos = gson.fromJson(
                    request.getReader(), PeticionPago.class
            );

            int idUsuario = (Integer) request.getAttribute("usuarioId");

            BigDecimal monto = service.registrar(datos, idUsuario);

            Json.escribir(response, 201, Map.of(
                    "mensaje", "Pago registrado correctamente",
                    "monto", monto
            ));

        } catch (DatosInvalidosException | JsonParseException e) {
            Json.error(response, 400, e.getMessage());
        } catch (NoEncontradoException e) {
            Json.error(response, 404, e.getMessage());
        } catch (ConflictoException e) {
            Json.error(response, 409, e.getMessage());
        } catch (SQLException e) {
            e.printStackTrace();
            Json.error(response, 500, "Error al registrar el pago");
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

        // Los pagos solo se registran, no hay PUT ni DELETE
        if (!Permisos.tienePermiso(rol, "SECRETARIA", "SUPER_ADMIN")) {
            Json.error(response, 403, "No tienes permiso para administrar pagos");
            return false;
        }

        return true;
    }
}