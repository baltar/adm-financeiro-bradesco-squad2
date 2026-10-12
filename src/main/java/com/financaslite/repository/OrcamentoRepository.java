package com.financaslite.repository;

import com.financaslite.model.Orcamento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface OrcamentoRepository extends JpaRepository<Orcamento, Integer> {

    @Query("""
            select o from Orcamento o
            join fetch o.categoria
            where o.usuario.id = :usuarioId
              and (:ano is null or o.ano = :ano)
              and (:mes is null or o.mes = :mes)
            order by o.ano desc, o.mes desc, o.id
            """)
    List<Orcamento> buscar(@Param("usuarioId") Integer usuarioId,
                           @Param("ano") Integer ano,
                           @Param("mes") Integer mes);

    boolean existsByUsuarioIdAndCategoriaIdAndAnoAndMes(Integer usuarioId, Integer categoriaId, Integer ano, Integer mes);

    Optional<Orcamento> findByUsuarioIdAndCategoriaIdAndAnoAndMes(Integer usuarioId, Integer categoriaId, Integer ano, Integer mes);
}
