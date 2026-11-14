package com.financaslite.dto;

import com.financaslite.model.MetaFinanceira;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public record MetaResponse(
    Integer id,
    Integer usuarioId,
    String nome,
    BigDecimal valorObjetivo,
    BigDecimal valorAtual,
    LocalDate prazo,
    BigDecimal percentualConcluido,
    BigDecimal valorNecessarioPorMes,
    Integer mesesEstimados
) {
    public static MetaResponse from(MetaFinanceira m) {
        BigDecimal objetivo = m.getValorObjetivo();
        BigDecimal atual = m.getValorAtual();

        BigDecimal percentual = objetivo.signum() == 0
            ? BigDecimal.ZERO
            : atual.multiply(BigDecimal.valueOf(100)).divide(objetivo, 1, RoundingMode.HALF_UP);

        BigDecimal falta = objetivo.subtract(atual).max(BigDecimal.ZERO);
        LocalDate hoje = LocalDate.now();

        long mesesAtePrazo = Math.max(1, ChronoUnit.MONTHS.between(hoje, m.getPrazo()));
        BigDecimal porMes = falta.divide(BigDecimal.valueOf(mesesAtePrazo), 2, RoundingMode.HALF_UP);

        Integer mesesEstimados = null;
        if (falta.signum() == 0) {
            mesesEstimados = 0;
        } else if (atual.signum() > 0) {
            long mesesDecorridos = Math.max(1, ChronoUnit.MONTHS.between(m.getCriadoEm().toLocalDate(), hoje));
            BigDecimal ritmo = atual.divide(BigDecimal.valueOf(mesesDecorridos), 2, RoundingMode.HALF_UP);
            if (ritmo.signum() > 0) {
                mesesEstimados = falta.divide(ritmo, 0, RoundingMode.CEILING).intValue();
            }
        }

        return new MetaResponse(
            m.getId(),
            m.getUsuario().getId(),
            m.getNome(),
            objetivo,
            atual,
            m.getPrazo(),
            percentual,
            porMes,
            mesesEstimados);
    }
}
