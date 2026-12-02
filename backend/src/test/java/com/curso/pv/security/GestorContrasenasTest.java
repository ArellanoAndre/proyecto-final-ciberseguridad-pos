package com.curso.pv.security;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GestorContrasenasTest {
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(4);
    private final GestorContrasenas gestor = new GestorContrasenas(encoder);

    @Test
    void generaHashesConSalesDistintasYPermiteVerificarLaContrasena() {
        String password = "frase-de-prueba-local-848";
        String hash = gestor.codificar(password);

        assertThat(gestor.tieneHash(hash)).isTrue();
        assertThat(hash).isNotEqualTo(password).isNotEqualTo(gestor.codificar(password));
        assertThat(encoder.matches(password, hash)).isTrue();
    }

    @Test
    void rechazaContrasenasCortas() {
        assertThatThrownBy(() -> gestor.codificar("corta")).isInstanceOf(ResponseStatusException.class);
    }
}
