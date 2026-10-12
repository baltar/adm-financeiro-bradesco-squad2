package com.financaslite.dto;

import com.financaslite.model.MetaFinanceira;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

public record MetaResponse(
        Integer id,
        Integer usuarioId,
        String nome,
        BigDecimal valorObjetivo,
        BigDecimal valorAtual,
        LocalDate prazo,
        BigDecimal percentualConcluido
) {
    public static MetaResponse from(MetaFinanceira m) {
        BigDecimal percentual = m.getValorObjetivo().signum() == 0
                ? BigDecimal.ZERO
                : m.getValorAtual().multiply(BigDecimal.valueOf(100))
                        .divide(m.getValorObjetivo(), 1, RoundingMode.HALF_UP);
        return new MetaResponse(
                m.getId(),
                m.getUsuario().getId(),
                m.getNome(),
                m.getValorObjetivo(),
                m.getValorAtual(),
                m.getPrazo(),
                percentual);
    }
}
