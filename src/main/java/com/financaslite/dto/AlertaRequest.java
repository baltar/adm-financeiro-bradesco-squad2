package com.financaslite.dto;

import com.financaslite.model.TipoAlerta;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AlertaRequest(
        @NotNull(message = "usuarioId é obrigatório")
        Integer usuarioId,

        @NotNull(message = "O tipo é obrigatório (ORCAMENTO, GASTO ou ECONOMIA)")
        TipoAlerta tipo,

        @NotBlank(message = "A mensagem é obrigatória")
        @Size(max = 255, message = "A mensagem deve ter no máximo 255 caracteres")
        String mensagem
) {
}
