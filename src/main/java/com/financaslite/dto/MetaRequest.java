package com.financaslite.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MetaRequest(
        @NotNull(message = "usuarioId é obrigatório")
        Integer usuarioId,

        @NotBlank(message = "O nome da meta é obrigatório")
        @Size(max = 100, message = "O nome deve ter no máximo 100 caracteres")
        String nome,

        @NotNull(message = "O valor objetivo é obrigatório")
        @Positive(message = "O valor objetivo deve ser maior que zero")
        @Digits(integer = 8, fraction = 2, message = "Valor objetivo inválido")
        BigDecimal valorObjetivo,

        /** Opcional: se vier vazio, assume 0. */
        @PositiveOrZero(message = "O valor atual não pode ser negativo")
        @Digits(integer = 8, fraction = 2, message = "Valor atual inválido")
        BigDecimal valorAtual,

        @NotNull(message = "O prazo é obrigatório")
        LocalDate prazo
) {
}
