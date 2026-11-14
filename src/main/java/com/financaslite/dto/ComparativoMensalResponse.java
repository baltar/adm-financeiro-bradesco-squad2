package com.financaslite.dto;

import java.math.BigDecimal;


public record ComparativoMensalResponse(
    Integer ano,
    Integer mes,
    BigDecimal receitas,
    BigDecimal despesas,
    BigDecimal receitasMesAnterior,
    BigDecimal despesasMesAnterior,
    BigDecimal variacaoReceitas,
    BigDecimal variacaoDespesas
) {
}
