package com.financaslite.repository;

import com.financaslite.model.Alerta;
import com.financaslite.model.TipoAlerta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface AlertaRepository extends JpaRepository<Alerta, Integer> {

    @Query("""
            select a from Alerta a
            where a.usuario.id = :usuarioId
              and (:lido is null or a.lido = :lido)
            order by a.criadoEm desc, a.id desc
            """)
    List<Alerta> buscar(@Param("usuarioId") Integer usuarioId, @Param("lido") Boolean lido);

    boolean existsByUsuarioIdAndTipoAndReferencia(Integer usuarioId, TipoAlerta tipo, String referencia);
}
