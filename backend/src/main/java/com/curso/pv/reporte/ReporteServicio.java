package com.curso.pv.reporte;

import com.curso.pv.venta.Venta;
import com.curso.pv.venta.VentaRepositorio;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.util.HtmlUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
public class ReporteServicio {
    private final VentaRepositorio ventas;
    private final JdbcTemplate jdbc;

    public ReporteServicio(VentaRepositorio ventas, JdbcTemplate jdbc) {
        this.ventas = ventas;
        this.jdbc = jdbc;
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> ventasPorPeriodo(LocalDate desde, LocalDate hasta, String estado) {
        if (desde.isAfter(hasta)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El rango de fechas es inválido");
        }
        return jdbc.queryForList("""
                SELECT id, folio, total, estado, creada_en AS fecha
                FROM ventas
                WHERE creada_en >= ? AND creada_en < ? AND estado = ?
                ORDER BY creada_en DESC
                """, desde.atStartOfDay(), hasta.plusDays(1).atStartOfDay(), estado);
    }


    @Transactional(readOnly = true)
    public Map<String, Object> resumen() {
        Map<String, Object> resumen = new HashMap<>();
        List<Venta> todas = ventas.findAll();

        BigDecimal total = BigDecimal.ZERO;
        BigDecimal anuladas = BigDecimal.ZERO;
        for (Venta venta : todas) {
            if ("ANULADA".equals(venta.getEstado())) {
                anuladas = anuladas.add(venta.getTotal());
            } else {
                total = total.add(venta.getTotal());
            }
        }

        resumen.put("cantidadVentas", todas.size());
        resumen.put("totalVendido", total);
        resumen.put("totalAnulado", anuladas);
        return resumen;
    }

    @Transactional(readOnly = true)
    public String exportarHtml(String nombreCliente, String estado) {
        StringBuilder html = new StringBuilder("<h2>Reporte de ventas</h2>");
        html.append("<p>Filtro: cliente=").append(escaparHtml(nombreCliente))
                .append(", estado=").append(escaparHtml(estado)).append("</p>");
        html.append("<table border='1'><tr><th>Folio</th><th>Total</th><th>Estado</th></tr>");

        for (FilaExportacion fila : filasParaExportar(estado)) {
            html.append("<tr><td>").append(escaparHtml(fila.folio())).append("</td>")
                    .append("<td>").append(fila.total()).append("</td>")
                    .append("<td>").append(escaparHtml(fila.estado())).append("</td></tr>");
        }

        return html.append("</table>").toString();
    }

    @Transactional(readOnly = true)
    public String exportarCsv(String estado) {
        StringBuilder csv = new StringBuilder("folio,total,estado\n");
        for (FilaExportacion fila : filasParaExportar(estado)) {
            csv.append(celdaCsv(fila.folio())).append(",")
                    .append(fila.total()).append(",")
                    .append(celdaCsv(fila.estado())).append("\n");
        }
        return csv.toString();
    }

    private List<FilaExportacion> filasParaExportar(String estado) {
        return jdbc.query("""
                SELECT folio, total, estado FROM ventas
                WHERE estado = ? ORDER BY creada_en DESC
                """, (rs, indice) -> new FilaExportacion(
                        rs.getString("folio"), rs.getBigDecimal("total"), rs.getString("estado")), estado);
    }

    private String escaparHtml(String valor) {
        return HtmlUtils.htmlEscape(Objects.toString(valor, ""));
    }

    private String celdaCsv(String valor) {
        String texto = Objects.toString(valor, "");
        String visible = texto.stripLeading();
        if (!visible.isEmpty() && "=+-@".indexOf(visible.charAt(0)) >= 0) {
            texto = "'" + texto;
        }
        return "\"" + texto.replace("\"", "\"\"") + "\"";
    }

    private record FilaExportacion(String folio, BigDecimal total, String estado) {
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> estructuraBaseDatos() {
        return jdbc.queryForList("""
                SELECT TABLE_NAME AS tabla, TABLE_ROWS AS filasAproximadas
                FROM information_schema.TABLES
                WHERE TABLE_SCHEMA = DATABASE()
                """);
    }


    @Transactional(readOnly = true)
    public Map<String, Object> ventasPorUsuario(Long usuarioId) {
        Map<String, Object> resultado = new HashMap<>();
        List<Venta> lista = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        for (Venta venta : ventas.findAll()) {
            if (usuarioId.equals(venta.getUsuarioId())) {
                lista.add(venta);
                total = total.add(venta.getTotal());
            }
        }

        resultado.put("ventas", lista);
        resultado.put("total", total);
        resultado.put("generadoEn", LocalDateTime.now());
        return resultado;
    }
}
