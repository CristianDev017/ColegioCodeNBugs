package colegio.util;

import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;

import java.io.IOException;
import java.io.InputStream;
import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ReportePdf {

    public static final String NOMBRE_COLEGIO = "Colegio Code n Bugs";

    // Cada plantilla se compila una sola vez
    private static final Map<String, JasperReport> compiladas = new ConcurrentHashMap<>();

    public static byte[] generar(String plantilla, Map<String, Object> parametros,
                                 Collection<?> datos) throws IOException {

        try {
            JasperReport reporte = compiladas.get(plantilla);

            if (reporte == null) {
                reporte = compilar(plantilla);
                compiladas.put(plantilla, reporte);
            }

            JasperPrint impresion = JasperFillManager.fillReport(
                    reporte, parametros, new JRBeanCollectionDataSource(datos)
            );

            return JasperExportManager.exportReportToPdf(impresion);

        } catch (JRException e) {
            throw new IOException("No se pudo generar el PDF " + plantilla, e);
        }
    }

    private static JasperReport compilar(String plantilla) throws JRException, IOException {

        try (InputStream entrada = ReportePdf.class.getResourceAsStream(
                "/reportes/" + plantilla + ".jrxml")) {

            if (entrada == null) {
                throw new IOException("No se encontro la plantilla " + plantilla);
            }

            return JasperCompileManager.compileReport(entrada);
        }
    }
}