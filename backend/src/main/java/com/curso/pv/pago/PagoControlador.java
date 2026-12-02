package com.curso.pv.pago;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/pagos")
public class PagoControlador {
    private final PagoServicio servicio;

    public PagoControlador(PagoServicio servicio) {
        this.servicio = servicio;
    }

    @PostMapping("/procesar")
    public Pago procesar(@RequestBody PagoServicio.SolicitudPago datos) {
        return servicio.procesar(datos);
    }

    @GetMapping
    public List<Pago> listar() {
        return servicio.listar();
    }

    @GetMapping("/venta/{ventaId}")
    public List<Pago> porVenta(@PathVariable Long ventaId) {
        return servicio.porVenta(ventaId);
    }
}
