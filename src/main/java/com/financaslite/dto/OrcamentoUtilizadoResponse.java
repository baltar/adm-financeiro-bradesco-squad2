package com.financaslite.dto;

import com.financaslite.model.StatusOrcamento;

import java.math.BigDecimal;

/** Linha da view vw_orcamento_utilizado, com saldo restante e faixa (status). */
public record OrcamentoUtilizadoResponse(
    Integer orcamentoId,
    Integer usuarioId,
    String categoria,
    Integer ano,
    Integer mes,
    BigDecimal limite,
    BigDecimal gasto,
    BigDecimal percentualUtilizado,
    BigDecimal saldoRestante,
    StatusOrcamento status
) {
}
