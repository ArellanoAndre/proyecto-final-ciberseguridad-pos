package com.curso.pv.common;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.TypeMismatchException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.ErrorResponseException;
import org.springframework.web.bind.ServletRequestBindingException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class ManejadorGlobalDeErrores {
    private static final Logger log = LoggerFactory.getLogger(ManejadorGlobalDeErrores.class);

    @ExceptionHandler(ErrorResponseException.class)
    public ResponseEntity<Map<String, String>> manejarRespuesta(ErrorResponseException excepcion) {
        return ResponseEntity.status(excepcion.getStatusCode())
                .body(Map.of("error", "No se pudo procesar la solicitud"));
    }

    @ExceptionHandler({TypeMismatchException.class, ServletRequestBindingException.class,
            HttpMessageNotReadableException.class})
    public ResponseEntity<Map<String, String>> manejarSolicitudInvalida(Exception excepcion) {
        return ResponseEntity.badRequest().body(Map.of("error", "Los datos enviados no son válidos"));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> manejar(Exception excepcion) {
        log.error("Error al procesar una solicitud: {}", excepcion.getClass().getSimpleName());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "Ocurrió un error interno"));
    }
}
