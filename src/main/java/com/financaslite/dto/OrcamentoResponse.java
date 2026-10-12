package com.financaslite.dto;

import com.financaslite.model.Orcamento;

import java.math.BigDecimal;

public record OrcamentoResponse(
        Integer id,
        Integer usuarioId,
        Integer categoriaId,
        String categoriaNome,
        Integer ano,
        Integer mes,
        BigDecimal limite
) {
    public static OrcamentoResponse from(Orcamento o) {
        return new OrcamentoResponse(
                o.getId(),
                o.getUsuario().getId(),
                o.getCategoria().getId(),
                o.getCategoria().getNome(),
                o.getAno(),
                o.getMes(),
                o.getLimite());
    }
}
