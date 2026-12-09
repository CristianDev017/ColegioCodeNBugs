package colegio.services;

import colegio.dao.MoraDAO;
import colegio.exception.DatosInvalidosException;
import colegio.model.Prestamo;
import colegio.util.ReportePdf;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MoraService {

    private final MoraDAO dao = new MoraDAO();

    public List<Prestamo> listar(int pagina, int tamano)
            throws SQLException, DatosInvalidosException {

        if (pagina < 1 || tamano < 1) {
            throw new DatosInvalidosException("Pagina o tamaño invalido");
        }

        return dao.listar(pagina, tamano);
    }

    public int contar() throws SQLException {
        return dao.contar();
    }

    public BigDecimal totalRecargos() throws SQLException {
        return dao.sumarRecargos();
    }

    public byte[] pdf() throws SQLException, IOException {

        List<Prestamo> filas = dao.listar(1, Integer.MAX_VALUE);

        Map<String, Object> parametros = new HashMap<>();
        parametros.put("COLEGIO", ReportePdf.NOMBRE_COLEGIO);
        parametros.put("TITULO", "Reporte de prestamos en mora");
        parametros.put("FILTROS", "Libros activos con fecha de devolucion vencida");
        parametros.put("GENERADO", LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
        parametros.put("TOTAL_RECARGOS", dao.sumarRecargos());
        parametros.put("TOTAL_PRESTAMOS", filas.size());

        return ReportePdf.generar("reporte_prestamos_mora", parametros, filas);
    }
}
