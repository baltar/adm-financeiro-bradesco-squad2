package com.financaslite.repository;

import com.financaslite.model.TipoCategoria;
import com.financaslite.model.Transacao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TransacaoRepository extends JpaRepository<Transacao, Integer> {

    /** Ignora transações excluídas. Todos os filtros, menos o usuário, são opcionais (podem vir null). */
    @Query("""
            select t from Transacao t
            left join fetch t.categoria
            where t.usuario.id = :usuarioId
              and t.excluidaEm is null
              and (:categoriaId is null or t.categoria.id = :categoriaId)
              and (:tipo is null or t.tipo = :tipo)
              and (:estabelecimento is null
                   or lower(t.estabelecimento) like lower(concat('%', :estabelecimento, '%')))
              and (:recorrente is null or t.recorrente = :recorrente)
              and (:inicio is null or t.dataTransacao >= :inicio)
              and (:fim is null or t.dataTransacao <= :fim)
            order by t.dataTransacao desc, t.id desc
            """)
    List<Transacao> buscar(@Param("usuarioId") Integer usuarioId,
                           @Param("categoriaId") Integer categoriaId,
                           @Param("tipo") TipoCategoria tipo,
                           @Param("estabelecimento") String estabelecimento,
                           @Param("recorrente") Boolean recorrente,
                           @Param("inicio") LocalDate inicio,
                           @Param("fim") LocalDate fim);

    Optional<Transacao> findByIdAndExcluidaEmIsNull(Integer id);
}
