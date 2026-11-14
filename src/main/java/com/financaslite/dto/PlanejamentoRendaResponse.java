package com.financaslite.dto;

import java.math.BigDecimal;

public record PlanejamentoRendaResponse(
    Integer ano,
    Integer mes,
    BigDecimal salarioLiquido,
    BigDecimal receitasRecorrentes,
    BigDecimal receitasVariaveis,
    Faixa necessidades,
    Faixa desejos,
    Faixa investimentos
) {
    public record Faixa(Integer percentual, BigDecimal recomendado, BigDecimal gasto) {
    }
}
