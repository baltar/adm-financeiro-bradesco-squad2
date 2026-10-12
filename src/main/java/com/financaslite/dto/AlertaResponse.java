package com.financaslite.dto;

import com.financaslite.model.Alerta;
import com.financaslite.model.TipoAlerta;

import java.time.LocalDateTime;

public record AlertaResponse(
        Integer id,
        Integer usuarioId,
        TipoAlerta tipo,
        String mensagem,
        boolean lido,
        LocalDateTime criadoEm
) {
    public static AlertaResponse from(Alerta a) {
        return new AlertaResponse(a.getId(), a.getUsuario().getId(), a.getTipo(),
                a.getMensagem(), a.isLido(), a.getCriadoEm());
    }
}
