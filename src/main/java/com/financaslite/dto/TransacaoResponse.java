package com.financaslite.dto;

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
        LocalDate dataTransacao
) {
    public static TransacaoResponse from(Transacao t) {
        return new TransacaoResponse(
                t.getId(),
                t.getUsuario().getId(),
                t.getCategoria().getId(),
                t.getCategoria().getNome(),
                t.getCategoria().getTipo(),
                t.getValor(),
                t.getDescricao(),
                t.getDataTransacao());
    }
}
