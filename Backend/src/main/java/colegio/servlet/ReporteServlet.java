package colegio.servlet;

import colegio.exception.DatosInvalidosException;
import colegio.exception.NoEncontradoException;
import colegio.services.Permisos;
import colegio.services.ReporteService;
import colegio.util.Json;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;

@WebServlet("/api/reportes/*")
public class ReporteServlet extends HttpServlet {

    private final ReporteService service = new ReporteService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        String ruta = request.getPathInfo();

        if (ruta == null) {
            Json.error(response, 404, "Ruta no encontrada");
            return;
        }

        try {
            if (ruta.equals("/ingresos/pdf")) {
                if (permitir(request, response, "SUPER_ADMIN")) {
                    pdfIngresos(request, response);
                }
                return;
            }

            if (ruta.equals("/ingresos")) {
                if (permitir(request, response, "SUPER_ADMIN")) {
                    ingresos(request, response);
                }
                return;
            }

            if (ruta.equals("/pagos/filtros")) {
                if (permitir(request, response, "ADMIN", "SUPER_ADMIN")) {
                    Json.escribir(response, 200, Map.of(
                            "estudiantes", service.listarEstudiantesConPagos()
                    ));
                }
                return;
            }

            if (ruta.equals("/pagos/pdf")) {
                if (permitir(request, response, "ADMIN", "SUPER_ADMIN")) {
                    pdfPagos(request, response);
                }
                return;
            }

            if (ruta.equals("/pagos")) {
                if (permitir(request, response, "ADMIN", "SUPER_ADMIN")) {
                    pagos(request, response);
                }
                return;
            }

            if (ruta.equals("/solventes/filtros")) {
                if (permitir(request, response, "SECRETARIA", "ADMIN", "SUPER_ADMIN")) {
                    Json.escribir(response, 200, Map.of(
                            "grados", service.listarGrados(),
                            "secciones", service.listarSecciones()
                    ));
                }
                return;
            }

            if (ruta.equals("/solventes/pdf")) {
                if (permitir(request, response, "SECRETARIA", "ADMIN", "SUPER_ADMIN")) {
                    pdfSolventes(request, response);
                }
                return;
            }

            if (ruta.equals("/solventes")) {
                if (permitir(request, response, "SECRETARIA", "ADMIN", "SUPER_ADMIN")) {
                    solventes(request, response);
                }
                return;
            }

            Json.error(response, 404, "Ruta no encontrada");

        } catch (DatosInvalidosException e) {
            Json.error(response, 400, e.getMessage());
        } catch (NoEncontradoException e) {
            Json.error(response, 404, e.getMessage());
        } catch (SQLException e) {
            e.printStackTrace();
            Json.error(response, 500, "Error al consultar el reporte");
        }
    }

    private void ingresos(HttpServletRequest request, HttpServletResponse response)
            throws IOException, SQLException, DatosInvalidosException {

        String desde = request.getParameter("desde");
        String hasta = request.getParameter("hasta");
        String concepto = request.getParameter("concepto");
        int pagina = leerParametro(request, "pagina", 1);
        int tamano = leerParametro(request, "tamano", 10);

        if (pagina < 1 || tamano < 1 || tamano > 50) {
            throw new DatosInvalidosException("Pagina o tamaño invalido");
        }

        int total = service.contarIngresos(desde, hasta, concepto);

        Json.escribir(response, 200, Map.of(
                "datos", service.listarIngresos(desde, hasta, concepto, pagina, tamano),
                "total", total,
                "pagina", pagina,
                "tamano", tamano,
                "resumen", service.resumenIngresos(desde, hasta, concepto)
        ));
    }

    private void pdfIngresos(HttpServletRequest request, HttpServletResponse response)
            throws IOException, SQLException, DatosInvalidosException {

        String desde = request.getParameter("desde");
        String hasta = request.getParameter("hasta");
        String concepto = request.getParameter("concepto");

        byte[] pdf;

        try {
            pdf = service.pdfIngresos(desde, hasta, concepto);
        } catch (IOException e) {
            e.printStackTrace();
            Json.error(response, 500, "Error al generar el PDF");
            return;
        }

        enviarPdf(response, pdf, "ingresos.pdf");
    }

    private void pagos(HttpServletRequest request, HttpServletResponse response)
            throws IOException, SQLException, DatosInvalidosException,
            NoEncontradoException {

        int idEstudiante = leerParametro(request, "idEstudiante", 0);
        String desde = request.getParameter("desde");
        String hasta = request.getParameter("hasta");
        String concepto = request.getParameter("concepto");
        int pagina = leerParametro(request, "pagina", 1);
        int tamano = leerParametro(request, "tamano", 10);

        if (pagina < 1 || tamano < 1 || tamano > 50) {
            throw new DatosInvalidosException("Pagina o tamaño invalido");
        }

        int total = service.contarPagos(idEstudiante, desde, hasta, concepto);

        Json.escribir(response, 200, Map.of(
                "datos", service.listarPagos(idEstudiante, desde, hasta, concepto,
                        pagina, tamano),
                "total", total,
                "pagina", pagina,
                "tamano", tamano,
                "resumen", service.resumenPagos(idEstudiante, desde, hasta, concepto)
        ));
    }

    private void pdfPagos(HttpServletRequest request, HttpServletResponse response)
            throws IOException, SQLException, DatosInvalidosException,
            NoEncontradoException {

        int idEstudiante = leerParametro(request, "idEstudiante", 0);
        String desde = request.getParameter("desde");
        String hasta = request.getParameter("hasta");
        String concepto = request.getParameter("concepto");

        byte[] pdf;

        try {
            pdf = service.pdfPagos(idEstudiante, desde, hasta, concepto);
        } catch (IOException e) {
            e.printStackTrace();
            Json.error(response, 500, "Error al generar el PDF");
            return;
        }

        enviarPdf(response, pdf, "historial_pagos.pdf");
    }

    private void solventes(HttpServletRequest request, HttpServletResponse response)
            throws IOException, SQLException, DatosInvalidosException {

        int idGrado = leerParametro(request, "idGrado", 0);
        int idSeccion = leerParametro(request, "idSeccion", 0);
        int pagina = leerParametro(request, "pagina", 1);
        int tamano = leerParametro(request, "tamano", 10);

        if (pagina < 1 || tamano < 1 || tamano > 50) {
            throw new DatosInvalidosException("Pagina o tamaño invalido");
        }

        int total = service.contarSolventes(idGrado, idSeccion);

        Json.escribir(response, 200, Map.of(
                "datos", service.listarSolventes(idGrado, idSeccion, pagina, tamano),
                "total", total,
                "pagina", pagina,
                "tamano", tamano
        ));
    }

    private void pdfSolventes(HttpServletRequest request, HttpServletResponse response)
            throws IOException, SQLException, DatosInvalidosException {

        int idGrado = leerParametro(request, "idGrado", 0);
        int idSeccion = leerParametro(request, "idSeccion", 0);

        byte[] pdf;

        try {
            pdf = service.pdfSolventes(idGrado, idSeccion);
        } catch (IOException e) {
            e.printStackTrace();
            Json.error(response, 500, "Error al generar el PDF");
            return;
        }

        enviarPdf(response, pdf, "solventes_morosos.pdf");
    }

    private void enviarPdf(HttpServletResponse response, byte[] pdf, String nombre)
            throws IOException {

        response.setStatus(200);
        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=\"" + nombre + "\"");
        response.setContentLength(pdf.length);
        response.getOutputStream().write(pdf);
    }

    private int leerParametro(HttpServletRequest request, String nombre, int defecto)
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

    private boolean permitir(HttpServletRequest request, HttpServletResponse response,
                             String... roles) throws IOException {

        String rol = (String) request.getAttribute("rol");

        if (!Permisos.tienePermiso(rol, roles)) {
            Json.error(response, 403, "No tienes permiso para ver este reporte");
            return false;
        }

        return true;
    }
}