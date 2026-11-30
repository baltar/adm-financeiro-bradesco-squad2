package com.financaslite.dto;

import com.financaslite.model.Categoria;
import com.financaslite.model.TipoCategoria;
import com.financaslite.model.Transacao;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TransacaoResponse(
    Integer id,
    Integer usuarioId,
    Integer categoriaId,
    String categoriaNome,
    TipoCategoria tipo,
    BigDecimal valor,
    String descricao,
    LocalDate dataTransacao,
    String estabelecimento,
    boolean recorrente,
    com.financaslite.model.PeriodicidadeRecorrencia periodicidadeRecorrencia
) {
    public static TransacaoResponse from(Transacao t) {
        Categoria c = t.getCategoria();   // pode ser null (receita sem categoria)
        return new TransacaoResponse(
            t.getId(),
            t.getUsuario().getId(),
            c != null ? c.getId() : null,
            c != null ? c.getNome() : null,
            t.getTipo(),
            t.getValor(),
            t.getDescricao(),
            t.getDataTransacao(),
            t.getEstabelecimento(),
            t.isRecorrente(),
            t.getPeriodicidadeRecorrencia());
    }
}
