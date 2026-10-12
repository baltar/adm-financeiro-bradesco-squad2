package com.financaslite.repository;

import com.financaslite.model.Transacao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface TransacaoRepository extends JpaRepository<Transacao, Integer> {

    /** Usa o índice idx_usuario_data (usuario_id, data_transacao). Filtros opcionais podem vir null. */
    @Query("""
            select t from Transacao t
            join fetch t.categoria
            where t.usuario.id = :usuarioId
              and (:categoriaId is null or t.categoria.id = :categoriaId)
              and (:inicio is null or t.dataTransacao >= :inicio)
              and (:fim is null or t.dataTransacao <= :fim)
            order by t.dataTransacao desc, t.id desc
            """)
    List<Transacao> buscar(@Param("usuarioId") Integer usuarioId,
                           @Param("categoriaId") Integer categoriaId,
                           @Param("inicio") LocalDate inicio,
                           @Param("fim") LocalDate fim);
}
