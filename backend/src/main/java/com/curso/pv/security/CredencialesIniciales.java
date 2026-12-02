package com.curso.pv.security;

import com.curso.pv.usuario.Usuario;
import com.curso.pv.usuario.UsuarioRepositorio;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
public class CredencialesIniciales implements ApplicationRunner {
    private final UsuarioRepositorio usuarios;
    private final GestorContrasenas contrasenas;
    private final JdbcTemplate jdbc;
    private final String admin;
    private final String passwordAdmin;

    public CredencialesIniciales(UsuarioRepositorio usuarios, GestorContrasenas contrasenas, JdbcTemplate jdbc,
                                 @Value("${POS_ADMIN_USERNAME:admin}") String admin,
                                 @Value("${POS_ADMIN_PASSWORD:}") String passwordAdmin) {
        this.usuarios = usuarios;
        this.contrasenas = contrasenas;
        this.jdbc = jdbc;
        this.admin = admin;
        this.passwordAdmin = passwordAdmin;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments argumentos) {
        boolean huboCredencialesHeredadas = false;
        for (Usuario usuario : usuarios.findAll()) {
            if (!contrasenas.tieneHash(usuario.getPassword())) {
                usuario.setPassword(contrasenas.codificar(UUID.randomUUID().toString()));
                usuario.setActivo(false);
                huboCredencialesHeredadas = true;
            }
        }
        if (huboCredencialesHeredadas) {
            jdbc.update("UPDATE auditoria SET detalles = NULL WHERE entidad = 'USUARIO'");
        }
        if (usuarios.existsByRolAndActivoTrue("ADMIN")) {
            return;
        }
        if (passwordAdmin.isBlank()) {
            throw new IllegalStateException("Configure POS_ADMIN_PASSWORD para activar el primer administrador");
        }
        Usuario cuenta = usuarios.findByUsername(admin).orElseGet(Usuario::new);
        if (cuenta.getId() != null && !"ADMIN".equals(cuenta.getRol())) {
            throw new IllegalStateException("POS_ADMIN_USERNAME debe identificar una cuenta administrativa");
        }
        cuenta.setUsername(admin);
        if (cuenta.getNombre() == null) {
            cuenta.setNombre("Administrador");
        }
        cuenta.setRol("ADMIN");
        cuenta.setPassword(contrasenas.codificar(passwordAdmin));
        cuenta.setActivo(true);
        usuarios.save(cuenta);
    }
}
