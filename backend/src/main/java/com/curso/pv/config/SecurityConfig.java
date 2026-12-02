package com.curso.pv.config;

import com.curso.pv.security.UsuariosDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;

@Configuration
@EnableWebSecurity
public class SecurityConfig {
    private static final String ADMIN = "ROL_ADMIN";
    private static final String VENDEDOR = "ROL_VENDEDOR";

    @Bean
    public SecurityFilterChain cadenaDeSeguridad(HttpSecurity http,
                                                 HttpSessionSecurityContextRepository contexto) throws Exception {
        return http
                .csrf(Customizer.withDefaults())
                .sessionManagement(sesion -> sesion.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))
                .securityContext(seguridad -> seguridad.securityContextRepository(contexto))
                .exceptionHandling(errores -> errores.authenticationEntryPoint(
                        new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.GET, "/api/salud", "/actuator/health", "/api/auth/csrf").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/auth/login").permitAll()
                        .requestMatchers("/api/auth/registro", "/api/usuarios/**", "/api/configuracion/**",
                                "/api/diagnostico", "/api/reportes/**", "/api/integraciones/**",
                                "/api/pagos/configuracion", "/api/pagos/tarjeta", "/api/ventas/inventario/**")
                            .hasAuthority(ADMIN)
                        .requestMatchers(HttpMethod.POST, "/api/ventas/{id}/anular").hasAuthority(ADMIN)
                        .requestMatchers(HttpMethod.POST, "/api/auth/logout").authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/auth/yo").authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/productos/**", "/api/categorias/**")
                            .hasAnyAuthority(ADMIN, VENDEDOR)
                        .requestMatchers("/api/productos/**", "/api/categorias/**").hasAuthority(ADMIN)
                        .requestMatchers(HttpMethod.DELETE, "/api/clientes/**").hasAuthority(ADMIN)
                        .requestMatchers("/api/clientes/**", "/api/ventas/**", "/api/pagos/**")
                            .hasAnyAuthority(ADMIN, VENDEDOR)
                        .anyRequest().denyAll())
                .httpBasic(basic -> basic.disable())
                .formLogin(form -> form.disable())
                .logout(logout -> logout.disable())
                .build();
    }

    @Bean
    public HttpSessionSecurityContextRepository contextoRepositorio() {
        return new HttpSessionSecurityContextRepository();
    }

    @Bean
    public DaoAuthenticationProvider proveedorDeAutenticacion(UsuariosDetailsService detailsService,
                                                               PasswordEncoder codificador) {
        DaoAuthenticationProvider proveedor = new DaoAuthenticationProvider(detailsService);
        proveedor.setPasswordEncoder(codificador);
        return proveedor;
    }

    @Bean
    public PasswordEncoder codificador() {
        return new BCryptPasswordEncoder(12);
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }
}
