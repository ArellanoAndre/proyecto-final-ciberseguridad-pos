package com.curso.pv.security;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;

@Component
public class GestorContrasenas {
    private static final Pattern BCRYPT = Pattern.compile("\\$2[aby]\\$\\d{2}\\$[./A-Za-z0-9]{53}");

    private final PasswordEncoder codificador;

    public GestorContrasenas(PasswordEncoder codificador) {
        this.codificador = codificador;
    }

    public String codificar(String password) {
        if (password == null || password.isBlank() || password.length() < 12
                || password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La contraseña debe tener al menos 12 caracteres y como máximo 72 bytes");
        }
        return codificador.encode(password);
    }

    public boolean tieneHash(String password) {
        return password != null && BCRYPT.matcher(password).matches();
    }
}
