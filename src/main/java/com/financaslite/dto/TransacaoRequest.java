package com.financaslite.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TransacaoRequest(
        @NotNull(message = "usuarioId é obrigatório")
        Integer usuarioId,

        @NotNull(message = "categoriaId é obrigatório")
        Integer categoriaId,

        @NotNull(message = "O valor é obrigatório")
        @Positive(message = "O valor deve ser maior que zero")
        @Digits(integer = 8, fraction = 2, message = "Valor inválido (máx. 8 inteiros e 2 decimais)")
        BigDecimal valor,

        @NotBlank(message = "A descrição é obrigatória")
        @Size(max = 150, message = "A descrição deve ter no máximo 150 caracteres")
        String descricao,

        @NotNull(message = "A data da transação é obrigatória")
        LocalDate dataTransacao
) {
}
