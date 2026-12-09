package colegio.servlet;

import colegio.exception.DatosInvalidosException;
import colegio.services.MoraService;
import colegio.services.Permisos;
import colegio.util.Json;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;

@WebServlet("/api/reportes/mora/*")
public class MoraServlet extends HttpServlet {

    private final MoraService service = new MoraService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        String ruta = request.getPathInfo();
        String rol = (String) request.getAttribute("rol");

        if (!Permisos.tienePermiso(rol, "BIBLIOTECARIO", "ADMIN", "SUPER_ADMIN")) {
            Json.error(response, 403, "No tienes permiso para ver este reporte");
            return;
        }

        try {
            if (ruta == null) {
                listar(request, response);
            } else if (ruta.equals("/pdf")) {
                pdf(response);
            } else {
                Json.error(response, 404, "Ruta no encontrada");
            }
        } catch (DatosInvalidosException e) {
            Json.error(response, 400, e.getMessage());
        } catch (SQLException e) {
            e.printStackTrace();
            Json.error(response, 500, "Error al consultar el reporte");
        }
    }

    private void listar(HttpServletRequest request, HttpServletResponse response)
            throws IOException, SQLException, DatosInvalidosException {

        int pagina = leer(request, "pagina", 1);
        int tamano = leer(request, "tamano", 10);

        if (pagina < 1 || tamano < 1 || tamano > 50) {
            throw new DatosInvalidosException("Pagina o tamaño invalido");
        }

        Json.escribir(response, 200, Map.of(
                "datos", service.listar(pagina, tamano),
                "total", service.contar(),
                "pagina", pagina,
                "tamano", tamano,
                "totalRecargos", service.totalRecargos()
        ));
    }

    private void pdf(HttpServletResponse response) throws IOException, SQLException {

        byte[] archivo;

        try {
            archivo = service.pdf();
        } catch (IOException e) {
            e.printStackTrace();
            Json.error(response, 500, "Error al generar el PDF");
            return;
        }

        response.setStatus(200);
        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition",
                "attachment; filename=\"prestamos_en_mora.pdf\"");
        response.setContentLength(archivo.length);
        response.getOutputStream().write(archivo);
    }

    private int leer(HttpServletRequest request, String nombre, int defecto)
            throws DatosInvalidosException {

        String valor = request.getParameter(nombre);

        if (valor == null || valor.isBlank()) {
            return defecto;
        }

        try {
            return Integer.parseInt(valor.trim());
        } catch (NumberFormatException e) {
            throw new DatosInvalidosException("El parametro " + nombre + " es invalido");
        }
    }
}
