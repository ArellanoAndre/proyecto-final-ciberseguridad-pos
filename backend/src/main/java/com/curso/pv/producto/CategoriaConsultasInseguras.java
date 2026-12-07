package com.curso.pv.producto;

import com.curso.pv.common.ConsultasInseguras;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class CategoriaConsultasInseguras {
    private final ConsultasInseguras consultas;

    public CategoriaConsultasInseguras(ConsultasInseguras consultas) {
        this.consultas = consultas;
    }

    public List<Categoria> buscar(String texto) {
        String sql = "SELECT * FROM categorias WHERE LOWER(nombre) LIKE LOWER(?1) ORDER BY nombre";
        return consultas.ejecutar(sql, Categoria.class, ConsultasInseguras.patron(texto));
    }
}
