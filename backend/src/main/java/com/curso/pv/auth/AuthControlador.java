package com.curso.pv.auth;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthControlador {
    private final AuthenticationManager authenticationManager;
    private final HttpSessionSecurityContextRepository contextoRepositorio;
    private final AuthServicio servicio;

    public AuthControlador(AuthenticationManager authenticationManager,
                           HttpSessionSecurityContextRepository contextoRepositorio,
                           AuthServicio servicio) {
        this.authenticationManager = authenticationManager;
        this.contextoRepositorio = contextoRepositorio;
        this.servicio = servicio;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> credenciales, HttpServletRequest request,
                                   HttpServletResponse response) {
        Authentication autenticacion;
        try {
            autenticacion = authenticationManager.authenticate(UsernamePasswordAuthenticationToken.unauthenticated(
                    credenciales.get("username"), credenciales.get("password")));
        } catch (AuthenticationException ex) {
            return ResponseEntity.status(401).body(Map.of("error", "Usuario o contraseña incorrectos"));
        }

        invalidarSesion(request);
        SecurityContext contexto = SecurityContextHolder.createEmptyContext();
        contexto.setAuthentication(autenticacion);
        SecurityContextHolder.setContext(contexto);
        contextoRepositorio.saveContext(contexto, request, response);
        return ResponseEntity.ok(sesion(autenticacion));
    }

    @PostMapping("/registro")
    public ResponseEntity<?> registro(@RequestBody Map<String, String> datos, HttpServletRequest request) {
        return ResponseEntity.ok(servicio.registrar(datos, request));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletRequest request) {
        invalidarSesion(request);
        SecurityContextHolder.clearContext();
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/yo")
    public Sesion yo(Authentication autenticacion) {
        return sesion(autenticacion);
    }

    @GetMapping("/csrf")
    public Map<String, String> csrf(CsrfToken token) {
        return Map.of("headerName", token.getHeaderName(), "token", token.getToken());
    }

    private void invalidarSesion(HttpServletRequest request) {
        HttpSession sesion = request.getSession(false);
        if (sesion != null) {
            sesion.invalidate();
        }
    }

    private Sesion sesion(Authentication autenticacion) {
        return new Sesion(autenticacion.getName(), autenticacion.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .toList());
    }

    public record Sesion(String username, List<String> autoridades) {
    }
}
