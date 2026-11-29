package com.financaslite.dto;

import java.math.BigDecimal;
import java.util.List;

public record InvestimentoResponse(
    BigDecimal salarioLiquido,
    Integer percentualMinimo,
    BigDecimal investimentoMensalMinimo,
    BigDecimal despesaMediaMensal,
    BigDecimal reservaEmergenciaIdeal,
    BigDecimal patrimonioAcumulado,
    Integer mesesParaReserva,
    String insight,
    List<PatrimonioMes> evolucaoPatrimonio,
    List<MetaSugerida> metasSugeridas
) {
    public record PatrimonioMes(
        Integer ano,
        Integer mes,
        BigDecimal investido,
        BigDecimal bens,
        BigDecimal acumulado
    ) {
    }

    public record MetaSugerida(String nome, BigDecimal valorObjetivo, BigDecimal valorMensal, Integer meses) {
    }
}
