package com.curso.pv.pago;

import com.curso.pv.common.ConsultasInseguras;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class PagoConsultasInseguras {
    private final ConsultasInseguras consultas;

    public PagoConsultasInseguras(ConsultasInseguras consultas) {
        this.consultas = consultas;
    }

    public List<Pago> porTarjeta(String numero) {
        String sql = "SELECT * FROM pagos WHERE numero_tarjeta = ?1";
        return consultas.ejecutar(sql, Pago.class, numero);
    }
}
