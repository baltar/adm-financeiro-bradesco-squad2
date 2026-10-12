package com.financaslite.dto;

import java.math.BigDecimal;

/**
 * Linha da view vw_saude_financeira.
 * taxaPoupanca vem null quando o mês não tem receita (divisão por zero no MySQL retorna NULL);
 * nesse caso a faixa é SEM_RECEITA.
 */
public record SaudeFinanceiraResponse(
        Integer usuarioId,
        Integer ano,
        Integer mes,
        BigDecimal totalReceitas,
        BigDecimal totalDespesas,
        BigDecimal saldo,
        BigDecimal taxaPoupanca,
        String faixa
) {
}
