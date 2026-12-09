package colegio.servlet;

import colegio.exception.DatosInvalidosException;
import colegio.model.FilaRendimiento;
import colegio.services.Permisos;
import colegio.services.RendimientoService;
import colegio.util.Json;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

@WebServlet("/api/reportes/rendimiento/*")
public class RendimientoServlet extends HttpServlet {

    private final RendimientoService service = new RendimientoService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        String ruta = request.getPathInfo();

        String rol = (String) request.getAttribute("rol");

        if (!Permisos.tienePermiso(rol, "ADMIN", "SUPER_ADMIN")) {
            Json.error(response, 403, "No tienes permiso para ver este reporte");
            return;
        }

        try {
            if (ruta == null) {
                listar(request, response);
            } else if (ruta.equals("/filtros")) {
                Json.escribir(response, 200, service.filtros());
            } else if (ruta.equals("/pdf")) {
                pdf(request, response);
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

        List<FilaRendimiento> todas = service.listarTodos(
                leer(request, "idCiclo", 0), leer(request, "idGrado", 0),
                leer(request, "idSeccion", 0), leer(request, "idCurso", 0)
        );

        Json.escribir(response, 200, Map.of(
                "datos", service.pagina(todas, pagina, tamano),
                "total", todas.size(),
                "pagina", pagina,
                "tamano", tamano,
                "resumen", service.resumen(todas)
        ));
    }

    private void pdf(HttpServletRequest request, HttpServletResponse response)
            throws IOException, SQLException, DatosInvalidosException {

        byte[] archivo;

        try {
            archivo = service.pdf(
                    leer(request, "idCiclo", 0), leer(request, "idGrado", 0),
                    leer(request, "idSeccion", 0), leer(request, "idCurso", 0)
            );
        } catch (IOException e) {
            e.printStackTrace();
            Json.error(response, 500, "Error al generar el PDF");
            return;
        }

        response.setStatus(200);
        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition",
                "attachment; filename=\"rendimiento_academico.pdf\"");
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
