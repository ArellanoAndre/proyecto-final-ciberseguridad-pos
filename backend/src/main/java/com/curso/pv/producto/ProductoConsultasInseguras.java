package com.curso.pv.producto;

import com.curso.pv.common.ConsultasInseguras;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public class ProductoConsultasInseguras {
    private final ConsultasInseguras consultas;

    public ProductoConsultasInseguras(ConsultasInseguras consultas) {
        this.consultas = consultas;
    }

    public List<Producto> buscar(String texto) {
        String sql = """
                SELECT * FROM productos
                WHERE (LOWER(nombre) LIKE LOWER(?1) OR LOWER(sku) LIKE LOWER(?1))
                AND activo = true ORDER BY nombre
                """;
        return consultas.ejecutar(sql, Producto.class, ConsultasInseguras.patron(texto));
    }

    public List<Producto> buscarPorRango(BigDecimal minimo, BigDecimal maximo) {
        String sql = """
                SELECT * FROM productos WHERE precio >= ?1 AND precio <= ?2
                AND activo = true ORDER BY precio DESC
                """;
        return consultas.ejecutar(sql, Producto.class, minimo, maximo);
    }

    public Producto porSku(String sku) {
        String sql = "SELECT * FROM productos WHERE LOWER(sku) = LOWER(?1)";
        return consultas.ejecutar(sql, Producto.class, sku).stream().findFirst().orElse(null);
    }
}
