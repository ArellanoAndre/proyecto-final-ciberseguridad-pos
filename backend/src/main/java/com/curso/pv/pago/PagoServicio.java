package com.curso.pv.pago;

import com.curso.pv.log.ServicioAuditoria;
import com.curso.pv.security.UsuarioActual;
import com.curso.pv.venta.Venta;
import com.curso.pv.venta.VentaRepositorio;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
public class PagoServicio {
    private static final Set<String> METODOS = Set.of("EFECTIVO", "TARJETA", "TRANSFERENCIA");

    private final PagoRepositorio pagos;
    private final VentaRepositorio ventas;
    private final ServicioAuditoria auditoria;
    private final UsuarioActual usuarioActual;

    public PagoServicio(PagoRepositorio pagos, VentaRepositorio ventas,
                        ServicioAuditoria auditoria, UsuarioActual usuarioActual) {
        this.pagos = pagos;
        this.ventas = ventas;
        this.auditoria = auditoria;
        this.usuarioActual = usuarioActual;
    }

    @Transactional
    public Pago procesar(SolicitudPago datos) {
        if (datos.ventaId() == null || datos.metodo() == null || !METODOS.contains(datos.metodo())
                || datos.monto() == null || datos.monto().signum() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        Venta venta = verificarAccesoAVenta(datos.ventaId());
        if ("ANULADA".equals(venta.getEstado()) || datos.monto().compareTo(venta.getTotal()) > 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }

        Pago pago = new Pago();
        pago.setVentaId(venta.getId());
        pago.setMetodo(datos.metodo());
        pago.setMonto(datos.monto());
        pago.setEstado("APROBADO");
        pago.setReferencia("SIM-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT));
        Pago guardado = pagos.save(pago);

        auditoria.registrar(usuarioActual.id(), usuarioActual.username(), "PAGO", "VENTA",
                venta.getId(), Map.of("referencia", guardado.getReferencia(), "metodo", guardado.getMetodo()));
        return guardado;
    }

    @Transactional(readOnly = true)
    public List<Pago> listar() {
        return usuarioActual.esAdmin() ? pagos.findAll() : pagos.findByUsuarioId(usuarioActual.id());
    }

    @Transactional(readOnly = true)
    public List<Pago> porVenta(Long ventaId) {
        verificarAccesoAVenta(ventaId);
        return pagos.findByVentaId(ventaId);
    }

    private Venta verificarAccesoAVenta(Long ventaId) {
        Venta venta = ventas.findById(ventaId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        Long usuarioId = usuarioActual.id();
        if (!usuarioActual.esAdmin() && (usuarioId == null || !usuarioId.equals(venta.getUsuarioId()))) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return venta;
    }

    public record SolicitudPago(Long ventaId, String metodo, BigDecimal monto) {
    }
}
