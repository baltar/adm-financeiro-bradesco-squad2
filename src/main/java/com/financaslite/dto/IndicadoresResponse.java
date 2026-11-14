package com.financaslite.dto;

import java.math.BigDecimal;

public record IndicadoresResponse(
    Integer ano,
    Integer mes,
    BigDecimal receitaTotal,
    BigDecimal despesaTotal,
    BigDecimal saldoDisponivel,
    BigDecimal economiaAcumulada,
    BigDecimal comprometimentoRenda
) {
}
