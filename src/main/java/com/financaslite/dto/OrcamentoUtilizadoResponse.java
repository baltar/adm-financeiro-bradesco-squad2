package com.financaslite.dto;

import java.math.BigDecimal;

/** Linha da view vw_orcamento_utilizado. */
public record OrcamentoUtilizadoResponse(
        Integer orcamentoId,
        Integer usuarioId,
        String categoria,
        Integer ano,
        Integer mes,
        BigDecimal limite,
        BigDecimal gasto,
        BigDecimal percentualUtilizado
) {
}
