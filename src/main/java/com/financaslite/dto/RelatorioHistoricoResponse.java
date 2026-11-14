package com.financaslite.dto;

import com.financaslite.model.RelatorioMensal;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record RelatorioHistoricoResponse(
    Integer id,
    Integer usuarioId,
    Integer ano,
    Integer mes,
    BigDecimal totalReceitas,
    BigDecimal totalDespesas,
    BigDecimal saldo,
    LocalDateTime geradoEm
) {
    public static RelatorioHistoricoResponse from(RelatorioMensal r) {
        return new RelatorioHistoricoResponse(r.getId(), r.getUsuario().getId(), r.getAno(), r.getMes(),
            r.getTotalReceitas(), r.getTotalDespesas(), r.getSaldo(), r.getGeradoEm());
    }
}
