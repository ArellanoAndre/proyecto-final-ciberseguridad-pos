package com.curso.pv.common;

import com.curso.pv.cliente.Cliente;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ConsultasNativasTest {
    @Test
    void vinculaLosDatosPorSeparadoYDevuelveLaEntidad() {
        EntityManager gestor = mock(EntityManager.class);
        Query query = mock(Query.class);
        Cliente cliente = new Cliente();
        String sql = "SELECT * FROM clientes WHERE nombre = ?1";
        when(gestor.createNativeQuery(sql, Cliente.class)).thenReturn(query);
        when(query.getResultList()).thenReturn(List.of(cliente));

        ConsultasInseguras consultas = new ConsultasInseguras();
        ReflectionTestUtils.setField(consultas, "em", gestor);

        assertThat(consultas.ejecutar(sql, Cliente.class, "O'Connor")).containsExactly(cliente);
        verify(query).setParameter(1, "O'Connor");
    }
}
