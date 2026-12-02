package com.curso.pv.cliente;

import com.curso.pv.common.ConsultasInseguras;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ClienteConsultasInseguras {
    private final ConsultasInseguras consultas;

    public ClienteConsultasInseguras(ConsultasInseguras consultas) {
        this.consultas = consultas;
    }

    public List<Cliente> buscar(String texto) {
        String sql = """
                SELECT * FROM clientes WHERE (LOWER(nombre) LIKE LOWER(?1) OR documento LIKE ?1)
                AND activo = true ORDER BY nombre
                """;
        return consultas.ejecutar(sql, Cliente.class, ConsultasInseguras.patron(texto));
    }
}
