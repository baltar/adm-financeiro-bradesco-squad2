package com.financaslite.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record OrcamentoRequest(
        @NotNull(message = "usuarioId é obrigatório")
        Integer usuarioId,

        @NotNull(message = "categoriaId é obrigatório")
        Integer categoriaId,

        @NotNull(message = "O ano é obrigatório")
        @Min(value = 2000, message = "Ano inválido")
        @Max(value = 2100, message = "Ano inválido")
        Integer ano,

        @NotNull(message = "O mês é obrigatório")
        @Min(value = 1, message = "O mês deve estar entre 1 e 12")
        @Max(value = 12, message = "O mês deve estar entre 1 e 12")
        Integer mes,

        @NotNull(message = "O limite é obrigatório")
        @Positive(message = "O limite deve ser maior que zero")
        @Digits(integer = 8, fraction = 2, message = "Limite inválido (máx. 8 inteiros e 2 decimais)")
        BigDecimal limite
) {
}
