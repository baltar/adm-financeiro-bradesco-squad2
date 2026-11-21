
package com.financaslite.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record UsuarioAtualizacaoRequest(

    @NotBlank(message = "O nome é obrigatório")
    @Size(max = 100, message = "O nome deve ter no máximo 100 caracteres")
    String nome,

    @NotNull(message = "A renda mensal é obrigatória")
    @PositiveOrZero(message = "A renda mensal não pode ser negativa")
    @Digits(integer = 8, fraction = 2, message = "Renda mensal inválida (máx. 8 inteiros e 2 decimais)")
    BigDecimal rendaMensal,

    @PositiveOrZero(message = "As receitas recorrentes não podem ser negativas")
    @Digits(integer = 8, fraction = 2, message = "Receitas recorrentes inválidas")
    BigDecimal receitasRecorrentes,

    @PositiveOrZero(message = "As receitas variáveis não podem ser negativas")
    @Digits(integer = 8, fraction = 2, message = "Receitas variáveis inválidas")
    BigDecimal receitasVariaveis

) {
}
