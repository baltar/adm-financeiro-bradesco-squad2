package com.financaslite.dto;

import java.math.BigDecimal;

public record RankingGastoResponse(
    Integer posicao,
    String nome,
    BigDecimal total,
    BigDecimal percentual
) {
}
