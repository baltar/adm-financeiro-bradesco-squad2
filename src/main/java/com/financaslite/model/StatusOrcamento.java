package com.financaslite.model;

import java.math.BigDecimal;

/** Faixas de consumo do orçamento (requisito 3.4). */
public enum StatusOrcamento {
    NORMAL,      // até 70%
    ATENCAO,     // acima de 70% e abaixo de 90%
    RISCO,       // de 90% até 100%
    ESTOURADO;   // acima de 100%

    private static final BigDecimal LIMIAR_ATENCAO = new BigDecimal("0.70");
    private static final BigDecimal LIMIAR_RISCO = new BigDecimal("0.90");

    /** Compara valores reais (e não o percentual arredondado da view). */
    public static StatusOrcamento de(BigDecimal gasto, BigDecimal limite) {
        if (gasto == null || limite == null || limite.signum() <= 0) {
            return NORMAL;
        }
        if (gasto.compareTo(limite) > 0) {
            return ESTOURADO;
        }
        if (gasto.compareTo(limite.multiply(LIMIAR_RISCO)) >= 0) {
            return RISCO;
        }
        if (gasto.compareTo(limite.multiply(LIMIAR_ATENCAO)) > 0) {
            return ATENCAO;
        }
        return NORMAL;
    }
}
