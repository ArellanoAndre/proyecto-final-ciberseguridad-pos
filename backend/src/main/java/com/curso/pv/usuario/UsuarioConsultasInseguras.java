package com.curso.pv.usuario;

import com.curso.pv.common.ConsultasInseguras;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class UsuarioConsultasInseguras {
    private final ConsultasInseguras consultas;

    public UsuarioConsultasInseguras(ConsultasInseguras consultas) {
        this.consultas = consultas;
    }

    public Usuario porUsername(String username) {
        String sql = "SELECT * FROM usuarios WHERE username = ?1";
        return consultas.ejecutar(sql, Usuario.class, username).stream().findFirst().orElse(null);
    }

    public List<Usuario> buscar(String texto) {
        String sql = """
                SELECT * FROM usuarios WHERE LOWER(nombre) LIKE LOWER(?1) OR LOWER(username) LIKE LOWER(?1)
                ORDER BY nombre
                """;
        return consultas.ejecutar(sql, Usuario.class, ConsultasInseguras.patron(texto));
    }

    public List<Usuario> porRol(String rol) {
        String sql = "SELECT * FROM usuarios WHERE rol = ?1 AND activo = true ORDER BY nombre";
        return consultas.ejecutar(sql, Usuario.class, rol);
    }
}
