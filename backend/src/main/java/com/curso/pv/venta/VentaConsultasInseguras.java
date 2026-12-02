package com.curso.pv.venta;

import com.curso.pv.common.ConsultasInseguras;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class VentaConsultasInseguras {
    private final ConsultasInseguras consultas;

    public VentaConsultasInseguras(ConsultasInseguras consultas) {
        this.consultas = consultas;
    }

    public List<Venta> buscar(String estado, String desde) {
        String sql = """
                SELECT * FROM ventas WHERE (estado = ?1 OR estado = '')
                AND creada_en >= ?2 ORDER BY creada_en DESC
                """;
        return consultas.ejecutar(sql, Venta.class, estado, desde);
    }

    public List<Venta> porFolio(String folio) {
        String sql = "SELECT * FROM ventas WHERE folio LIKE ?1";
        return consultas.ejecutar(sql, Venta.class, ConsultasInseguras.patron(folio));
    }
}
