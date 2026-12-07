package com.curso.pv.config;

import com.curso.pv.security.UsuariosDetailsService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.junit.jupiter.web.SpringJUnitWebConfig;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

import static org.mockito.Mockito.mock;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringJUnitWebConfig(SeguridadApiTest.ConfiguracionPrueba.class)
class SeguridadApiTest {
    @Autowired
    WebApplicationContext contexto;

    private MockMvc mvc;

    @BeforeEach
    void preparar() {
        mvc = MockMvcBuilders.webAppContextSetup(contexto).apply(springSecurity()).build();
    }

    @Test
    void listadoAnonimoRequiereSesion() throws Exception {
        mvc.perform(get("/api/productos")).andExpect(status().isUnauthorized());
    }

    @Test
    void vendedorLeeProductosPeroNoAdministraUsuarios() throws Exception {
        var vendedor = user("vendedor-prueba").authorities(new SimpleGrantedAuthority("ROL_VENDEDOR"));
        mvc.perform(get("/api/productos").with(vendedor)).andExpect(status().isOk());
        mvc.perform(get("/api/usuarios").with(vendedor)).andExpect(status().isForbidden());
    }

    @Test
    void administradorNecesitaCsrfParaUnaOperacionDeEscritura() throws Exception {
        var admin = user("admin-prueba").authorities(new SimpleGrantedAuthority("ROL_ADMIN"));
        mvc.perform(post("/api/usuarios").with(admin)).andExpect(status().isForbidden());
        mvc.perform(post("/api/usuarios").with(admin).with(csrf())).andExpect(status().isOk());
    }

    @Configuration
    @EnableWebMvc
    @Import({SecurityConfig.class, RutasDePrueba.class})
    static class ConfiguracionPrueba {
        @Bean
        UsuariosDetailsService usuariosDetailsService() {
            return mock(UsuariosDetailsService.class);
        }
    }

    @RestController
    static class RutasDePrueba {
        @GetMapping("/api/productos")
        String productos() {
            return "catálogo";
        }

        @GetMapping("/api/usuarios")
        String usuarios() {
            return "usuarios";
        }

        @PostMapping("/api/usuarios")
        String crearUsuario() {
            return "creado";
        }
    }
}
