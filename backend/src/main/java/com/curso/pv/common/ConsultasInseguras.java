package com.curso.pv.common;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Objects;

@Repository
public class ConsultasInseguras {
    @PersistenceContext
    private EntityManager em;

    public <T> List<T> ejecutar(String sql, Class<T> entidad, Object... parametros) {
        Query consulta = em.createNativeQuery(sql, entidad);
        for (int i = 0; i < parametros.length; i++) {
            consulta.setParameter(i + 1, parametros[i]);
        }
        List<?> filas = consulta.getResultList();
        return filas.stream().map(entidad::cast).toList();
    }

    public static String patron(String texto) {
        return "%" + Objects.toString(texto, "") + "%";
    }
}
