package com.curso.pv.pago;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PagoRepositorio extends JpaRepository<Pago, Long> {

    List<Pago> findByVentaId(Long ventaId);

    @Query("select p from Pago p where p.ventaId in (select v.id from Venta v where v.usuarioId = :usuarioId)")
    List<Pago> findByUsuarioId(@Param("usuarioId") Long usuarioId);
}
