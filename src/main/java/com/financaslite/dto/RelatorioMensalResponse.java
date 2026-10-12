package com.financaslite.dto;

import java.math.BigDecimal;

/** Linha da view vw_relatorio_mensal. */
public record RelatorioMensalResponse(
        Integer usuarioId,
        Integer ano,
        Integer mes,
        BigDecimal totalReceitas,
        BigDecimal totalDespesas,
        BigDecimal saldo
) {
}
